const tokenKey = 'developerPortalToken';
const roleKey = 'developerPortalRole';
const consumerCategoryKey = 'developerPortalConsumerCategory';
const authEntryPath = '/auth.html';
const homePath = '/home.html';

function getToken() {
    return localStorage.getItem(tokenKey);
}

function setToken(token) {
    if (!token) {
        localStorage.removeItem(tokenKey);
        localStorage.removeItem(roleKey);
        localStorage.removeItem(consumerCategoryKey);
        return;
    }
    localStorage.setItem(tokenKey, token);
}

function setAuthContext(authResponse) {
    if (!authResponse) {
        return;
    }
    setToken(authResponse.token);
    if (authResponse.role) {
        localStorage.setItem(roleKey, String(authResponse.role).toUpperCase());
    }
    if (authResponse.consumerCategory) {
        localStorage.setItem(consumerCategoryKey, String(authResponse.consumerCategory).toUpperCase());
    }
}

function getUserRole() {
    return localStorage.getItem(roleKey) || 'CONSUMER';
}

function isAdmin() {
    return getUserRole() === 'ADMIN';
}

function isAuthenticated() {
    return Boolean(getToken());
}

function authHeaders() {
    const token = getToken();
    return token ? { Authorization: `Bearer ${token}` } : {};
}

function requireAuth(redirectPath = homePath) {
    if (!isAuthenticated()) {
        const destination = `${authEntryPath}?redirect=${encodeURIComponent(redirectPath || homePath)}`;
        window.location.href = destination;
        return false;
    }
    return true;
}

function logout(redirectPath = homePath) {
    setToken(null);
    window.location.href = redirectPath;
}

function setMessage(element, text, isError = false) {
    if (!element) {
        return;
    }
    element.textContent = text || '';
    element.classList.toggle('error', Boolean(isError));
}

function escapeHtml(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

async function apiFetch(path, options = {}) {
    const response = await fetch(path, {
        ...options,
        headers: {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        }
    });

    const raw = await response.text();
    let body = null;
    if (raw) {
        try {
            body = JSON.parse(raw);
        } catch (error) {
            body = { message: raw };
        }
    }

    if (!response.ok) {
        const message = body?.error || body?.message || 'Request failed';
        throw new Error(message);
    }

    return body;
}

function authRedirectTarget() {
    const params = new URLSearchParams(window.location.search);
    return params.get('redirect') || homePath;
}

function normalizePath(path) {
    const normalizedInput = (path || '').split('#')[0].split('?')[0];
    if (!normalizedInput || normalizedInput === '/index.html' || normalizedInput === '/') {
        return homePath;
    }
    return normalizedInput;
}

function applyActiveNav() {
    const currentPath = normalizePath(window.location.pathname);
    const currentHash = window.location.hash || '';
    document.querySelectorAll('nav a[href]').forEach((link) => {
        const href = link.getAttribute('href');
        if (!href || href.startsWith('http') || href.includes('swagger-ui')) {
            return;
        }
        if (href.includes('#')) {
            link.classList.toggle('active-nav', href === `${currentPath}${currentHash}`);
            return;
        }
        const linkPath = normalizePath(href);
        link.classList.toggle('active-nav', linkPath === currentPath);
    });
}

function applyAuthNav(appsLinkElement,
                      profileLinkElement,
                      authActionLink,
                      logoutButton,
                      adminRequestsLinkElement,
                      adminPublishingLinkElement) {
    if (isAuthenticated()) {
        const admin = isAdmin();
        if (appsLinkElement) {
            appsLinkElement.hidden = admin;
            appsLinkElement.href = '/applications.html';
        }
        if (profileLinkElement) {
            profileLinkElement.hidden = admin;
            profileLinkElement.href = '/profile.html';
        }
        if (adminRequestsLinkElement) {
            adminRequestsLinkElement.hidden = !admin;
            adminRequestsLinkElement.href = '/admin.html#requests';
        }
        if (adminPublishingLinkElement) {
            adminPublishingLinkElement.hidden = !admin;
            adminPublishingLinkElement.href = '/admin.html#publishing';
        }
        if (authActionLink) {
            authActionLink.hidden = true;
        }
        if (logoutButton) {
            logoutButton.style.display = '';
            logoutButton.hidden = false;
            logoutButton.addEventListener('click', () => logout(homePath), { once: true });
        }
        applyActiveNav();
        return;
    }

    if (appsLinkElement) {
        appsLinkElement.hidden = true;
        appsLinkElement.href = `${authEntryPath}?redirect=${encodeURIComponent('/applications.html')}`;
    }
    if (profileLinkElement) {
        profileLinkElement.hidden = true;
        profileLinkElement.href = `${authEntryPath}?redirect=${encodeURIComponent('/profile.html')}`;
    }
    if (adminRequestsLinkElement) {
        adminRequestsLinkElement.hidden = true;
        adminRequestsLinkElement.href = `${authEntryPath}?redirect=${encodeURIComponent('/admin.html#requests')}`;
    }
    if (adminPublishingLinkElement) {
        adminPublishingLinkElement.hidden = true;
        adminPublishingLinkElement.href = `${authEntryPath}?redirect=${encodeURIComponent('/admin.html#publishing')}`;
    }
    if (authActionLink) {
        authActionLink.hidden = false;
        authActionLink.textContent = 'Register / Login';
        authActionLink.href = `${authEntryPath}?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}`;
    }
    if (logoutButton) {
        logoutButton.hidden = true;
        logoutButton.style.display = 'none';
    }
    applyActiveNav();
}
