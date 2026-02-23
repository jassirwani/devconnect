const apiHeader = document.getElementById('apiHeader');
const flowList = document.getElementById('flowList');
const endpoints = document.getElementById('endpoints');
const subscribeBtn = document.getElementById('subscribeBtn');
const subscriptionPanel = document.getElementById('subscriptionPanel');
const appSelect = document.getElementById('appSelect');
const detailsMessage = document.getElementById('detailsMessage');
const tryOutTop = document.getElementById('tryOutTop');
const tryOutBottom = document.getElementById('tryOutBottom');
const appsNav = document.getElementById('appsNav');
const profileNav = document.getElementById('profileNav');
const adminRequestsNav = document.getElementById('adminRequestsNav');
const adminPublishingNav = document.getElementById('adminPublishingNav');
const authAction = document.getElementById('authAction');
const logoutBtn = document.getElementById('logoutBtn');

applyAuthNav(appsNav, profileNav, authAction, logoutBtn, adminRequestsNav, adminPublishingNav);

const params = new URLSearchParams(window.location.search);
const apiId = params.get('apiId');
const tryOutUrl = apiId
    ? `/consumer-docs.html?apiId=${encodeURIComponent(apiId)}`
    : '/consumer-docs.html';

if (tryOutTop) {
    tryOutTop.href = tryOutUrl;
}
if (tryOutBottom) {
    tryOutBottom.href = tryOutUrl;
}

if (!apiId) {
    setMessage(detailsMessage, 'Missing apiId in URL.', true);
    subscribeBtn.disabled = true;
}

if (subscriptionPanel && !isAuthenticated()) {
    subscriptionPanel.hidden = true;
}

function renderEndpoint(endpoint) {
    const card = document.createElement('article');
    card.className = 'card endpoint';

    const pathParams = endpoint.pathParams.length ? endpoint.pathParams.join('\n') : 'None';
    const queryParams = endpoint.queryParams.length ? endpoint.queryParams.join('\n') : 'None';

    card.innerHTML = `
        <h3><span class="method method-${endpoint.method.toLowerCase()}">${endpoint.method}</span> ${endpoint.path}</h3>
        <p>${endpoint.purpose}</p>
        <p class="small">Path params:</p>
        <pre>${pathParams}</pre>
        <p class="small">Query params:</p>
        <pre>${queryParams}</pre>
        <p class="small">Request body:</p>
        <pre>${endpoint.requestBodyExample}</pre>
        <p class="small">Response body:</p>
        <pre>${endpoint.responseBodyExample}</pre>
    `;

    return card;
}

async function loadAppsForSubscription() {
    if (!isAuthenticated()) {
        appSelect.innerHTML = '<option value="">Login to select an app</option>';
        appSelect.disabled = true;
        return;
    }

    try {
        const apps = await apiFetch('/api/portal/apps', { headers: authHeaders() });
        const approvedApps = apps.filter((app) => (app.status || '').toUpperCase() === 'APPROVED');
        if (!apps.length) {
            appSelect.innerHTML = '<option value="">Create an app first</option>';
            appSelect.disabled = true;
            setMessage(detailsMessage, 'No applications found. Create one from Applications page.', true);
            return;
        }
        if (!approvedApps.length) {
            appSelect.innerHTML = '<option value="">No approved apps yet</option>';
            appSelect.disabled = true;
            setMessage(detailsMessage, 'Your app exists but is pending admin approval before subscriptions can be requested.', true);
            return;
        }

        appSelect.disabled = false;
        appSelect.innerHTML = approvedApps
            .map((app) => `<option value="${app.appId}">${app.appName}</option>`)
            .join('');
    } catch (error) {
        appSelect.innerHTML = '<option value="">Unable to load apps</option>';
        appSelect.disabled = true;
        setMessage(detailsMessage, error.message, true);
    }
}

async function subscribeToApi() {
    if (!isAuthenticated()) {
        const redirect = `/api-details.html?apiId=${encodeURIComponent(apiId)}`;
        window.location.href = `/auth.html?redirect=${encodeURIComponent(redirect)}`;
        return;
    }

    const appId = appSelect.value;
    if (!appId) {
        setMessage(detailsMessage, 'Please select an application.', true);
        return;
    }

    try {
        const response = await apiFetch('/api/portal/subscriptions', {
            method: 'POST',
            headers: authHeaders(),
            body: JSON.stringify({ apiId, appId })
        });
        setMessage(detailsMessage, `Subscription request submitted for ${response.appName}. Admin approval is required before activation.`);
    } catch (error) {
        setMessage(detailsMessage, error.message, true);
    }
}

subscribeBtn.addEventListener('click', subscribeToApi);

(async function init() {
    if (!apiId) {
        return;
    }

    if (isAuthenticated()) {
        await loadAppsForSubscription();
    }

    try {
        const detail = await apiFetch(`/api/portal/apis/${encodeURIComponent(apiId)}`, { headers: authHeaders() });

        apiHeader.innerHTML = `
            <p class="eyebrow">${detail.plan} Plan</p>
            <h1>${detail.name}</h1>
            <p class="hero-copy">${detail.description}</p>
            <p class="small">Base path: <code>${detail.basePath}</code> | Version: ${detail.version}</p>
            <p>${detail.whatItDoes}</p>
        `;

        flowList.innerHTML = '';
        detail.flow.forEach((step) => {
            const li = document.createElement('li');
            li.textContent = step;
            flowList.appendChild(li);
        });

        endpoints.innerHTML = '';
        detail.endpoints.forEach((endpoint) => endpoints.appendChild(renderEndpoint(endpoint)));
    } catch (error) {
        setMessage(detailsMessage, error.message, true);
        subscribeBtn.disabled = true;
    }
})();
