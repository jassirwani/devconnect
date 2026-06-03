const accountCard = document.getElementById('accountCard');
const credentialsCard = document.getElementById('credentialsCard');
const applicationsPanel = document.getElementById('applicationsPanel');
const profileMessage = document.getElementById('profileMessage');
const logoutBtn = document.getElementById('logoutBtn');
const appsNav = document.getElementById('appsNav');
const profileNav = document.getElementById('profileNav');
const adminRequestsNav = document.getElementById('adminRequestsNav');
const adminPublishingNav = document.getElementById('adminPublishingNav');

if (!requireAuth('/profile.html')) {
    throw new Error('Authentication required');
}

logoutBtn.addEventListener('click', () => logout('/home.html'));
if (isAdmin()) {
    if (appsNav) {
        appsNav.hidden = true;
    }
    if (profileNav) {
        profileNav.hidden = true;
    }
    if (adminRequestsNav) {
        adminRequestsNav.hidden = false;
    }
    if (adminPublishingNav) {
        adminPublishingNav.hidden = false;
    }
} else {
    if (adminRequestsNav) {
        adminRequestsNav.hidden = true;
    }
    if (adminPublishingNav) {
        adminPublishingNav.hidden = true;
    }
}
applyActiveNav();

function renderAccount(profile) {
    accountCard.innerHTML = `
        <h2>${escapeHtml(profile.fullName)}</h2>
        <p class="small">Developer ID: ${escapeHtml(profile.id)}</p>
        <p class="small">Email: ${escapeHtml(profile.email)}</p>
        <p class="small">Company: ${escapeHtml(profile.company)}</p>
        <p class="small">Role: ${escapeHtml(profile.role || 'CONSUMER')}</p>
        <p class="small">Consumer Category: ${escapeHtml(profile.consumerCategory || 'EXTERNAL')}</p>
        <p class="small">Use case: ${escapeHtml(profile.useCase)}</p>
    `;
}

function renderOverview(profile) {
    const apps = Array.isArray(profile.apps) ? profile.apps : [];
    const totalSubscriptions = apps.reduce((acc, app) => acc + (app.subscriptions || []).length, 0);
    credentialsCard.innerHTML = `
        <h2>Profile Overview</h2>
        <p class="small">Registered applications: ${apps.length}</p>
        <p class="small">Total subscriptions: ${totalSubscriptions}</p>
        <p class="small">Each app/API subscription has a unique credential set.</p>
    `;
}

function buildSubscriptionBlock(subscription, catalogMap) {
    const api = catalogMap.get(subscription.apiId);
    const plan = api?.plan || 'Subscribed';
    const subscribedDate = subscription.subscribedAt
        ? new Date(subscription.subscribedAt).toLocaleString()
        : 'N/A';

    const block = document.createElement('article');
    block.className = 'card subscribed-tile';
    block.innerHTML = `
        <p class="chip">${escapeHtml(plan)}</p>
        <h4>${escapeHtml(subscription.apiName)}</h4>
        <p class="status-chip">${escapeHtml(subscription.status)}</p>
        <p class="small">Subscribed on: ${escapeHtml(subscribedDate)}</p>
        ${renderSubscriptionScopeSummary(subscription)}
        <a class="btn btn-primary" href="/api-details.html?apiId=${encodeURIComponent(subscription.apiId)}">View API Details</a>
    `;

    return block;
}

function renderSubscriptionScopeSummary(subscription) {
    const endpointSelections = Array.isArray(subscription.endpointSelections) ? subscription.endpointSelections : [];
    if (!endpointSelections.length) {
        return '';
    }

    const fieldCount = endpointSelections.reduce((count, endpoint) => count + ((endpoint.responseFields || []).length), 0);
    return `<p class="small scope-inline-summary">Approved/requested scope: ${endpointSelections.length} endpoint${endpointSelections.length === 1 ? '' : 's'}, ${fieldCount} response field${fieldCount === 1 ? '' : 's'}.</p>`;
}

function buildApplicationCard(app, catalogMap) {
    const card = document.createElement('section');
    card.className = 'card';
    const subscriptions = Array.isArray(app.subscriptions) ? app.subscriptions : [];
    const appStatus = (app.status || 'PENDING').toUpperCase();
    let appStatusClass = 'chip-status-approved';
    if (appStatus === 'PENDING') {
        appStatusClass = 'chip-status-pending';
    }
    if (appStatus === 'REJECTED' || appStatus === 'REVOKED') {
        appStatusClass = 'chip-status-revoked';
    }

    const subscriptionsMarkup = subscriptions.length
        ? ''
        : '<p class="small">No subscribed APIs yet for this application.</p>';

    card.innerHTML = `
        <p class="chip ${appStatusClass}">${escapeHtml(appStatus)}</p>
        <h3>${escapeHtml(app.appName)}</h3>
        <p class="small">Application ID: ${escapeHtml(app.appId)}</p>
        <p class="small">${escapeHtml(app.appDescription || 'No description provided.')}</p>
        <p class="small">Subscribed APIs: ${subscriptions.length}</p>
        <p class="small">Credentials are available on the Applications page.</p>
        <div class="grid two-col app-subscriptions"></div>
        ${subscriptionsMarkup}
    `;

    if (subscriptions.length) {
        const subscriptionsContainer = card.querySelector('.app-subscriptions');
        subscriptions.forEach((subscription) => {
            subscriptionsContainer.appendChild(buildSubscriptionBlock(subscription, catalogMap));
        });
    }

    return card;
}

function renderApplications(profile, catalog) {
    applicationsPanel.innerHTML = '';
    const apps = Array.isArray(profile.apps) ? profile.apps : [];

    if (!apps.length) {
        const emptyState = document.createElement('article');
        emptyState.className = 'card empty-tile';
        emptyState.innerHTML = `
            <h3>No applications yet</h3>
            <p class="small">Create an app first, then subscribe it to APIs from the API details page.</p>
            <a class="btn btn-primary" href="/applications.html">Go To Applications</a>
        `;
        applicationsPanel.appendChild(emptyState);
        return;
    }

    const catalogMap = new Map(catalog.map((api) => [api.id, api]));
    apps.forEach((app) => {
        applicationsPanel.appendChild(buildApplicationCard(app, catalogMap));
    });
}

(async function init() {
    try {
        const [profile, catalog] = await Promise.all([
            apiFetch('/api/portal/profile', { headers: authHeaders() }),
            apiFetch('/api/portal/apis', { headers: authHeaders() })
        ]);

        renderAccount(profile);
        renderOverview(profile);
        renderApplications(profile, catalog);
    } catch (error) {
        setMessage(profileMessage, error.message, true);
    }
})();
