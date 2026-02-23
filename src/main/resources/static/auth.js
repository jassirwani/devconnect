const registerForm = document.getElementById('registerForm');
const loginForm = document.getElementById('loginForm');
const authMessage = document.getElementById('authMessage');
const forgotPasswordLink = document.getElementById('forgotPasswordLink');
const forgotPasswordPanel = document.getElementById('forgotPasswordPanel');
const forgotEmail = document.getElementById('forgotEmail');
const forgotNewPassword = document.getElementById('forgotNewPassword');
const resetPasswordBtn = document.getElementById('resetPasswordBtn');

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

resetPasswordBtn.addEventListener('click', async () => {
    const email = (forgotEmail.value || '').trim();
    const newPassword = (forgotNewPassword.value || '').trim();

    if (!email || !newPassword) {
        setMessage(authMessage, 'Email and new password are required.', true);
        return;
    }
    if (newPassword.length < 8) {
        setMessage(authMessage, 'Password must be at least 8 characters.', true);
        return;
    }

    try {
        const response = await apiFetch('/api/auth/forgot-password', {
            method: 'POST',
            body: JSON.stringify({ email, newPassword })
        });
        setMessage(authMessage, response?.message || 'Password reset successful. You can login now.');
        forgotNewPassword.value = '';
    } catch (error) {
        setMessage(authMessage, error.message, true);
    }
});
