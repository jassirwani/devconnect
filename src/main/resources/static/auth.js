const registerForm = document.getElementById('registerForm');
const loginForm = document.getElementById('loginForm');
const authMessage = document.getElementById('authMessage');
const forgotPasswordLink = document.getElementById('forgotPasswordLink');
const forgotPasswordPanel = document.getElementById('forgotPasswordPanel');
const forgotEmail = document.getElementById('forgotEmail');
const forgotResetCode = document.getElementById('forgotResetCode');
const forgotNewPassword = document.getElementById('forgotNewPassword');
const requestResetCodeBtn = document.getElementById('requestResetCodeBtn');
const confirmResetPasswordBtn = document.getElementById('confirmResetPasswordBtn');

if (isAuthenticated()) {
    window.location.href = authRedirectTarget();
}

registerForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const payload = Object.fromEntries(new FormData(registerForm).entries());

    try {
        const response = await apiFetch('/api/auth/register', {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        if (response?.token) {
            setAuthContext(response);
            window.location.href = authRedirectTarget();
            return;
        }
        setMessage(authMessage, response?.message || 'Registration submitted. Wait for admin approval before login.');
        registerForm.reset();
        const companyInput = registerForm.querySelector('input[name="company"]');
        if (companyInput) {
            companyInput.value = 'CNTXT';
        }
    } catch (error) {
        setMessage(authMessage, error.message, true);
    }
});

loginForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const payload = Object.fromEntries(new FormData(loginForm).entries());

    try {
        const response = await apiFetch('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        setAuthContext(response);
        window.location.href = authRedirectTarget();
    } catch (error) {
        setMessage(authMessage, error.message, true);
    }
});

forgotPasswordLink.addEventListener('click', () => {
    const hidden = forgotPasswordPanel.hasAttribute('hidden');
    if (hidden) {
        forgotPasswordPanel.removeAttribute('hidden');
    } else {
        forgotPasswordPanel.setAttribute('hidden', '');
    }
});

requestResetCodeBtn.addEventListener('click', async () => {
    const email = (forgotEmail.value || '').trim();
    if (!email) {
        setMessage(authMessage, 'Email is required to request reset code.', true);
        return;
    }

    try {
        const response = await apiFetch('/api/auth/forgot-password/request', {
            method: 'POST',
            body: JSON.stringify({ email })
        });
        setMessage(authMessage, response?.message || 'If account exists, reset code has been issued.');
    } catch (error) {
        setMessage(authMessage, error.message, true);
    }
});

confirmResetPasswordBtn.addEventListener('click', async () => {
    const email = (forgotEmail.value || '').trim();
    const resetCode = (forgotResetCode.value || '').trim();
    const newPassword = (forgotNewPassword.value || '').trim();

    if (!email || !resetCode || !newPassword) {
        setMessage(authMessage, 'Email, reset code, and new password are required.', true);
        return;
    }
    if (!/^\d{6}$/.test(resetCode)) {
        setMessage(authMessage, 'Reset code must be a 6-digit number.', true);
        return;
    }
    if (newPassword.length < 8) {
        setMessage(authMessage, 'Password must be at least 8 characters.', true);
        return;
    }

    try {
        const response = await apiFetch('/api/auth/forgot-password/confirm', {
            method: 'POST',
            body: JSON.stringify({ email, resetCode, newPassword })
        });
        setMessage(authMessage, response?.message || 'Password reset successful. You can login now.');
        forgotResetCode.value = '';
        forgotNewPassword.value = '';
    } catch (error) {
        setMessage(authMessage, error.message, true);
    }
});
