const logoutBtn = document.getElementById('logoutBtn');
const createAppBtn = document.getElementById('createAppBtn');
const newAppName = document.getElementById('newAppName');
const newAppDescription = document.getElementById('newAppDescription');
const appsList = document.getElementById('appsList');
const appsMessage = document.getElementById('appsMessage');
const appsNav = document.getElementById('appsNav');
const profileNav = document.getElementById('profileNav');
const adminRequestsNav = document.getElementById('adminRequestsNav');
const adminPublishingNav = document.getElementById('adminPublishingNav');
const actionModal = document.getElementById('actionModal');
const modalTitle = document.getElementById('modalTitle');
const modalBody = document.getElementById('modalBody');
const modalCancel = document.getElementById('modalCancel');
const modalConfirm = document.getElementById('modalConfirm');

if (!requireAuth('/applications.html')) {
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

function openActionModal({
    title,
    bodyHtml,
    confirmLabel = 'Save',
    confirmClass = 'btn-primary',
    getResult
}) {
    return new Promise((resolve) => {
        modalTitle.textContent = title;
        modalBody.innerHTML = bodyHtml;
        modalConfirm.textContent = confirmLabel;
        modalConfirm.className = `btn ${confirmClass}`;
        actionModal.hidden = false;

        const close = (result) => {
            actionModal.hidden = true;
            modalBody.innerHTML = '';
            modalConfirm.className = 'btn btn-primary';
            modalConfirm.textContent = 'Save';
            modalCancel.removeEventListener('click', onCancel);
            modalConfirm.removeEventListener('click', onConfirm);
            actionModal.removeEventListener('click', onBackdrop);
            resolve(result);
        };

        const onCancel = () => close(null);
        const onConfirm = () => {
            const result = typeof getResult === 'function' ? getResult() : 'confirm';
            close(result);
        };
        const onBackdrop = (event) => {
            if (event.target === actionModal) {
                close(null);
            }
        };

        modalCancel.addEventListener('click', onCancel);
        modalConfirm.addEventListener('click', onConfirm);
        actionModal.addEventListener('click', onBackdrop);
    });
}

async function openEditModal(app) {
    const safeAppName = escapeHtml(app.appName || '');
    const safeAppDescription = escapeHtml(app.appDescription || '');

    const result = await openActionModal({
        title: 'Edit Application',
        bodyHtml: `
            <label>Application Name
                <input id="editAppName" value="${safeAppName}" />
            </label>
            <label>Application Description
                <input id="editAppDescription" value="${safeAppDescription}" />
            </label>
        `,
        confirmLabel: 'Save Changes',
        getResult: () => {
            const updatedName = document.getElementById('editAppName')?.value?.trim() || '';
            const updatedDescription = document.getElementById('editAppDescription')?.value?.trim() || '';
            return { updatedName, updatedDescription };
        }
    });

    if (!result) {
        return null;
    }

    if (!result.updatedName) {
        setMessage(appsMessage, 'Application name is required.', true);
        return null;
    }
    return result;
}

async function openUnsubscribeModal(appName, apiName) {
    const action = await openActionModal({
        title: 'Remove API Subscription',
        bodyHtml: `<p class="small">Application: <strong>${escapeHtml(appName)}</strong></p>
                   <p class="small">API: <strong>${escapeHtml(apiName)}</strong></p>
                   <p class="small">This will remove the subscription and save changes.</p>`,
        confirmLabel: 'Remove & Save',
        confirmClass: 'btn-danger'
    });
    return action === 'confirm';
}

function buildAppTile(app) {
    const appProfile = app.profile || {};
    const subscriptions = Array.isArray(appProfile.subscriptions) ? appProfile.subscriptions : [];
    const subscriptionCount = app.subscriptionCount || 0;
    const appStatus = (app.status || 'PENDING').toUpperCase();
    const safeAppName = escapeHtml(app.appName || '');
    const safeAppDescription = escapeHtml(app.appDescription || 'No description provided.');

    let appStatusClass = 'chip-status-approved';
    if (appStatus === 'REVOKED' || appStatus === 'REJECTED') {
        appStatusClass = 'chip-status-revoked';
    }
    if (appStatus === 'PENDING') {
        appStatusClass = 'chip-status-pending';
    }

    const subscribedApisMarkup = subscriptions.length
        ? `<ul class="app-api-list">${subscriptions.map((subscription) => `
            <li>
                <span>
                    <span class="api-pill">${escapeHtml(subscription.apiName || 'Unknown API')}</span>
                    ${renderSubscriptionScopeSummary(subscription)}
                </span>
                <button class="btn btn-danger btn-small" type="button" data-unsubscribe-api-id="${escapeHtml(subscription.apiId || '')}">
                    Remove
                </button>
            </li>`).join('')}</ul>`
        : '<p class="small">No subscribed APIs yet.</p>';

    const credentialsMarkup = appProfile.clientId
        ? `<div class="credentials-toolbar">
               <button class="icon-btn icon-btn-secondary" type="button" data-toggle-credentials aria-label="Show credentials" title="Show credentials">
                   <span class="icon-eye" aria-hidden="true"></span>
                   <span data-toggle-label>Show Credentials</span>
               </button>
               <button class="icon-btn icon-btn-accent" type="button" data-regenerate-credentials>
                   <span class="icon-refresh" aria-hidden="true"></span>
                   <span>Regenerate</span>
               </button>
           </div>
           <div class="credential-cards" data-credentials-block hidden>
               <div class="credential-card credential-card-client"><p>Client ID</p><code>${escapeHtml(appProfile.clientId)}</code></div>
               <div class="credential-card credential-card-secret"><p>Client Secret</p><code>${escapeHtml(appProfile.clientSecret)}</code></div>
               <div class="credential-card credential-card-key"><p>API Key</p><code>${escapeHtml(appProfile.apiKey)}</code></div>
           </div>`
        : `<p class="small">Credentials will be issued after admin approval and first approved subscription.</p>
           <button class="icon-btn icon-btn-accent" type="button" data-regenerate-credentials>
               <span class="icon-refresh" aria-hidden="true"></span>
               <span>Generate Credentials</span>
           </button>`;

    const tile = document.createElement('article');
    tile.className = 'card tile app-tile';
    tile.innerHTML = `
        <div class="app-tile-head">
            <p class="chip ${appStatusClass}">${appStatus}</p>
            <p class="app-subscription-pill">${subscriptionCount} Subscription${subscriptionCount === 1 ? '' : 's'}</p>
        </div>
        <h3>${safeAppName}</h3>
        <p class="small">${safeAppDescription}</p>
        <div class="app-section">
            <p class="small app-section-title">Credential Set</p>
            ${credentialsMarkup}
        </div>
        <div class="app-section">
            <p class="small app-section-title">Subscribed APIs</p>
            ${subscribedApisMarkup}
        </div>
        <div class="app-actions">
            <a class="btn btn-primary" href="/apis.html">Browse APIs to Subscribe</a>
            <button class="btn" data-edit="${escapeHtml(app.appId)}">Edit App</button>
        </div>
    `;

    if (appStatus !== 'APPROVED') {
        const browseBtn = tile.querySelector('.app-actions a');
        if (browseBtn) {
            browseBtn.classList.add('btn-ghost');
            browseBtn.classList.remove('btn-primary');
            browseBtn.textContent = appStatus === 'PENDING'
                ? 'Waiting for Admin Approval'
                : 'App Not Approved';
            browseBtn.setAttribute('aria-disabled', 'true');
            browseBtn.addEventListener('click', (event) => event.preventDefault());
        }
    }

    tile.querySelector('button[data-edit]').addEventListener('click', async () => {
        const result = await openEditModal(app);
        if (!result) {
            return;
        }

        try {
            await apiFetch(`/api/portal/apps/${encodeURIComponent(app.appId)}`, {
                method: 'PUT',
                headers: authHeaders(),
                body: JSON.stringify({
                    appName: result.updatedName,
                    appDescription: result.updatedDescription
                })
            });
            setMessage(appsMessage, 'Application updated.');
            await loadApps();
        } catch (error) {
            setMessage(appsMessage, error.message, true);
        }
    });

    tile.querySelectorAll('button[data-unsubscribe-api-id]').forEach((button) => {
        button.addEventListener('click', async () => {
            const apiId = button.dataset.unsubscribeApiId;
            const apiName = button.closest('li')?.querySelector('.api-pill')?.textContent?.trim() || 'API';
            const confirmed = await openUnsubscribeModal(app.appName, apiName);
            if (!confirmed) {
                return;
            }
            try {
                await apiFetch(`/api/portal/apps/${encodeURIComponent(app.appId)}/subscriptions/${encodeURIComponent(apiId)}`, {
                    method: 'DELETE',
                    headers: authHeaders()
                });
                setMessage(appsMessage, 'Subscription removed.');
                await loadApps();
            } catch (error) {
                setMessage(appsMessage, error.message, true);
            }
        });
    });

    const regenerateBtn = tile.querySelector('button[data-regenerate-credentials]');
    if (regenerateBtn) {
        regenerateBtn.addEventListener('click', async () => {
            const confirmed = await openActionModal({
                title: 'Regenerate Credentials',
                bodyHtml: `<p class="small">Application: <strong>${safeAppName}</strong></p>
                           <p class="small">This will replace the existing credential set with a fresh one.</p>`,
                confirmLabel: 'Regenerate',
                confirmClass: 'btn-danger'
            });
            if (!confirmed) {
                return;
            }
            try {
                await apiFetch(`/api/portal/apps/${encodeURIComponent(app.appId)}/credentials/regenerate`, {
                    method: 'POST',
                    headers: authHeaders()
                });
                setMessage(appsMessage, 'Credentials regenerated.');
                await loadApps();
            } catch (error) {
                setMessage(appsMessage, error.message, true);
            }
        });
    }

    const toggleBtn = tile.querySelector('button[data-toggle-credentials]');
    const credentialsBlock = tile.querySelector('[data-credentials-block]');
    const toggleLabel = tile.querySelector('[data-toggle-label]');
    if (toggleBtn && credentialsBlock && toggleLabel) {
        toggleBtn.addEventListener('click', () => {
            const currentlyHidden = credentialsBlock.hasAttribute('hidden');
            if (currentlyHidden) {
                credentialsBlock.removeAttribute('hidden');
                toggleLabel.textContent = 'Hide Credentials';
                toggleBtn.setAttribute('aria-label', 'Hide credentials');
                toggleBtn.setAttribute('title', 'Hide credentials');
            } else {
                credentialsBlock.setAttribute('hidden', '');
                toggleLabel.textContent = 'Show Credentials';
                toggleBtn.setAttribute('aria-label', 'Show credentials');
                toggleBtn.setAttribute('title', 'Show credentials');
            }
        });
    }

    return tile;
}

function renderSubscriptionScopeSummary(subscription) {
    const endpointSelections = Array.isArray(subscription.endpointSelections) ? subscription.endpointSelections : [];
    if (!endpointSelections.length) {
        return '';
    }

    const fieldCount = endpointSelections.reduce((count, endpoint) => count + ((endpoint.responseFields || []).length), 0);
    return `<p class="small scope-inline-summary">${endpointSelections.length} endpoint${endpointSelections.length === 1 ? '' : 's'} / ${fieldCount} field${fieldCount === 1 ? '' : 's'} requested</p>`;
}

async function loadApps() {
    try {
        const [apps, profile] = await Promise.all([
            apiFetch('/api/portal/apps', { headers: authHeaders() }),
            apiFetch('/api/portal/profile', { headers: authHeaders() })
        ]);
        appsList.innerHTML = '';
        const profileApps = Array.isArray(profile.apps) ? profile.apps : [];
        const profileByAppId = new Map(profileApps.map((app) => [app.appId, app]));

        if (!apps.length) {
            const empty = document.createElement('article');
            empty.className = 'card empty-tile';
            empty.innerHTML = '<h3>No applications yet</h3><p class="small">Create your first app to start subscribing to APIs.</p>';
            appsList.appendChild(empty);
            return;
        }

        apps
            .map((app) => ({ ...app, profile: profileByAppId.get(app.appId) || null }))
            .forEach((app) => appsList.appendChild(buildAppTile(app)));
    } catch (error) {
        setMessage(appsMessage, error.message, true);
    }
}

createAppBtn.addEventListener('click', async () => {
    const appName = newAppName.value.trim();
    if (!appName) {
        setMessage(appsMessage, 'Application name is required.', true);
        return;
    }

    try {
        await apiFetch('/api/portal/apps', {
            method: 'POST',
            headers: authHeaders(),
            body: JSON.stringify({
                appName,
                appDescription: newAppDescription.value.trim()
            })
        });

        newAppName.value = '';
        newAppDescription.value = '';
        setMessage(appsMessage, 'Application created in PENDING state. Admin approval is required before API subscription.');
        await loadApps();
    } catch (error) {
        setMessage(appsMessage, error.message, true);
    }
});

loadApps();
