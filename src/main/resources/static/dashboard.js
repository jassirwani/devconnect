const apiList = document.getElementById('apiList');
const apiMessage = document.getElementById('apiMessage');
const apiSearch = document.getElementById('apiSearch');
const planFilter = document.getElementById('planFilter');
const appsNav = document.getElementById('appsNav');
const profileNav = document.getElementById('profileNav');
const adminRequestsNav = document.getElementById('adminRequestsNav');
const adminPublishingNav = document.getElementById('adminPublishingNav');
const authAction = document.getElementById('authAction');
const logoutBtn = document.getElementById('logoutBtn');
let apiCatalog = [];

applyAuthNav(appsNav, profileNav, authAction, logoutBtn, adminRequestsNav, adminPublishingNav);

function buildApiTile(api) {
    const tile = document.createElement('article');
    tile.className = 'card tile';
    tile.innerHTML = `
        <p class="chip">${api.plan}</p>
        <h3>${api.name}</h3>
        <p class="small">${api.description}</p>
        <p class="small">Base path: <code>${api.basePath}</code></p>
        <p class="small">Version: ${api.version}</p>
        <a class="btn btn-primary" href="/api-details.html?apiId=${encodeURIComponent(api.id)}">View API Details</a>
    `;
    return tile;
}

function renderCatalog() {
    const searchTerm = (apiSearch?.value || '').trim().toLowerCase();
    const selectedPlan = planFilter?.value || '';

    const filtered = apiCatalog.filter((api) => {
        const matchesPlan = !selectedPlan || api.plan === selectedPlan;
        const haystack = `${api.name} ${api.description} ${api.basePath} ${api.plan}`.toLowerCase();
        const matchesSearch = !searchTerm || haystack.includes(searchTerm);
        return matchesPlan && matchesSearch;
    });

    apiList.innerHTML = '';
    if (!filtered.length) {
        const empty = document.createElement('article');
        empty.className = 'card empty-tile';
        empty.innerHTML = '<h3>No APIs found</h3><p class="small">Try adjusting your search or plan filter.</p>';
        apiList.appendChild(empty);
        return;
    }
    filtered.forEach((api) => apiList.appendChild(buildApiTile(api)));
}

function initializePlanFilter(apis) {
    if (!planFilter) {
        return;
    }
    const plans = [...new Set(apis.map((api) => api.plan).filter(Boolean))].sort();
    planFilter.innerHTML = '<option value="">All plans</option>' +
        plans.map((plan) => `<option value="${plan}">${plan}</option>`).join('');
}

apiSearch?.addEventListener('input', renderCatalog);
planFilter?.addEventListener('change', renderCatalog);

(async function init() {
    try {
        apiCatalog = await apiFetch('/api/portal/apis', { headers: authHeaders() });
        initializePlanFilter(apiCatalog);
        renderCatalog();
    } catch (error) {
        setMessage(apiMessage, error.message, true);
    }
})();
