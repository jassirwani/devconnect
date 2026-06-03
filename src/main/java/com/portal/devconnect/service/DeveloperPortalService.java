package com.portal.devconnect.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portal.devconnect.dto.portal.AppCreateRequest;
import com.portal.devconnect.dto.portal.AppProfileResponse;
import com.portal.devconnect.dto.portal.AppSubscriptionProfileResponse;
import com.portal.devconnect.dto.portal.AppSummaryResponse;
import com.portal.devconnect.dto.portal.AppUpdateRequest;
import com.portal.devconnect.dto.portal.ApiDetailResponse;
import com.portal.devconnect.dto.portal.ApiEndpointDoc;
import com.portal.devconnect.dto.portal.CredentialRegenerationResponse;
import com.portal.devconnect.dto.portal.EndpointScopeSelection;
import com.portal.devconnect.dto.portal.ProfileResponse;
import com.portal.devconnect.dto.portal.SubscriptionRequest;
import com.portal.devconnect.dto.portal.SubscriptionResponse;
import com.portal.devconnect.exception.BadRequestException;
import com.portal.devconnect.model.ApiProduct;
import com.portal.devconnect.model.CredentialSet;
import com.portal.devconnect.model.DeveloperAccount;
import com.portal.devconnect.persistence.entity.ApiPublicationEntity;
import com.portal.devconnect.persistence.entity.ApiSubscriptionEntity;
import com.portal.devconnect.persistence.entity.ConsumerAppEntity;
import com.portal.devconnect.persistence.repository.ApiPublicationRepository;
import com.portal.devconnect.persistence.repository.ApiSubscriptionRepository;
import com.portal.devconnect.persistence.repository.ConsumerAppRepository;
import com.portal.devconnect.spec.ApiSpecCatalogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class DeveloperPortalService {
    public static final String APP_STATUS_PENDING = "PENDING";
    public static final String APP_STATUS_APPROVED = "APPROVED";
    public static final String APP_STATUS_DECLINED = "DECLINED";
    public static final String APP_STATUS_REVOKED = "REVOKED";

    public static final String SUB_STATUS_PENDING = "PENDING";
    public static final String SUB_STATUS_ACTIVE = "ACTIVE";
    public static final String SUB_STATUS_DECLINED = "DECLINED";
    public static final String SUB_STATUS_REVOKED = "REVOKED";
    public static final String HR_WORKFORCE_API_ID = "hr-workforce-api";

    private final ApiSpecCatalogService specCatalogService;
    private final ConsumerAppRepository consumerAppRepository;
    private final ApiSubscriptionRepository apiSubscriptionRepository;
    private final ApiPublicationRepository apiPublicationRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeveloperPortalService(ApiSpecCatalogService specCatalogService,
                                  ConsumerAppRepository consumerAppRepository,
                                  ApiSubscriptionRepository apiSubscriptionRepository,
                                  ApiPublicationRepository apiPublicationRepository) {
        this.specCatalogService = specCatalogService;
        this.consumerAppRepository = consumerAppRepository;
        this.apiSubscriptionRepository = apiSubscriptionRepository;
        this.apiPublicationRepository = apiPublicationRepository;
    }

    public List<ApiProduct> getCatalog(String consumerCategory) {
        return specCatalogService.getCatalog().stream()
                .filter(api -> isApiVisibleToCategory(api.getId(), consumerCategory))
                .toList();
    }

    public List<ApiProduct> getPublishedCatalogForAdmin() {
        return specCatalogService.getCatalog().stream()
                .filter(api -> isPublished(api.getId()))
                .toList();
    }

    public ApiDetailResponse getApiDetails(String apiId, String consumerCategory) {
        if (!isApiVisibleToCategory(apiId, consumerCategory)) {
            throw new BadRequestException("API is unavailable for your consumer category or currently unpublished.");
        }
        return specCatalogService.getDetails(apiId);
    }

    public ApiDetailResponse getPublishedApiDetailsForAdmin(String apiId) {
        if (!isPublished(apiId)) {
            throw new BadRequestException("API is currently unpublished.");
        }
        return specCatalogService.getDetails(apiId);
    }

    public List<AppSummaryResponse> listApps(DeveloperAccount account) {
        List<ConsumerAppEntity> apps = consumerAppRepository.findByDeveloperIdOrderByCreatedAtDesc(account.getId());

        return apps.stream()
                .map(app -> new AppSummaryResponse(
                        app.getAppId(),
                        app.getAppName(),
                        app.getAppDescription(),
                        resolveStatus(app.getStatus()),
                        app.getCreatedAt(),
                        (int) apiSubscriptionRepository.countByAppIdAndStatus(app.getAppId(), SUB_STATUS_ACTIVE),
                        app.getClientId() != null
                ))
                .toList();
    }

    public AppSummaryResponse createApp(AppCreateRequest request, DeveloperAccount account) {
        String appName = normalizeRequiredName(request.getAppName());
        String appDescription = sanitizeDescription(request.getAppDescription());

        List<ConsumerAppEntity> apps = consumerAppRepository.findByDeveloperIdOrderByCreatedAtDesc(account.getId());
        ensureUniqueName(apps, appName, null);

        ConsumerAppEntity created = new ConsumerAppEntity();
        created.setAppId(generateId("app_", 12));
        created.setDeveloperId(account.getId());
        created.setAppName(appName);
        created.setAppDescription(appDescription);
        created.setStatus(APP_STATUS_PENDING);
        created.setCreatedAt(Instant.now());
        consumerAppRepository.save(created);

        return new AppSummaryResponse(
                created.getAppId(),
                created.getAppName(),
                created.getAppDescription(),
                resolveStatus(created.getStatus()),
                created.getCreatedAt(),
                0,
                false
        );
    }

    public AppSummaryResponse updateApp(String appId, AppUpdateRequest request, DeveloperAccount account) {
        ConsumerAppEntity existing = findAppById(appId, account.getId());
        ensureAppStatus(existing);

        String updatedName = normalizeRequiredName(request.getAppName());
        String updatedDescription = sanitizeDescription(request.getAppDescription());
        ensureUniqueName(consumerAppRepository.findByDeveloperIdOrderByCreatedAtDesc(account.getId()), updatedName, appId);

        existing.setAppName(updatedName);
        existing.setAppDescription(updatedDescription);
        consumerAppRepository.save(existing);

        int subscriptionCount = (int) apiSubscriptionRepository.countByAppIdAndStatus(existing.getAppId(), SUB_STATUS_ACTIVE);
        return new AppSummaryResponse(
                existing.getAppId(),
                existing.getAppName(),
                existing.getAppDescription(),
                resolveStatus(existing.getStatus()),
                existing.getCreatedAt(),
                subscriptionCount,
                existing.getClientId() != null
        );
    }

    @Transactional
    public SubscriptionResponse subscribe(SubscriptionRequest request, DeveloperAccount account) {
        String apiId = request.getApiId();
        String appId = request.getAppId();
        if (!isApiVisibleToCategory(apiId, account.getConsumerCategory())) {
            throw new BadRequestException("This API is unavailable for your consumer category or currently unpublished.");
        }

        ApiDetailResponse apiDetails = specCatalogService.getDetails(apiId);
        String apiName = specCatalogService.getApiName(apiId);
        List<ConsumerAppEntity> apps = consumerAppRepository.findByDeveloperIdOrderByCreatedAtDesc(account.getId());
        if (apps.isEmpty()) {
            throw new BadRequestException("Register an application first before subscribing to APIs.");
        }

        ConsumerAppEntity app = findAppById(appId, account.getId());
        String appStatus = resolveStatus(app.getStatus());
        if (!APP_STATUS_APPROVED.equals(appStatus)) {
            throw new BadRequestException("Only approved applications can request API subscriptions.");
        }
        if (apiSubscriptionRepository.existsByAppIdAndApiId(app.getAppId(), apiId)) {
            throw new BadRequestException("Application '" + app.getAppName() + "' is already subscribed to " + apiName);
        }

        List<EndpointScopeSelection> normalizedSelections = normalizeEndpointSelections(
                apiId,
                apiDetails,
                request.getEndpointSelections()
        );

        ApiSubscriptionEntity subscription = new ApiSubscriptionEntity();
        subscription.setDeveloperId(account.getId());
        subscription.setAppId(app.getAppId());
        subscription.setApiId(apiId);
        subscription.setStatus(SUB_STATUS_PENDING);
        subscription.setSubscribedAt(Instant.now());
        subscription.setRequestedScope(serializeEndpointSelections(normalizedSelections));
        apiSubscriptionRepository.save(subscription);

        return new SubscriptionResponse(
                app.getAppId(),
                app.getAppName(),
                subscription.getApiId(),
                apiName,
                subscription.getStatus(),
                subscription.getSubscribedAt(),
                null,
                null,
                null,
                normalizedSelections
        );
    }

    @Transactional
    public void unsubscribe(String appId, String apiId, DeveloperAccount account) {
        ConsumerAppEntity app = findAppById(appId, account.getId());
        long deleted = apiSubscriptionRepository.deleteByDeveloperIdAndAppIdAndApiId(
                account.getId(),
                app.getAppId(),
                apiId
        );
        if (deleted == 0) {
            throw new BadRequestException("No active subscription found for this application and API.");
        }
    }

    @Transactional
    public CredentialRegenerationResponse regenerateCredentials(String appId, DeveloperAccount account) {
        ConsumerAppEntity app = findAppById(appId, account.getId());
        ensureAppStatus(app);
        if (!APP_STATUS_APPROVED.equals(resolveStatus(app.getStatus()))) {
            throw new BadRequestException("Only approved applications can regenerate credentials.");
        }
        app.setClientId(generateId("cid_", 16));
        app.setClientSecret(generateId("cs_", 24));
        app.setApiKey(generateId("api_", 24));
        consumerAppRepository.save(app);

        return new CredentialRegenerationResponse(
                app.getAppId(),
                app.getAppName(),
                app.getClientId(),
                app.getClientSecret(),
                app.getApiKey(),
                Instant.now()
        );
    }

    public ProfileResponse buildProfile(DeveloperAccount account) {
        List<ConsumerAppEntity> apps = consumerAppRepository.findByDeveloperIdOrderByCreatedAtDesc(account.getId());
        List<ApiSubscriptionEntity> subscriptions = apiSubscriptionRepository.findByDeveloperIdOrderBySubscribedAtDesc(account.getId());

        Map<String, List<ApiSubscriptionEntity>> subscriptionsByApp = new HashMap<>();
        for (ApiSubscriptionEntity subscription : subscriptions) {
            subscriptionsByApp.computeIfAbsent(subscription.getAppId(), key -> new java.util.ArrayList<>()).add(subscription);
        }

        List<AppProfileResponse> appProfiles = apps.stream()
                .sorted(Comparator.comparing(ConsumerAppEntity::getCreatedAt).reversed())
                .map(app -> {
                    CredentialSet credentials = toCredentials(app);
                    List<AppSubscriptionProfileResponse> appSubscriptions = subscriptionsByApp
                            .getOrDefault(app.getAppId(), List.of())
                            .stream()
                            .sorted(Comparator.comparing(ApiSubscriptionEntity::getSubscribedAt).reversed())
                            .map(subscription -> new AppSubscriptionProfileResponse(
                                    subscription.getApiId(),
                                    safeApiName(subscription.getApiId()),
                                    resolveSubscriptionStatus(subscription.getStatus()),
                                    subscription.getSubscribedAt(),
                                    credentials == null ? null : credentials.getClientId(),
                                    credentials == null ? null : credentials.getClientSecret(),
                                    credentials == null ? null : credentials.getApiKey(),
                                    parseEndpointSelections(subscription.getRequestedScope())
                            ))
                            .toList();

                    return new AppProfileResponse(
                            app.getAppId(),
                            app.getAppName(),
                            app.getAppDescription(),
                            resolveStatus(app.getStatus()),
                            app.getCreatedAt(),
                            credentials == null ? null : credentials.getClientId(),
                            credentials == null ? null : credentials.getClientSecret(),
                            credentials == null ? null : credentials.getApiKey(),
                            appSubscriptions
                    );
                })
                .toList();

        return new ProfileResponse(
                account.getId(),
                account.getFullName(),
                account.getEmail(),
                account.getCompany(),
                account.getUseCase(),
                account.getRole(),
                account.getConsumerCategory(),
                account.getCreatedAt(),
                appProfiles
        );
    }

    private ConsumerAppEntity findAppById(String appId, String developerId) {
        return consumerAppRepository.findByAppIdAndDeveloperId(appId, developerId)
                .orElseThrow(() -> new BadRequestException("Unknown application id: " + appId));
    }

    private CredentialSet toCredentials(ConsumerAppEntity app) {
        if (app.getClientId() == null || app.getClientSecret() == null || app.getApiKey() == null) {
            return null;
        }
        return new CredentialSet(app.getClientId(), app.getClientSecret(), app.getApiKey());
    }

    private String normalizeRequiredName(String appName) {
        if (appName == null || appName.trim().isEmpty()) {
            throw new BadRequestException("Application name is required");
        }
        return appName.trim();
    }

    private String sanitizeDescription(String description) {
        return description == null ? "" : description.trim();
    }

    private void ensureUniqueName(List<ConsumerAppEntity> apps, String appName, String exceptAppId) {
        String normalized = appName.toLowerCase(Locale.ROOT);
        boolean exists = apps.stream().anyMatch(app -> {
            if (exceptAppId != null && app.getAppId().equals(exceptAppId)) {
                return false;
            }
            return app.getAppName().trim().toLowerCase(Locale.ROOT).equals(normalized);
        });

        if (exists) {
            throw new BadRequestException("Application name already exists: " + appName);
        }
    }

    private String safeApiName(String apiId) {
        try {
            return specCatalogService.getApiName(apiId);
        } catch (BadRequestException ex) {
            return "Unknown API";
        }
    }

    private String resolveStatus(String status) {
        return (status == null || status.trim().isEmpty()) ? APP_STATUS_PENDING : status.trim().toUpperCase(Locale.ROOT);
    }

    private void ensureAppStatus(ConsumerAppEntity app) {
        if (app.getStatus() == null || app.getStatus().trim().isEmpty()) {
            app.setStatus(APP_STATUS_PENDING);
        }
    }

    public String resolveConsumerCategory(DeveloperAccount account) {
        if (account == null || account.getConsumerCategory() == null || account.getConsumerCategory().isBlank()) {
            return AuthService.CATEGORY_EXTERNAL;
        }
        return account.getConsumerCategory().trim().toUpperCase(Locale.ROOT);
    }

    public String resolveConsumerCategoryOrExternal(DeveloperAccount account) {
        return account == null ? AuthService.CATEGORY_EXTERNAL : resolveConsumerCategory(account);
    }

    public boolean isApiVisibleToCategory(String apiId, String consumerCategory) {
        String normalizedCategory = normalizeCategory(consumerCategory);
        ApiPublicationEntity publication = apiPublicationRepository.findById(apiId).orElse(null);
        if (publication == null) {
            return false;
        }
        return publication.isPublished() && normalizedCategory.equals(normalizeCategory(publication.getAudience()));
    }

    public boolean isPublished(String apiId) {
        ApiPublicationEntity publication = apiPublicationRepository.findById(apiId).orElse(null);
        return publication != null && publication.isPublished();
    }

    public Map<String, ApiPublicationEntity> publicationByApiId() {
        return apiPublicationRepository.findAll().stream()
                .collect(java.util.stream.Collectors.toMap(ApiPublicationEntity::getApiId, entry -> entry));
    }

    public ApiPublicationEntity upsertApiPublication(String apiId, String audience, boolean published) {
        ApiPublicationEntity entity = apiPublicationRepository.findById(apiId).orElseGet(ApiPublicationEntity::new);
        entity.setApiId(apiId);
        entity.setAudience(normalizeCategory(audience));
        entity.setPublished(published);
        entity.setUpdatedAt(Instant.now());
        return apiPublicationRepository.save(entity);
    }

    public ConsumerAppEntity findAppForAdmin(String appId) {
        return consumerAppRepository.findByAppId(appId)
                .orElseThrow(() -> new BadRequestException("Unknown application id: " + appId));
    }

    @Transactional
    public ConsumerAppEntity decideAppStatus(String appId, String decision) {
        ConsumerAppEntity app = findAppForAdmin(appId);
        String normalized = decision == null ? "" : decision.trim().toUpperCase(Locale.ROOT);
        switch (normalized) {
            case "APPROVE" -> app.setStatus(APP_STATUS_APPROVED);
            case "DECLINE", "REJECT" -> app.setStatus(APP_STATUS_DECLINED);
            case "REVOKE" -> app.setStatus(APP_STATUS_REVOKED);
            default -> throw new BadRequestException("Decision must be APPROVE, DECLINE, or REVOKE");
        }
        if (!APP_STATUS_APPROVED.equals(app.getStatus())) {
            app.setClientId(null);
            app.setClientSecret(null);
            app.setApiKey(null);
        }
        return consumerAppRepository.save(app);
    }

    @Transactional
    public ConsumerAppEntity revokeAppCredentials(String appId) {
        ConsumerAppEntity app = findAppForAdmin(appId);
        app.setClientId(null);
        app.setClientSecret(null);
        app.setApiKey(null);
        return consumerAppRepository.save(app);
    }

    @Transactional
    public ApiSubscriptionEntity decideSubscription(String appId, String apiId, String decision) {
        ConsumerAppEntity app = findAppForAdmin(appId);
        ApiSubscriptionEntity subscription = apiSubscriptionRepository.findByAppIdAndApiId(appId, apiId)
                .orElseThrow(() -> new BadRequestException("Subscription request not found for app/api combination."));

        String normalized = decision == null ? "" : decision.trim().toUpperCase(Locale.ROOT);
        switch (normalized) {
            case "APPROVE" -> {
                subscription.setStatus(SUB_STATUS_ACTIVE);
                if (app.getClientId() == null || app.getClientSecret() == null || app.getApiKey() == null) {
                    app.setClientId(generateId("cid_", 16));
                    app.setClientSecret(generateId("cs_", 24));
                    app.setApiKey(generateId("api_", 24));
                    consumerAppRepository.save(app);
                }
            }
            case "DECLINE" -> subscription.setStatus(SUB_STATUS_DECLINED);
            case "REVOKE" -> subscription.setStatus(SUB_STATUS_REVOKED);
            default -> throw new BadRequestException("Decision must be APPROVE, DECLINE, or REVOKE");
        }
        return apiSubscriptionRepository.save(subscription);
    }

    public List<EndpointScopeSelection> parseEndpointSelections(String requestedScopeJson) {
        if (requestedScopeJson == null || requestedScopeJson.isBlank()) {
            return List.of();
        }

        try {
            List<EndpointScopeSelection> selections = objectMapper.readValue(
                    requestedScopeJson,
                    new TypeReference<List<EndpointScopeSelection>>() {
                    }
            );
            return selections == null ? List.of() : List.copyOf(selections);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Stored endpoint access scope could not be read.");
        }
    }

    private String resolveSubscriptionStatus(String status) {
        if (status == null || status.isBlank()) {
            return SUB_STATUS_PENDING;
        }
        return status.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeCategory(String category) {
        String normalized = category == null ? "" : category.trim().toUpperCase(Locale.ROOT);
        if (!AuthService.CATEGORY_INTERNAL.equals(normalized) && !AuthService.CATEGORY_EXTERNAL.equals(normalized)) {
            throw new BadRequestException("Audience/category must be INTERNAL or EXTERNAL");
        }
        return normalized;
    }

    private String generateId(String prefix, int length) {
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, length);
    }

    private List<EndpointScopeSelection> normalizeEndpointSelections(String apiId,
                                                                     ApiDetailResponse apiDetails,
                                                                     List<EndpointScopeSelection> endpointSelections) {
        boolean requiresScopedSelection = HR_WORKFORCE_API_ID.equals(apiId);
        if (endpointSelections == null || endpointSelections.isEmpty()) {
            if (requiresScopedSelection) {
                throw new BadRequestException("Select at least one HR endpoint and one response field for each selected endpoint.");
            }
            return List.of();
        }

        Map<String, ApiEndpointDoc> endpointByOperationId = new LinkedHashMap<>();
        for (ApiEndpointDoc endpoint : apiDetails.getEndpoints()) {
            endpointByOperationId.put(endpoint.getOperationId(), endpoint);
        }

        List<EndpointScopeSelection> normalizedSelections = new ArrayList<>();
        Set<String> seenOperationIds = new LinkedHashSet<>();
        for (EndpointScopeSelection selection : endpointSelections) {
            String operationId = normalizeRequiredValue(selection == null ? null : selection.getOperationId(), "Endpoint selection is missing an operation id.");
            if (!seenOperationIds.add(operationId)) {
                throw new BadRequestException("Duplicate endpoint selection detected for operation: " + operationId);
            }

            ApiEndpointDoc endpoint = endpointByOperationId.get(operationId);
            if (endpoint == null) {
                throw new BadRequestException("Unknown endpoint selected for API subscription: " + operationId);
            }

            List<String> allowedFields = endpoint.getResponseFields() == null ? List.of() : endpoint.getResponseFields();
            List<String> normalizedFields = normalizeRequestedFields(endpoint, selection.getResponseFields(), allowedFields);
            normalizedSelections.add(new EndpointScopeSelection(
                    operationId,
                    endpoint.getMethod(),
                    endpoint.getPath(),
                    endpoint.getPurpose(),
                    normalizedFields
            ));
        }

        if (requiresScopedSelection && normalizedSelections.isEmpty()) {
            throw new BadRequestException("Select at least one HR endpoint and one response field for each selected endpoint.");
        }

        return List.copyOf(normalizedSelections);
    }

    private List<String> normalizeRequestedFields(ApiEndpointDoc endpoint,
                                                  List<String> requestedFields,
                                                  List<String> allowedFields) {
        if (allowedFields.isEmpty()) {
            if (requestedFields == null || requestedFields.isEmpty()) {
                return List.of();
            }
            throw new BadRequestException("Selected endpoint does not expose response fields: " + endpoint.getOperationId());
        }

        if (requestedFields == null || requestedFields.isEmpty()) {
            throw new BadRequestException("Select at least one response field for endpoint: " + endpoint.getMethod() + " " + endpoint.getPath());
        }

        Set<String> requestedSet = new LinkedHashSet<>();
        for (String requestedField : requestedFields) {
            String normalizedField = requestedField == null ? "" : requestedField.trim();
            if (!normalizedField.isEmpty()) {
                requestedSet.add(normalizedField);
            }
        }
        if (requestedSet.isEmpty()) {
            throw new BadRequestException("Select at least one response field for endpoint: " + endpoint.getMethod() + " " + endpoint.getPath());
        }

        List<String> normalizedFields = allowedFields.stream()
                .filter(requestedSet::contains)
                .toList();
        if (normalizedFields.size() != requestedSet.size()) {
            throw new BadRequestException("One or more selected response fields are invalid for endpoint: " + endpoint.getMethod() + " " + endpoint.getPath());
        }
        return normalizedFields;
    }

    private String serializeEndpointSelections(List<EndpointScopeSelection> endpointSelections) {
        if (endpointSelections == null || endpointSelections.isEmpty()) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(endpointSelections);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Unable to store endpoint access scope.");
        }
    }

    private String normalizeRequiredValue(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException(message);
        }
        return value.trim();
    }
}
