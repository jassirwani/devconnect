package com.portal.devconnect.controller;

import com.portal.devconnect.dto.admin.AdminApiPublicationRequest;
import com.portal.devconnect.dto.admin.AdminApiResponse;
import com.portal.devconnect.dto.admin.AdminActiveConsumerResponse;
import com.portal.devconnect.dto.admin.AdminAppResponse;
import com.portal.devconnect.dto.admin.AdminConsumerResponse;
import com.portal.devconnect.dto.admin.AdminDecisionRequest;
import com.portal.devconnect.dto.admin.AdminSubscriptionResponse;
import com.portal.devconnect.model.DeveloperAccount;
import com.portal.devconnect.service.AdminPortalService;
import com.portal.devconnect.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Administrative operations for API publication and approvals")
public class AdminController {

    private final AuthService authService;
    private final AdminPortalService adminPortalService;

    public AdminController(AuthService authService, AdminPortalService adminPortalService) {
        this.authService = authService;
        this.adminPortalService = adminPortalService;
    }

    @GetMapping("/consumers")
    @Operation(summary = "List registered consumers")
    public ResponseEntity<List<AdminConsumerResponse>> consumers(@RequestHeader("Authorization") String authorizationHeader) {
        DeveloperAccount admin = authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.listConsumers(admin.getId()));
    }

    @GetMapping("/consumers/active")
    @Operation(summary = "List approved consumers with their applications")
    public ResponseEntity<List<AdminActiveConsumerResponse>> activeConsumers(@RequestHeader("Authorization") String authorizationHeader) {
        DeveloperAccount admin = authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.listActiveConsumersWithApps(admin.getId()));
    }

    @PostMapping("/consumers/{consumerId}/decision")
    @Operation(summary = "Approve or decline a consumer registration request")
    public ResponseEntity<AdminConsumerResponse> decideConsumer(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String consumerId,
            @Valid @RequestBody AdminDecisionRequest request) {
        authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.decideConsumerStatus(consumerId, request.getDecision()));
    }

    @PostMapping("/consumers/{consumerId}/revoke")
    @Operation(summary = "Revoke an approved consumer")
    public ResponseEntity<AdminConsumerResponse> revokeConsumer(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String consumerId) {
        authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.revokeConsumer(consumerId));
    }

    @GetMapping("/apis")
    @Operation(summary = "List APIs with publication state and audience category")
    public ResponseEntity<List<AdminApiResponse>> apis(@RequestHeader("Authorization") String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.listApis());
    }

    @PutMapping("/apis/{apiId}/publication")
    @Operation(summary = "Publish or unpublish API and assign target audience")
    public ResponseEntity<AdminApiResponse> updatePublication(@RequestHeader("Authorization") String authorizationHeader,
                                                              @PathVariable String apiId,
                                                              @Valid @RequestBody AdminApiPublicationRequest request) {
        authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.updateApiPublication(apiId, request.getAudience(), request.isPublished()));
    }

    @GetMapping("/apps")
    @Operation(summary = "List all registered apps")
    public ResponseEntity<List<AdminAppResponse>> apps(@RequestHeader("Authorization") String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.listApps());
    }

    @PostMapping("/apps/{appId}/decision")
    @Operation(summary = "Approve, decline, or revoke an application")
    public ResponseEntity<AdminAppResponse> decideApp(@RequestHeader("Authorization") String authorizationHeader,
                                                      @PathVariable String appId,
                                                      @Valid @RequestBody AdminDecisionRequest request) {
        authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.decideAppStatus(appId, request.getDecision()));
    }

    @PostMapping("/apps/{appId}/credentials/revoke")
    @Operation(summary = "Revoke credentials for an application")
    public ResponseEntity<AdminAppResponse> revokeCredentials(@RequestHeader("Authorization") String authorizationHeader,
                                                              @PathVariable String appId) {
        authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.revokeCredentials(appId));
    }

    @GetMapping("/subscriptions")
    @Operation(summary = "List all subscription requests")
    public ResponseEntity<List<AdminSubscriptionResponse>> subscriptions(@RequestHeader("Authorization") String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.listSubscriptions());
    }

    @PostMapping("/apps/{appId}/subscriptions/{apiId}/decision")
    @Operation(summary = "Approve, decline, or revoke API access for an app")
    public ResponseEntity<AdminSubscriptionResponse> decideSubscription(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable String appId,
            @PathVariable String apiId,
            @Valid @RequestBody AdminDecisionRequest request) {
        authService.requireAdmin(authorizationHeader);
        return ResponseEntity.ok(adminPortalService.decideSubscription(appId, apiId, request.getDecision()));
    }
}
