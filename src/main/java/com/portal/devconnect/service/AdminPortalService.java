package com.portal.devconnect.service;

import com.portal.devconnect.dto.admin.AdminApiResponse;
import com.portal.devconnect.dto.admin.AdminActiveConsumerResponse;
import com.portal.devconnect.dto.admin.AdminActiveConsumerResponse.AdminActiveAppResponse;
import com.portal.devconnect.dto.admin.AdminAppResponse;
import com.portal.devconnect.dto.admin.AdminConsumerResponse;
import com.portal.devconnect.dto.admin.AdminSubscriptionResponse;
import com.portal.devconnect.exception.BadRequestException;
import com.portal.devconnect.model.ApiProduct;
import com.portal.devconnect.persistence.entity.ApiPublicationEntity;
import com.portal.devconnect.persistence.entity.ApiSubscriptionEntity;
import com.portal.devconnect.persistence.entity.ConsumerAppEntity;
import com.portal.devconnect.persistence.entity.DeveloperAccountEntity;
import com.portal.devconnect.persistence.repository.ApiSubscriptionRepository;
import com.portal.devconnect.persistence.repository.ConsumerAppRepository;
import com.portal.devconnect.persistence.repository.DeveloperAccountRepository;
import com.portal.devconnect.spec.ApiSpecCatalogService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AdminPortalService {

    private final DeveloperAccountRepository developerAccountRepository;
    private final ConsumerAppRepository consumerAppRepository;
    private final ApiSubscriptionRepository apiSubscriptionRepository;
    private final DeveloperPortalService developerPortalService;
    private final ApiSpecCatalogService apiSpecCatalogService;

    public AdminPortalService(DeveloperAccountRepository developerAccountRepository,
                              ConsumerAppRepository consumerAppRepository,
                              ApiSubscriptionRepository apiSubscriptionRepository,
                              DeveloperPortalService developerPortalService,
                              ApiSpecCatalogService apiSpecCatalogService) {
        this.developerAccountRepository = developerAccountRepository;
        this.consumerAppRepository = consumerAppRepository;
        this.apiSubscriptionRepository = apiSubscriptionRepository;
        this.developerPortalService = developerPortalService;
        this.apiSpecCatalogService = apiSpecCatalogService;
    }

    public List<AdminConsumerResponse> listConsumers(String adminAccountId) {
        return developerAccountRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(account -> !account.getId().equals(adminAccountId))
                .filter(account -> AuthService.ACCOUNT_STATUS_PENDING.equals(normalize(account.getAccountStatus(), AuthService.ACCOUNT_STATUS_PENDING)))
                .map(account -> new AdminConsumerResponse(
                        account.getId(),
                        account.getFullName(),
                        account.getEmail(),
                        account.getCompany(),
                        normalize(account.getRole(), AuthService.ROLE_CONSUMER),
                        normalize(account.getConsumerCategory(), AuthService.CATEGORY_EXTERNAL),
                        normalize(account.getAccountStatus(), AuthService.ACCOUNT_STATUS_PENDING),
                        account.getCreatedAt()
                ))
                .toList();
    }

    public AdminConsumerResponse decideConsumerStatus(String consumerId, String decision) {
        DeveloperAccountEntity consumer = developerAccountRepository.findById(consumerId)
                .orElseThrow(() -> new BadRequestException("Unknown consumer id: " + consumerId));
        if (AuthService.ROLE_ADMIN.equalsIgnoreCase(normalize(consumer.getRole(), AuthService.ROLE_CONSUMER))) {
            throw new BadRequestException("Admin account status cannot be modified from this action.");
        }

        String normalizedDecision = normalize(decision, "");
        switch (normalizedDecision) {
            case "APPROVE" -> consumer.setAccountStatus(AuthService.ACCOUNT_STATUS_APPROVED);
            case "DECLINE", "REJECT" -> consumer.setAccountStatus(AuthService.ACCOUNT_STATUS_DECLINED);
            default -> throw new BadRequestException("Decision must be APPROVE or DECLINE");
        }
        DeveloperAccountEntity saved = developerAccountRepository.save(consumer);
        return new AdminConsumerResponse(
                saved.getId(),
                saved.getFullName(),
                saved.getEmail(),
                saved.getCompany(),
                normalize(saved.getRole(), AuthService.ROLE_CONSUMER),
                normalize(saved.getConsumerCategory(), AuthService.CATEGORY_EXTERNAL),
                normalize(saved.getAccountStatus(), AuthService.ACCOUNT_STATUS_PENDING),
                saved.getCreatedAt()
        );
    }

    public AdminConsumerResponse revokeConsumer(String consumerId) {
        DeveloperAccountEntity consumer = developerAccountRepository.findById(consumerId)
                .orElseThrow(() -> new BadRequestException("Unknown consumer id: " + consumerId));
        if (AuthService.ROLE_ADMIN.equalsIgnoreCase(normalize(consumer.getRole(), AuthService.ROLE_CONSUMER))) {
            throw new BadRequestException("Admin account cannot be revoked.");
        }
        consumer.setAccountStatus(AuthService.ACCOUNT_STATUS_REVOKED);
        DeveloperAccountEntity saved = developerAccountRepository.save(consumer);
        return new AdminConsumerResponse(
                saved.getId(),
                saved.getFullName(),
                saved.getEmail(),
                saved.getCompany(),
                normalize(saved.getRole(), AuthService.ROLE_CONSUMER),
                normalize(saved.getConsumerCategory(), AuthService.CATEGORY_EXTERNAL),
                normalize(saved.getAccountStatus(), AuthService.ACCOUNT_STATUS_PENDING),
                saved.getCreatedAt()
        );
    }

    public List<AdminApiResponse> listApis() {
        Map<String, ApiPublicationEntity> publicationByApiId = developerPortalService.publicationByApiId();
        List<ApiProduct> allCatalog = apiSpecCatalogService.getCatalog();

        return allCatalog.stream()
                .map(api -> {
                    ApiPublicationEntity publication = publicationByApiId.get(api.getId());
                    String audience = publication == null
                            ? AuthService.CATEGORY_EXTERNAL
                            : normalize(publication.getAudience(), AuthService.CATEGORY_EXTERNAL);
                    boolean published = publication != null && publication.isPublished();
                    return new AdminApiResponse(api.getId(), api.getName(), api.getPlan(), audience, published);
                })
                .toList();
    }

    public AdminApiResponse updateApiPublication(String apiId, String audience, boolean published) {
        ApiProduct api = apiSpecCatalogService.getCatalog().stream()
                .filter(entry -> entry.getId().equals(apiId))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Unknown API id: " + apiId));

        ApiPublicationEntity updated = developerPortalService.upsertApiPublication(apiId, audience, published);
        return new AdminApiResponse(
                api.getId(),
                api.getName(),
                api.getPlan(),
                normalize(updated.getAudience(), AuthService.CATEGORY_EXTERNAL),
                updated.isPublished()
        );
    }

    public List<AdminAppResponse> listApps() {
        Map<String, DeveloperAccountEntity> ownerById = developerAccountRepository.findAll().stream()
                .collect(Collectors.toMap(DeveloperAccountEntity::getId, Function.identity()));

        return consumerAppRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(app -> DeveloperPortalService.APP_STATUS_PENDING.equals(normalize(app.getStatus(), DeveloperPortalService.APP_STATUS_PENDING)))
                .map(app -> new AdminAppResponse(
                        app.getAppId(),
                        app.getAppName(),
                        app.getAppDescription(),
                        normalize(app.getStatus(), DeveloperPortalService.APP_STATUS_PENDING),
                        app.getDeveloperId(),
                        ownerById.get(app.getDeveloperId()) == null ? "unknown" : ownerById.get(app.getDeveloperId()).getEmail(),
                        app.getCreatedAt(),
                        apiSubscriptionRepository.countByAppIdAndStatus(app.getAppId(), DeveloperPortalService.SUB_STATUS_ACTIVE)
                ))
                .toList();
    }

    public AdminAppResponse decideAppStatus(String appId, String decision) {
        ConsumerAppEntity updated = developerPortalService.decideAppStatus(appId, decision);
        String ownerEmail = developerAccountRepository.findById(updated.getDeveloperId())
                .map(DeveloperAccountEntity::getEmail)
                .orElse("unknown");

        return new AdminAppResponse(
                updated.getAppId(),
                updated.getAppName(),
                updated.getAppDescription(),
                normalize(updated.getStatus(), DeveloperPortalService.APP_STATUS_PENDING),
                updated.getDeveloperId(),
                ownerEmail,
                updated.getCreatedAt(),
                apiSubscriptionRepository.countByAppIdAndStatus(updated.getAppId(), DeveloperPortalService.SUB_STATUS_ACTIVE)
        );
    }

    public AdminAppResponse revokeCredentials(String appId) {
        ConsumerAppEntity updated = developerPortalService.revokeAppCredentials(appId);
        String ownerEmail = developerAccountRepository.findById(updated.getDeveloperId())
                .map(DeveloperAccountEntity::getEmail)
                .orElse("unknown");

        return new AdminAppResponse(
                updated.getAppId(),
                updated.getAppName(),
                updated.getAppDescription(),
                normalize(updated.getStatus(), DeveloperPortalService.APP_STATUS_PENDING),
                updated.getDeveloperId(),
                ownerEmail,
                updated.getCreatedAt(),
                apiSubscriptionRepository.countByAppIdAndStatus(updated.getAppId(), DeveloperPortalService.SUB_STATUS_ACTIVE)
        );
    }

    public List<AdminSubscriptionResponse> listSubscriptions() {
        Map<String, ConsumerAppEntity> appById = consumerAppRepository.findAll().stream()
                .collect(Collectors.toMap(ConsumerAppEntity::getAppId, Function.identity()));
        Map<String, DeveloperAccountEntity> ownerById = developerAccountRepository.findAll().stream()
                .collect(Collectors.toMap(DeveloperAccountEntity::getId, Function.identity()));

        return apiSubscriptionRepository.findAllByOrderBySubscribedAtDesc().stream()
                .filter(subscription -> DeveloperPortalService.SUB_STATUS_PENDING.equals(
                        normalize(subscription.getStatus(), DeveloperPortalService.SUB_STATUS_PENDING)))
                .map(subscription -> {
                    ConsumerAppEntity app = appById.get(subscription.getAppId());
                    DeveloperAccountEntity owner = app == null ? null : ownerById.get(app.getDeveloperId());
                    String apiName = safeApiName(subscription.getApiId());
                    return new AdminSubscriptionResponse(
                            subscription.getAppId(),
                            app == null ? "Unknown app" : app.getAppName(),
                            app == null ? "unknown" : app.getDeveloperId(),
                            owner == null ? "unknown" : owner.getEmail(),
                            subscription.getApiId(),
                            apiName,
                            normalize(subscription.getStatus(), DeveloperPortalService.SUB_STATUS_PENDING),
                            subscription.getSubscribedAt(),
                            developerPortalService.parseEndpointSelections(subscription.getRequestedScope())
                    );
                })
                .toList();
    }

    public AdminSubscriptionResponse decideSubscription(String appId, String apiId, String decision) {
        ApiSubscriptionEntity updated = developerPortalService.decideSubscription(appId, apiId, decision);
        ConsumerAppEntity app = consumerAppRepository.findByAppId(updated.getAppId()).orElse(null);
        DeveloperAccountEntity owner = app == null ? null : developerAccountRepository.findById(app.getDeveloperId()).orElse(null);
        return new AdminSubscriptionResponse(
                updated.getAppId(),
                app == null ? "Unknown app" : app.getAppName(),
                app == null ? "unknown" : app.getDeveloperId(),
                owner == null ? "unknown" : owner.getEmail(),
                updated.getApiId(),
                safeApiName(updated.getApiId()),
                normalize(updated.getStatus(), DeveloperPortalService.SUB_STATUS_PENDING),
                updated.getSubscribedAt(),
                developerPortalService.parseEndpointSelections(updated.getRequestedScope())
        );
    }

    public List<AdminActiveConsumerResponse> listActiveConsumersWithApps(String adminAccountId) {
        Map<String, List<ConsumerAppEntity>> appsByDeveloper = consumerAppRepository.findAll().stream()
                .collect(Collectors.groupingBy(ConsumerAppEntity::getDeveloperId));

        return developerAccountRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(account -> !account.getId().equals(adminAccountId))
                .filter(account -> !AuthService.ROLE_ADMIN.equalsIgnoreCase(normalize(account.getRole(), AuthService.ROLE_CONSUMER)))
                .filter(account -> AuthService.ACCOUNT_STATUS_APPROVED.equals(normalize(account.getAccountStatus(), AuthService.ACCOUNT_STATUS_PENDING)))
                .map(account -> {
                    List<AdminActiveAppResponse> apps = appsByDeveloper.getOrDefault(account.getId(), List.of()).stream()
                            .map(app -> new AdminActiveAppResponse(
                                    app.getAppId(),
                                    app.getAppName(),
                                    normalize(app.getStatus(), DeveloperPortalService.APP_STATUS_PENDING),
                                    app.getCreatedAt(),
                                    apiSubscriptionRepository.countByAppIdAndStatus(app.getAppId(), DeveloperPortalService.SUB_STATUS_ACTIVE)
                            ))
                            .toList();
                    return new AdminActiveConsumerResponse(
                            account.getId(),
                            account.getFullName(),
                            account.getEmail(),
                            normalize(account.getConsumerCategory(), AuthService.CATEGORY_EXTERNAL),
                            normalize(account.getAccountStatus(), AuthService.ACCOUNT_STATUS_PENDING),
                            apps
                    );
                })
                .toList();
    }

    private String safeApiName(String apiId) {
        try {
            return apiSpecCatalogService.getApiName(apiId);
        } catch (Exception ignored) {
            return "Unknown API";
        }
    }

    private String normalize(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
