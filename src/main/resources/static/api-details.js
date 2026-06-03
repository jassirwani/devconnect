const HR_SCOPED_API_ID = 'hr-workforce-api';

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
const scopeBuilderPanel = document.getElementById('scopeBuilderPanel');
const scopeBuilder = document.getElementById('scopeBuilder');
const scopeEndpoints = document.getElementById('scopeEndpoints');
const scopeWorkspace = document.getElementById('scopeWorkspace');
const scopeSummary = document.getElementById('scopeSummary');
const selectAllScopeBtn = document.getElementById('selectAllScopeBtn');
const clearScopeBtn = document.getElementById('clearScopeBtn');
const scopeBuilderHint = document.getElementById('scopeBuilderHint');

applyAuthNav(appsNav, profileNav, authAction, logoutBtn, adminRequestsNav, adminPublishingNav);

const params = new URLSearchParams(window.location.search);
const apiId = params.get('apiId');
const tryOutUrl = apiId
    ? `/consumer-docs.html?apiId=${encodeURIComponent(apiId)}`
    : '/consumer-docs.html';

let currentApiDetail = null;
let scopeState = [];
let activeOperationId = null;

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

function isScopedSelectionApi(detail) {
    return detail && detail.id === HR_SCOPED_API_ID;
}

function responseFieldsMarkup(endpoint) {
    const fields = Array.isArray(endpoint.responseFields) ? endpoint.responseFields : [];
    if (!fields.length) {
        return '<p class="small">Response fields will be determined from the API contract at approval time.</p>';
    }

    return `
        <div class="response-field-list">
            ${fields.map((field) => `<span class="response-field-chip">${escapeHtml(field)}</span>`).join('')}
        </div>
    `;
}

function renderEndpoint(endpoint) {
    const card = document.createElement('article');
    card.className = 'card endpoint';

    const pathParams = endpoint.pathParams.length ? endpoint.pathParams.join('\n') : 'None';
    const queryParams = endpoint.queryParams.length ? endpoint.queryParams.join('\n') : 'None';

    card.innerHTML = `
        <h3><span class="method method-${endpoint.method.toLowerCase()}">${endpoint.method}</span> ${endpoint.path}</h3>
        <p>${endpoint.purpose}</p>
        <div class="endpoint-response-fields">
            <p class="small">Selectable response params:</p>
            ${responseFieldsMarkup(endpoint)}
        </div>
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

function buildScopeState(detail) {
    return (detail.endpoints || []).map((endpoint) => ({
        operationId: endpoint.operationId,
        method: endpoint.method,
        path: endpoint.path,
        purpose: endpoint.purpose || 'Endpoint access request',
        responseFields: Array.isArray(endpoint.responseFields) ? [...endpoint.responseFields] : [],
        selected: true,
        selectedFields: Array.isArray(endpoint.responseFields) ? [...endpoint.responseFields] : []
    }));
}

function findScopeItem(operationId) {
    return scopeState.find((item) => item.operationId === operationId) || null;
}

function selectedOperationCount() {
    return scopeState.filter((item) => item.selected).length;
}

function selectedFieldCount() {
    return scopeState.reduce((count, item) => count + (item.selected ? item.selectedFields.length : 0), 0);
}

function updateScopeSummary() {
    if (!scopeBuilderPanel || scopeBuilderPanel.hasAttribute('hidden')) {
        return;
    }

    const operations = selectedOperationCount();
    const fields = selectedFieldCount();
    scopeSummary.textContent = operations
        ? `${operations} operation${operations === 1 ? '' : 's'} requested, ${fields} response param${fields === 1 ? '' : 's'} included.`
        : 'No HR operations selected yet.';
}

function renderOperationRail() {
    scopeEndpoints.innerHTML = '';

    scopeState.forEach((item, index) => {
        const selectedFields = item.selected ? item.selectedFields.length : 0;
        const button = document.createElement('button');
        button.type = 'button';
        button.className = `operation-rail-item${item.operationId === activeOperationId ? ' operation-rail-item-active' : ''}${item.selected ? '' : ' operation-rail-item-muted'}`;
        button.dataset.operationId = item.operationId;
        button.innerHTML = `
            <div class="operation-rail-top">
                <span class="operation-index">0${index + 1}</span>
                <span class="method method-${item.method.toLowerCase()}">${escapeHtml(item.method)}</span>
            </div>
            <strong>${escapeHtml(item.path)}</strong>
            <p class="small">${escapeHtml(item.purpose)}</p>
            <p class="operation-rail-meta">${item.selected ? 'Requested' : 'Skipped'}${item.selected ? ` • ${selectedFields} params` : ''}</p>
        `;
        button.addEventListener('click', () => {
            activeOperationId = item.operationId;
            renderOperationRail();
            renderWorkspace();
        });
        scopeEndpoints.appendChild(button);
    });
}

function toggleOperationSelection(operationId) {
    const item = findScopeItem(operationId);
    if (!item) {
        return;
    }
    item.selected = !item.selected;
    if (item.selected && !item.selectedFields.length) {
        item.selectedFields = [...item.responseFields];
    }
    renderOperationRail();
    renderWorkspace();
    updateScopeSummary();
}

function selectAllFields(operationId) {
    const item = findScopeItem(operationId);
    if (!item) {
        return;
    }
    item.selected = true;
    item.selectedFields = [...item.responseFields];
    renderOperationRail();
    renderWorkspace();
    updateScopeSummary();
}

function clearFields(operationId) {
    const item = findScopeItem(operationId);
    if (!item) {
        return;
    }
    item.selectedFields = [];
    renderOperationRail();
    renderWorkspace();
    updateScopeSummary();
}

function toggleField(operationId, field) {
    const item = findScopeItem(operationId);
    if (!item) {
        return;
    }

    if (!item.selected) {
        item.selected = true;
    }

    const exists = item.selectedFields.includes(field);
    item.selectedFields = exists
        ? item.selectedFields.filter((entry) => entry !== field)
        : [...item.selectedFields, field];

    renderOperationRail();
    renderWorkspace();
    updateScopeSummary();
}

function renderWorkspace() {
    scopeWorkspace.innerHTML = '';

    const item = findScopeItem(activeOperationId) || scopeState[0];
    if (!item) {
        scopeWorkspace.innerHTML = '<article class="card"><p class="small">No HR operations available.</p></article>';
        return;
    }
    activeOperationId = item.operationId;

    const selectedFieldMarkup = item.selectedFields.length
        ? item.selectedFields.map((field) => `<span class="response-field-chip">${escapeHtml(field)}</span>`).join('')
        : '<span class="small">No params selected yet.</span>';

    const fieldGrid = item.responseFields.length
        ? item.responseFields.map((field) => `
            <button
                type="button"
                class="field-pill${item.selectedFields.includes(field) ? ' field-pill-active' : ''}"
                data-field-pill="${escapeHtml(field)}"
            >
                ${escapeHtml(field)}
            </button>
        `).join('')
        : '<p class="small">This operation does not expose selectable response params.</p>';

    const article = document.createElement('article');
    article.className = 'card scope-workspace-card';
    article.innerHTML = `
        <div class="scope-workspace-head">
            <div>
                <p class="eyebrow">Operation Workspace</p>
                <h3>${escapeHtml(item.method)} ${escapeHtml(item.path)}</h3>
                <p class="small">${escapeHtml(item.purpose)}</p>
            </div>
            <button type="button" class="btn ${item.selected ? 'btn-primary' : 'btn-ghost'}" id="toggleOperationBtn">
                ${item.selected ? 'Included In Request' : 'Add This Operation'}
            </button>
        </div>
        <div class="scope-workspace-meta">
            <p class="small">Selected params</p>
            <div class="response-field-list">${selectedFieldMarkup}</div>
        </div>
        <div class="scope-workspace-actions">
            <button type="button" class="btn" id="selectAllFieldsBtn">Select All Params</button>
            <button type="button" class="btn btn-ghost" id="clearFieldsBtn">Clear Params</button>
        </div>
        <div class="field-pill-grid">
            ${fieldGrid}
        </div>
    `;

    scopeWorkspace.appendChild(article);

    article.querySelector('#toggleOperationBtn')?.addEventListener('click', () => toggleOperationSelection(item.operationId));
    article.querySelector('#selectAllFieldsBtn')?.addEventListener('click', () => selectAllFields(item.operationId));
    article.querySelector('#clearFieldsBtn')?.addEventListener('click', () => clearFields(item.operationId));

    article.querySelectorAll('[data-field-pill]').forEach((button) => {
        button.addEventListener('click', () => toggleField(item.operationId, button.dataset.fieldPill));
    });
}

function collectEndpointSelections() {
    if (!isScopedSelectionApi(currentApiDetail)) {
        return [];
    }

    return scopeState
        .filter((item) => item.selected)
        .map((item) => ({
            operationId: item.operationId,
            responseFields: [...item.selectedFields]
        }));
}

function renderScopeBuilder(detail) {
    if (!scopeBuilder || !scopeBuilderPanel) {
        return;
    }

    if (!isScopedSelectionApi(detail)) {
        scopeBuilderPanel.setAttribute('hidden', '');
        scopeEndpoints.innerHTML = '';
        scopeWorkspace.innerHTML = '';
        scopeSummary.textContent = '';
        setMessage(scopeBuilderHint, '');
        return;
    }

    scopeBuilderPanel.removeAttribute('hidden');
    scopeState = buildScopeState(detail);
    activeOperationId = scopeState[0]?.operationId || null;

    setMessage(
        scopeBuilderHint,
        isAuthenticated()
            ? 'Design the exact HR access scope here, then submit it below with an approved application.'
            : 'You can design the HR access scope now. Login with an approved application to submit the request.'
    );

    selectAllScopeBtn.onclick = () => {
        scopeState.forEach((item) => {
            item.selected = true;
            item.selectedFields = [...item.responseFields];
        });
        renderOperationRail();
        renderWorkspace();
        updateScopeSummary();
    };

    clearScopeBtn.onclick = () => {
        scopeState.forEach((item) => {
            item.selected = false;
            item.selectedFields = [];
        });
        renderOperationRail();
        renderWorkspace();
        updateScopeSummary();
    };

    renderOperationRail();
    renderWorkspace();
    updateScopeSummary();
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

    const endpointSelections = collectEndpointSelections();
    if (isScopedSelectionApi(currentApiDetail)) {
        if (!endpointSelections.length) {
            setMessage(detailsMessage, 'Choose at least one HR operation to request access.', true);
            return;
        }
        const emptySelection = endpointSelections.find((endpoint) => !endpoint.responseFields.length);
        if (emptySelection) {
            setMessage(detailsMessage, 'Each chosen HR operation must include at least one response param.', true);
            return;
        }
    }

    try {
        const response = await apiFetch('/api/portal/subscriptions', {
            method: 'POST',
            headers: authHeaders(),
            body: JSON.stringify({
                apiId,
                appId,
                endpointSelections: isScopedSelectionApi(currentApiDetail) ? endpointSelections : []
            })
        });
        const scopedMessage = Array.isArray(response?.endpointSelections) && response.endpointSelections.length
            ? `Scope submitted for ${response.endpointSelections.length} operation${response.endpointSelections.length === 1 ? '' : 's'}. Admin approval is required before activation.`
            : 'Admin approval is required before activation.';
        setMessage(detailsMessage, `Subscription request submitted for ${response.appName}. ${scopedMessage}`);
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
        currentApiDetail = detail;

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
        renderScopeBuilder(detail);
    } catch (error) {
        setMessage(detailsMessage, error.message, true);
        subscribeBtn.disabled = true;
    }
})();
