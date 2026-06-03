const adminApis = document.getElementById('adminApis');
const adminApps = document.getElementById('adminApps');
const adminSubscriptions = document.getElementById('adminSubscriptions');
const adminConsumers = document.getElementById('adminConsumers');
const adminActiveRegistry = document.getElementById('adminActiveRegistry');
const adminMessage = document.getElementById('adminMessage');
const logoutBtn = document.getElementById('logoutBtn');
const loadActiveRegistryBtn = document.getElementById('loadActiveRegistryBtn');
const publishingSection = document.getElementById('publishing');
const requestsSection = document.getElementById('requests');
const subscriptionRequestsSection = document.getElementById('subscriptionRequests');
const consumerRegistrySection = document.getElementById('consumerRegistry');
const activeRegistrySection = document.getElementById('activeRegistry');
const appsNav = document.getElementById('appsNav');
const profileNav = document.getElementById('profileNav');
const adminRequestsNav = document.getElementById('adminRequestsNav');
const adminPublishingNav = document.getElementById('adminPublishingNav');

if (!requireAuth('/admin.html')) {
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
}
applyActiveNav();

function applyViewMode() {
    const mode = (window.location.hash || '').toLowerCase();
    if (mode === '#publishing') {
        if (publishingSection) {
            publishingSection.hidden = false;
        }
        if (requestsSection) {
            requestsSection.hidden = true;
        }
        if (subscriptionRequestsSection) {
            subscriptionRequestsSection.hidden = true;
        }
        if (consumerRegistrySection) {
            consumerRegistrySection.hidden = true;
        }
        if (activeRegistrySection) {
            activeRegistrySection.hidden = true;
        }
        return;
    }

    if (publishingSection) {
        publishingSection.hidden = true;
    }
    if (requestsSection) {
        requestsSection.hidden = false;
    }
    if (subscriptionRequestsSection) {
        subscriptionRequestsSection.hidden = false;
    }
    if (consumerRegistrySection) {
        consumerRegistrySection.hidden = false;
    }
    if (activeRegistrySection) {
        activeRegistrySection.hidden = false;
    }
}

function decisionButtons(actions, onSelect) {
    const wrap = document.createElement('div');
    wrap.className = 'app-actions';
    actions.forEach((action) => {
        const btn = document.createElement('button');
        btn.className = action.danger ? 'btn btn-danger btn-small' : 'btn btn-small';
        btn.type = 'button';
        btn.textContent = action.label;
        if (action.disabled) {
            btn.disabled = true;
            btn.setAttribute('aria-disabled', 'true');
        } else {
            btn.addEventListener('click', () => onSelect(action.value));
        }
        wrap.appendChild(btn);
    });
    return wrap;
}

function statusClass(status) {
    const normalized = String(status || '').toUpperCase();
    if (normalized === 'APPROVED' || normalized === 'ACTIVE') {
        return 'status-chip status-chip-approved';
    }
    if (normalized === 'PENDING') {
        return 'status-chip status-chip-pending';
    }
    return 'status-chip status-chip-rejected';
}

function renderEndpointSelections(endpointSelections) {
    if (!Array.isArray(endpointSelections) || !endpointSelections.length) {
        return '';
    }

    return `
        <div class="scope-preview">
            <p class="small scope-preview-title">Requested Endpoint Scope</p>
            ${endpointSelections.map((selection) => `
                <div class="scope-preview-block">
                    <p class="small"><strong>${escapeHtml(selection.method || '')} ${escapeHtml(selection.path || '')}</strong></p>
                    <p class="small">${escapeHtml(selection.purpose || 'Scoped access request')}</p>
                    <div class="response-field-list">
                        ${(selection.responseFields || []).map((field) => `
                            <span class="response-field-chip">${escapeHtml(field)}</span>
                        `).join('')}
                    </div>
                </div>
            `).join('')}
        </div>
    `;
}

function renderApis(apis) {
    adminApis.innerHTML = '';
    apis.forEach((api) => {
        const card = document.createElement('article');
        card.className = 'card tile admin-tile';
        card.innerHTML = `
            <p class="eyebrow">API Publishing</p>
            <h3>${api.name}</h3>
            <div class="admin-meta">
                <p class="small">API ID: ${api.id}</p>
                <p class="small">Plan: ${api.plan}</p>
            </div>
            <label>Audience
                <select data-audience>
                    <option value="EXTERNAL" ${api.audience === 'EXTERNAL' ? 'selected' : ''}>EXTERNAL</option>
                    <option value="INTERNAL" ${api.audience === 'INTERNAL' ? 'selected' : ''}>INTERNAL</option>
                </select>
            </label>
            <label>Published
                <select data-published>
                    <option value="true" ${api.published ? 'selected' : ''}>YES</option>
                    <option value="false" ${!api.published ? 'selected' : ''}>NO</option>
                </select>
            </label>
            <button class="btn btn-primary" type="button" data-save>Save API Publication</button>
        `;
        const saveBtn = card.querySelector('button[data-save]');
        saveBtn.addEventListener('click', async () => {
            const audience = card.querySelector('select[data-audience]').value;
            const published = card.querySelector('select[data-published]').value === 'true';
            try {
                await apiFetch(`/api/admin/apis/${encodeURIComponent(api.id)}/publication`, {
                    method: 'PUT',
                    headers: authHeaders(),
                    body: JSON.stringify({ audience, published })
                });
                setMessage(adminMessage, `Updated publication settings for ${api.name}.`);
                await loadAdminData();
            } catch (error) {
                setMessage(adminMessage, error.message, true);
            }
        });
        adminApis.appendChild(card);
    });
}

function renderApps(apps) {
    adminApps.innerHTML = '';
    if (!apps.length) {
        adminApps.innerHTML = '<article class="card empty-tile"><h3>No pending application requests</h3></article>';
        return;
    }
    apps.forEach((app) => {
        const card = document.createElement('article');
        card.className = 'card tile admin-tile';
        card.innerHTML = `
            <p class="eyebrow">Application Request</p>
            <h3>${app.appName}</h3>
            <div class="admin-meta">
                <p class="small">App ID: ${app.appId}</p>
                <p class="small">Owner: ${app.ownerEmail}</p>
                <p><span class="${statusClass(app.appStatus)}">${app.appStatus}</span></p>
                <p class="small">${app.appDescription || 'No description provided.'}</p>
            </div>
        `;
        const appStatus = String(app.appStatus || '').toUpperCase();
        const approveLabel = appStatus === 'APPROVED' ? 'Approved' : 'Approve';
        const actions = decisionButtons(
            [
                { label: approveLabel, value: 'APPROVE', disabled: appStatus === 'APPROVED' },
                { label: 'Decline', value: 'DECLINE', danger: true }
            ],
            async (decision) => {
                try {
                    await apiFetch(`/api/admin/apps/${encodeURIComponent(app.appId)}/decision`, {
                        method: 'POST',
                        headers: authHeaders(),
                        body: JSON.stringify({ decision })
                    });
                    setMessage(adminMessage, `Updated app ${app.appName} to ${decision}.`);
                    await loadAdminData();
                } catch (error) {
                    setMessage(adminMessage, error.message, true);
                }
            }
        );

        const approveBtn = actions.querySelector('button');
        if (approveBtn && appStatus === 'APPROVED') {
            approveBtn.classList.add('btn-primary');
            approveBtn.disabled = true;
        }

        card.appendChild(actions);
        adminApps.appendChild(card);
    });
}

function renderSubscriptions(subscriptions) {
    adminSubscriptions.innerHTML = '';
    if (!subscriptions.length) {
        adminSubscriptions.innerHTML = '<article class="card empty-tile"><h3>No pending API access requests</h3></article>';
        return;
    }
    subscriptions.forEach((subscription) => {
        const card = document.createElement('article');
        card.className = 'card tile admin-tile';
        card.innerHTML = `
            <p class="eyebrow">API Access Request</p>
            <h3>${subscription.apiName}</h3>
            <div class="admin-meta">
                <p class="small">API ID: ${subscription.apiId}</p>
                <p class="small">App: ${subscription.appName}</p>
                <p class="small">Owner: ${subscription.ownerEmail}</p>
                <p><span class="${statusClass(subscription.status)}">${subscription.status}</span></p>
            </div>
            ${renderEndpointSelections(subscription.endpointSelections)}
        `;

        const actions = decisionButtons(
            [
                { label: 'Approve', value: 'APPROVE' },
                { label: 'Decline', value: 'DECLINE', danger: true }
            ],
            async (decision) => {
                try {
                    await apiFetch(`/api/admin/apps/${encodeURIComponent(subscription.appId)}/subscriptions/${encodeURIComponent(subscription.apiId)}/decision`, {
                        method: 'POST',
                        headers: authHeaders(),
                        body: JSON.stringify({ decision })
                    });
                    setMessage(adminMessage, `Updated ${subscription.apiName} access to ${decision}.`);
                    await loadAdminData();
                } catch (error) {
                    setMessage(adminMessage, error.message, true);
                }
            }
        );

        card.appendChild(actions);
        adminSubscriptions.appendChild(card);
    });
}

function renderConsumers(consumers) {
    adminConsumers.innerHTML = '';
    if (!consumers.length) {
        adminConsumers.innerHTML = '<article class="card empty-tile"><h3>No pending consumer registrations</h3></article>';
        return;
    }
    consumers.forEach((consumer) => {
        const card = document.createElement('article');
        card.className = 'card tile admin-tile';
        const accountStatus = String(consumer.accountStatus || 'PENDING').toUpperCase();
        const approveLabel = accountStatus === 'APPROVED' ? 'Approved' : 'Approve';
        card.innerHTML = `
            <p class="eyebrow">Consumer Registration</p>
            <h3>${consumer.fullName}</h3>
            <div class="admin-meta">
                <p class="small">Email: ${consumer.email}</p>
                <p class="small">Role: ${consumer.role}</p>
                <p class="small">Category: ${consumer.consumerCategory}</p>
                <p class="small">Company: ${consumer.company}</p>
                <p><span class="${statusClass(accountStatus)}">${accountStatus}</span></p>
            </div>
        `;
        const actions = decisionButtons(
            [
                { label: approveLabel, value: 'APPROVE', disabled: accountStatus === 'APPROVED' },
                { label: 'Decline', value: 'DECLINE', danger: true }
            ],
            async (decision) => {
                try {
                    await apiFetch(`/api/admin/consumers/${encodeURIComponent(consumer.id)}/decision`, {
                        method: 'POST',
                        headers: authHeaders(),
                        body: JSON.stringify({ decision })
                    });
                    setMessage(adminMessage, `Updated consumer ${consumer.email} to ${decision}.`);
                    await loadAdminData();
                } catch (error) {
                    setMessage(adminMessage, error.message, true);
                }
            }
        );
        const approveBtn = actions.querySelector('button');
        if (approveBtn && accountStatus === 'APPROVED') {
            approveBtn.classList.add('btn-primary');
            approveBtn.disabled = true;
        }
        card.appendChild(actions);
        adminConsumers.appendChild(card);
    });
}

function renderActiveRegistry(consumers) {
    adminActiveRegistry.innerHTML = '';
    if (!consumers.length) {
        adminActiveRegistry.innerHTML = '<article class="card empty-tile"><h3>No active consumers found</h3></article>';
        return;
    }

    consumers.forEach((consumer) => {
        const card = document.createElement('article');
        card.className = 'card tile admin-tile';
        const appsMarkup = Array.isArray(consumer.applications) && consumer.applications.length
            ? `<ul class="app-api-list">${consumer.applications.map((app) => `
                <li>
                    <span>
                        <strong>${app.appName}</strong>
                        <span class="small">(${app.status})</span>
                    </span>
                    <button class="btn btn-danger btn-small" type="button" data-revoke-app="${app.appId}">Revoke App</button>
                </li>`).join('')}</ul>`
            : '<p class="small">No applications linked.</p>';

        card.innerHTML = `
            <p class="eyebrow">Active Consumer</p>
            <h3>${consumer.fullName}</h3>
            <div class="admin-meta">
                <p class="small">Email: ${consumer.email}</p>
                <p class="small">Category: ${consumer.consumerCategory}</p>
                <p><span class="${statusClass(consumer.accountStatus)}">${consumer.accountStatus}</span></p>
            </div>
            <div class="app-section">
                <p class="small app-section-title">Applications</p>
                ${appsMarkup}
            </div>
            <div class="app-actions">
                <button class="btn btn-danger btn-small" type="button" data-revoke-user="${consumer.consumerId}">Revoke User</button>
            </div>
        `;

        card.querySelector('button[data-revoke-user]')?.addEventListener('click', async () => {
            try {
                await apiFetch(`/api/admin/consumers/${encodeURIComponent(consumer.consumerId)}/revoke`, {
                    method: 'POST',
                    headers: authHeaders()
                });
                setMessage(adminMessage, `Revoked consumer ${consumer.email}.`);
                await loadAdminData();
                await loadActiveRegistry();
            } catch (error) {
                setMessage(adminMessage, error.message, true);
            }
        });

        card.querySelectorAll('button[data-revoke-app]').forEach((button) => {
            button.addEventListener('click', async () => {
                const appId = button.dataset.revokeApp;
                try {
                    await apiFetch(`/api/admin/apps/${encodeURIComponent(appId)}/decision`, {
                        method: 'POST',
                        headers: authHeaders(),
                        body: JSON.stringify({ decision: 'REVOKE' })
                    });
                    setMessage(adminMessage, `Revoked application ${appId}.`);
                    await loadAdminData();
                    await loadActiveRegistry();
                } catch (error) {
                    setMessage(adminMessage, error.message, true);
                }
            });
        });

        adminActiveRegistry.appendChild(card);
    });
}

async function loadAdminData() {
    try {
        const profile = await apiFetch('/api/portal/profile', { headers: authHeaders() });
        if ((profile.role || '').toUpperCase() !== 'ADMIN') {
            setMessage(adminMessage, 'Admin access is required.', true);
            adminApis.innerHTML = '';
            adminApps.innerHTML = '';
            adminSubscriptions.innerHTML = '';
            adminConsumers.innerHTML = '';
            return;
        }

        const [apis, apps, subscriptions, consumers] = await Promise.all([
            apiFetch('/api/admin/apis', { headers: authHeaders() }),
            apiFetch('/api/admin/apps', { headers: authHeaders() }),
            apiFetch('/api/admin/subscriptions', { headers: authHeaders() }),
            apiFetch('/api/admin/consumers', { headers: authHeaders() })
        ]);
        renderApis(apis);
        renderApps(apps);
        renderSubscriptions(subscriptions);
        renderConsumers(consumers);
    } catch (error) {
        setMessage(adminMessage, error.message, true);
    }
}

async function loadActiveRegistry() {
    try {
        const consumers = await apiFetch('/api/admin/consumers/active', { headers: authHeaders() });
        renderActiveRegistry(consumers);
    } catch (error) {
        setMessage(adminMessage, error.message, true);
    }
}

window.addEventListener('hashchange', () => {
    applyViewMode();
    applyActiveNav();
});

applyViewMode();
loadAdminData();
loadActiveRegistryBtn?.addEventListener('click', loadActiveRegistry);
