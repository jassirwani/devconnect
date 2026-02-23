# Sprint 1 Jira Tickets (Ready to Paste)

Sprint theme: Onboarding + workflow UX + feedback consistency.

## DEV-101 - Build Onboarding Checklist Panel on Catalog
- Type: Story
- Priority: High
- Story Points: 5
- Description:
Implement a guided onboarding checklist on the API catalog landing page to help new developers complete the core journey: register/login, create app, subscribe API, and try docs.
- Scope:
Frontend UI on `index.html` and logic in `dashboard.js`.
- Files:
`src/main/resources/static/index.html`  
`src/main/resources/static/dashboard.js`  
`src/main/resources/static/styles.css`
- Acceptance Criteria:
1. Checklist renders on landing page without breaking existing catalog features.
2. Checklist shows four steps in order.
3. Each step provides a clear CTA.
4. Checklist state updates immediately when user actions are completed.

## DEV-102 - Add Shared Onboarding State Helpers
- Type: Task
- Priority: High
- Story Points: 2
- Description:
Add reusable helper methods for onboarding completion state storage and retrieval using browser local storage.
- Scope:
Shared utility functions in `portal-common.js`.
- Files:
`src/main/resources/static/portal-common.js`
- Acceptance Criteria:
1. Helper supports set/get/reset for onboarding state.
2. Helper is safe when values are missing or malformed.
3. Existing auth helpers remain unaffected.

## DEV-103 - Implement Auth Step Completion Detection
- Type: Task
- Priority: High
- Story Points: 2
- Description:
Mark onboarding step 1 complete when user is authenticated and token exists.
- Scope:
Integrate onboarding helper with existing auth logic.
- Files:
`src/main/resources/static/portal-common.js`  
`src/main/resources/static/dashboard.js`
- Acceptance Criteria:
1. Step 1 is complete for authenticated users.
2. Step 1 is incomplete for guests.
3. Step state updates on login/logout without page errors.

## DEV-104 - Implement App Creation Step Completion Detection
- Type: Task
- Priority: High
- Story Points: 3
- Description:
Mark onboarding step 2 complete after user creates at least one application.
- Scope:
Use app API data to infer step completion.
- Files:
`src/main/resources/static/dashboard.js`  
`src/main/resources/static/applications.js`
- Acceptance Criteria:
1. Step 2 is complete when `/api/portal/apps` returns one or more apps.
2. Step 2 is incomplete when there are zero apps.
3. No duplicate API calls introduced in hot paths.

## DEV-105 - Implement Subscription Step Completion Detection
- Type: Task
- Priority: High
- Story Points: 3
- Description:
Mark onboarding step 3 complete when profile contains at least one active API subscription.
- Scope:
Use profile payload to infer subscription progress.
- Files:
`src/main/resources/static/dashboard.js`  
`src/main/resources/static/profile.js`
- Acceptance Criteria:
1. Step 3 is complete when user has one or more subscriptions across apps.
2. Step 3 is incomplete with zero subscriptions.
3. Error states do not break checklist rendering.

## DEV-106 - Add Try-Docs Completion and Smart CTA Routing
- Type: Task
- Priority: Medium
- Story Points: 3
- Description:
Add onboarding step 4 completion when user opens docs/try-it page, and route CTA to next required step based on current progress.
- Scope:
Track docs visit and dynamic next action.
- Files:
`src/main/resources/static/dashboard.js`  
`src/main/resources/static/consumer-docs.html`  
`src/main/resources/static/portal-common.js`
- Acceptance Criteria:
1. Opening docs page marks step 4 complete.
2. Main onboarding CTA always points to the next incomplete step.
3. If all steps complete, CTA routes to API catalog exploration.

## DEV-107 - Redesign Global Navigation to Workflow-First Labels
- Type: Story
- Priority: High
- Story Points: 5
- Description:
Restructure top navigation labels/order to follow workflow: Discover APIs, Applications, Profile, Docs + Try It, Auth/Logout.
- Scope:
All static pages using top navigation.
- Files:
`src/main/resources/static/index.html`  
`src/main/resources/static/auth.html`  
`src/main/resources/static/api-details.html`  
`src/main/resources/static/applications.html`  
`src/main/resources/static/profile.html`  
`src/main/resources/static/portal-common.js`
- Acceptance Criteria:
1. Nav labels/order are consistent across all pages.
2. Auth-aware hiding/showing behavior still works.
3. Active link state is correct for each page route.

## DEV-108 - Improve Mobile Navigation Behavior
- Type: Task
- Priority: Medium
- Story Points: 3
- Description:
Improve mobile usability for navigation by introducing compact/wrapped behavior and preserving tap targets and readability.
- Scope:
CSS and minor HTML hooks only for sprint 1.
- Files:
`src/main/resources/static/styles.css`  
`src/main/resources/static/index.html`  
`src/main/resources/static/applications.html`  
`src/main/resources/static/profile.html`  
`src/main/resources/static/api-details.html`  
`src/main/resources/static/auth.html`
- Acceptance Criteria:
1. Navigation remains usable at <= 768px.
2. Links/buttons do not overlap or clip.
3. No horizontal scroll introduced by nav.

## DEV-109 - Add Reusable Toast Notifications
- Type: Story
- Priority: High
- Story Points: 5
- Description:
Introduce a reusable toast system for success/error/info feedback to replace inconsistent inline message-only behavior.
- Scope:
Shared utility + CSS + page integrations.
- Files:
`src/main/resources/static/portal-common.js`  
`src/main/resources/static/styles.css`
- Acceptance Criteria:
1. Toast utility supports success/error/info variants.
2. Toast auto-dismisses after timeout and can be manually dismissed.
3. Multiple toasts queue or stack without overlap bugs.

## DEV-110 - Integrate Toasts in Auth and Catalog Flows
- Type: Task
- Priority: High
- Story Points: 3
- Description:
Use shared toast system for register/login/forgot password and catalog fetch failures/success states.
- Scope:
Migrate key user actions to toasts while preserving existing fallback message fields.
- Files:
`src/main/resources/static/auth.js`  
`src/main/resources/static/dashboard.js`
- Acceptance Criteria:
1. Auth success/failure uses toast messages.
2. Catalog load failures use error toasts.
3. Existing page flow and redirects remain unchanged.

## DEV-111 - Integrate Toasts in Application and Subscription Flows
- Type: Task
- Priority: High
- Story Points: 5
- Description:
Use toasts in app create/edit, subscription remove, credential regenerate, and API subscription actions.
- Scope:
Migrate key actions on apps and API details pages.
- Files:
`src/main/resources/static/applications.js`  
`src/main/resources/static/api-details.js`  
`src/main/resources/static/profile.js`
- Acceptance Criteria:
1. Success and error toasts appear for all major app/subscription actions.
2. No duplicate success messages (inline + toast) for same action.
3. Toast text is clear and action-specific.

## DEV-112 - Add Async Loading States and Skeleton UI
- Type: Story
- Priority: Medium
- Story Points: 5
- Description:
Add consistent async loading indicators (button busy states and skeleton placeholders) across pages while API calls are in progress.
- Scope:
Shared helpers + CSS + per-page integration.
- Files:
`src/main/resources/static/portal-common.js`  
`src/main/resources/static/styles.css`  
`src/main/resources/static/dashboard.js`  
`src/main/resources/static/applications.js`  
`src/main/resources/static/api-details.js`  
`src/main/resources/static/profile.js`  
`src/main/resources/static/auth.js`
- Acceptance Criteria:
1. Async buttons show loading and prevent duplicate submissions.
2. List/detail sections show skeleton placeholders during initial load.
3. Loading states clear correctly on both success and error.

## Notes for Jira Import
- Suggested epic mapping:
`EPIC-ONBOARDING` -> DEV-101 to DEV-106  
`EPIC-WORKFLOW-NAV` -> DEV-107 to DEV-108  
`EPIC-UX-FEEDBACK` -> DEV-109 to DEV-112
- Suggested sprint capacity split:
Frontend-heavy stories first (DEV-101, DEV-107, DEV-109, DEV-112), then implementation tasks.
