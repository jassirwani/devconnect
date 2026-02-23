package com.portal.devconnect.controller;

import com.portal.devconnect.dto.portal.AppCreateRequest;
import com.portal.devconnect.dto.portal.AppSummaryResponse;
import com.portal.devconnect.dto.portal.AppUpdateRequest;
import com.portal.devconnect.dto.portal.ApiDetailResponse;
import com.portal.devconnect.dto.portal.CredentialRegenerationResponse;
import com.portal.devconnect.dto.portal.ProfileResponse;
import com.portal.devconnect.dto.portal.SubscriptionRequest;
import com.portal.devconnect.dto.portal.SubscriptionResponse;
import com.portal.devconnect.model.ApiProduct;
import com.portal.devconnect.model.DeveloperAccount;
import com.portal.devconnect.service.AuthService;
import com.portal.devconnect.service.DeveloperPortalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portal")
@Tag(name = "Developer Portal", description = "Profile, subscriptions, and developer resources")
public class DeveloperPortalController {

    private final AuthService authService;
    private final DeveloperPortalService portalService;

    public DeveloperPortalController(AuthService authService, DeveloperPortalService portalService) {
        this.authService = authService;
        this.portalService = portalService;
    }

    @GetMapping("/apis")
    @Operation(summary = "List available APIs")
    public ResponseEntity<List<ApiProduct>> listApis(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        DeveloperAccount account = authService.tryGetAuthenticatedAccount(authorizationHeader).orElse(null);
        if (account != null && AuthService.ROLE_ADMIN.equalsIgnoreCase(account.getRole())) {
            return ResponseEntity.ok(portalService.getPublishedCatalogForAdmin());
        }
        return ResponseEntity.ok(portalService.getCatalog(portalService.resolveConsumerCategoryOrExternal(account)));
    }

    @GetMapping("/apis/{apiId}")
    @Operation(summary = "Get detailed API documentation for one API")
    public ResponseEntity<ApiDetailResponse> apiDetails(
            @PathVariable String apiId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        DeveloperAccount account = authService.tryGetAuthenticatedAccount(authorizationHeader).orElse(null);
        if (account != null && AuthService.ROLE_ADMIN.equalsIgnoreCase(account.getRole())) {
            return ResponseEntity.ok(portalService.getPublishedApiDetailsForAdmin(apiId));
        }
        return ResponseEntity.ok(portalService.getApiDetails(apiId, portalService.resolveConsumerCategoryOrExternal(account)));
    }

    @GetMapping("/apps")
    @Operation(
            summary = "List developer applications",
            security = @SecurityRequirement(name = "bearerAuth"),
            parameters = @Parameter(name = "Authorization", description = "Bearer token")
    )
    public ResponseEntity<List<AppSummaryResponse>> listApps(@RequestHeader("Authorization") String authorizationHeader) {
        DeveloperAccount account = authService.getAuthenticatedAccount(authorizationHeader);
        return ResponseEntity.ok(portalService.listApps(account));
    }

    @PostMapping("/apps")
    @Operation(
            summary = "Create developer application",
            security = @SecurityRequirement(name = "bearerAuth"),
            parameters = @Parameter(name = "Authorization", description = "Bearer token")
    )
    public ResponseEntity<AppSummaryResponse> createApp(@RequestHeader("Authorization") String authorizationHeader,
                                                        @Valid @RequestBody AppCreateRequest request) {
        DeveloperAccount account = authService.getAuthenticatedAccount(authorizationHeader);
        return ResponseEntity.ok(portalService.createApp(request, account));
    }

    @PutMapping("/apps/{appId}")
    @Operation(
            summary = "Update developer application",
            security = @SecurityRequirement(name = "bearerAuth"),
            parameters = @Parameter(name = "Authorization", description = "Bearer token")
    )
    public ResponseEntity<AppSummaryResponse> updateApp(@RequestHeader("Authorization") String authorizationHeader,
                                                        @PathVariable String appId,
                                                        @Valid @RequestBody AppUpdateRequest request) {
        DeveloperAccount account = authService.getAuthenticatedAccount(authorizationHeader);
        return ResponseEntity.ok(portalService.updateApp(appId, request, account));
    }

    @GetMapping("/profile")
    @Operation(
            summary = "Get authenticated developer profile",
            security = @SecurityRequirement(name = "bearerAuth"),
            parameters = @Parameter(name = "Authorization", description = "Bearer token")
    )
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(hidden = true)))
    public ResponseEntity<ProfileResponse> profile(@RequestHeader("Authorization") String authorizationHeader) {
        DeveloperAccount account = authService.getAuthenticatedAccount(authorizationHeader);
        return ResponseEntity.ok(portalService.buildProfile(account));
    }

    @PostMapping("/subscriptions")
    @Operation(
            summary = "Subscribe an app to an API",
            security = @SecurityRequirement(name = "bearerAuth"),
            parameters = @Parameter(name = "Authorization", description = "Bearer token")
    )
    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(hidden = true)))
    public ResponseEntity<SubscriptionResponse> subscribe(@RequestHeader("Authorization") String authorizationHeader,
                                                          @Valid @RequestBody SubscriptionRequest request) {
        DeveloperAccount account = authService.getAuthenticatedAccount(authorizationHeader);
        return ResponseEntity.ok(portalService.subscribe(
                request.getApiId(),
                request.getAppId(),
                account
        ));
    }

    @DeleteMapping("/apps/{appId}/subscriptions/{apiId}")
    @Operation(
            summary = "Unsubscribe an app from an API",
            security = @SecurityRequirement(name = "bearerAuth"),
            parameters = @Parameter(name = "Authorization", description = "Bearer token")
    )
    public ResponseEntity<Map<String, String>> unsubscribe(@RequestHeader("Authorization") String authorizationHeader,
                                                           @PathVariable String appId,
                                                           @PathVariable String apiId) {
        DeveloperAccount account = authService.getAuthenticatedAccount(authorizationHeader);
        portalService.unsubscribe(appId, apiId, account);
        return ResponseEntity.ok(Map.of("message", "Subscription removed"));
    }

    @PostMapping("/apps/{appId}/credentials/regenerate")
    @Operation(
            summary = "Regenerate app credentials",
            security = @SecurityRequirement(name = "bearerAuth"),
            parameters = @Parameter(name = "Authorization", description = "Bearer token")
    )
    public ResponseEntity<CredentialRegenerationResponse> regenerateCredentials(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String appId) {
        DeveloperAccount account = authService.getAuthenticatedAccount(authorizationHeader);
        return ResponseEntity.ok(portalService.regenerateCredentials(appId, account));
    }

    @GetMapping("/analytics")
    @Operation(summary = "Sample analytics API")
    public ResponseEntity<Map<String, Object>> sampleAnalytics() {
        return ResponseEntity.ok(Map.of(
                "dailyActiveDevelopers", 1824,
                "requestsLast24Hours", 438_120,
                "errorRatePercent", 0.18
        ));
    }

    @GetMapping("/webhooks")
    @Operation(summary = "Sample webhooks API")
    public ResponseEntity<Map<String, Object>> sampleWebhooks() {
        return ResponseEntity.ok(Map.of(
                "events", List.of("subscription.created", "key.rotated", "quota.reached"),
                "deliveryFormat", "JSON",
                "signatureHeader", "X-Portal-Signature"
        ));
    }
}
