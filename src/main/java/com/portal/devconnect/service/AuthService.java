package com.portal.devconnect.service;

import com.portal.devconnect.dto.auth.AuthResponse;
import com.portal.devconnect.dto.auth.ForgotPasswordConfirmRequest;
import com.portal.devconnect.dto.auth.ForgotPasswordRequest;
import com.portal.devconnect.dto.auth.LoginRequest;
import com.portal.devconnect.dto.auth.RegisterRequest;
import com.portal.devconnect.exception.BadRequestException;
import com.portal.devconnect.exception.UnauthorizedException;
import com.portal.devconnect.model.DeveloperAccount;
import com.portal.devconnect.model.DeveloperCredential;
import com.portal.devconnect.persistence.entity.AuthTokenEntity;
import com.portal.devconnect.persistence.entity.DeveloperAccountEntity;
import com.portal.devconnect.persistence.entity.PasswordResetTokenEntity;
import com.portal.devconnect.persistence.repository.AuthTokenRepository;
import com.portal.devconnect.persistence.repository.DeveloperAccountRepository;
import com.portal.devconnect.persistence.repository.PasswordResetTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CONSUMER = "CONSUMER";
    public static final String CATEGORY_INTERNAL = "INTERNAL";
    public static final String CATEGORY_EXTERNAL = "EXTERNAL";
    public static final String ACCOUNT_STATUS_PENDING = "PENDING";
    public static final String ACCOUNT_STATUS_APPROVED = "APPROVED";
    public static final String ACCOUNT_STATUS_DECLINED = "DECLINED";
    public static final String ACCOUNT_STATUS_REVOKED = "REVOKED";
    public static final String CNTXT_DOMAIN_SUFFIX = "@cntxt.com";
    public static final String CNTXT_COMPANY = "CNTXT";

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final int RESET_CODE_EXPIRY_MINUTES = 10;

    private final DeveloperAccountRepository accountRepository;
    private final AuthTokenRepository authTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(DeveloperAccountRepository accountRepository,
                       AuthTokenRepository authTokenRepository,
                       PasswordResetTokenRepository passwordResetTokenRepository) {
        this.accountRepository = accountRepository;
        this.authTokenRepository = authTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
    }

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        if (accountRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email is already registered");
        }
        ensureCntxtCompany(request.getCompany());

        String accountId = "dev_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        DeveloperCredential credential = new DeveloperCredential(
                "cid_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16),
                "cs_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24),
                "api_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24)
        );
        String consumerCategory = resolveConsumerCategory(normalizedEmail);

        DeveloperAccountEntity entity = new DeveloperAccountEntity();
        entity.setId(accountId);
        entity.setFullName(request.getFullName().trim());
        entity.setEmail(normalizedEmail);
        entity.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        entity.setCompany(CNTXT_COMPANY);
        entity.setUseCase(request.getUseCase().trim());
        entity.setRole(ROLE_CONSUMER);
        entity.setConsumerCategory(consumerCategory);
        entity.setAccountStatus(ACCOUNT_STATUS_PENDING);
        entity.setCreatedAt(Instant.now());
        entity.setClientId(credential.getClientId());
        entity.setClientSecret(credential.getClientSecret());
        entity.setApiKey(credential.getApiKey());
        accountRepository.save(entity);

        DeveloperAccount account = toModel(entity);

        return new AuthResponse(
                null,
                "Bearer",
                account.getId(),
                account.getFullName(),
                account.getEmail(),
                account.getRole(),
                account.getConsumerCategory(),
                "Registration submitted. Admin approval is required before login."
        );
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        DeveloperAccountEntity entity = accountRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), entity.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        String accountStatus = defaultAccountStatus(entity.getAccountStatus());
        if (!ACCOUNT_STATUS_APPROVED.equalsIgnoreCase(accountStatus)) {
            if (ACCOUNT_STATUS_PENDING.equals(accountStatus)) {
                throw new UnauthorizedException("Your account is pending admin approval.");
            }
            if (ACCOUNT_STATUS_DECLINED.equals(accountStatus)) {
                throw new UnauthorizedException("Your account registration was declined.");
            }
            if (ACCOUNT_STATUS_REVOKED.equals(accountStatus)) {
                throw new UnauthorizedException("Your account access has been revoked.");
            }
            throw new UnauthorizedException("Your account is not approved for login.");
        }

        DeveloperAccount account = toModel(entity);
        String token = issueToken(account.getId());
        return new AuthResponse(
                token,
                "Bearer",
                account.getId(),
                account.getFullName(),
                account.getEmail(),
                account.getRole(),
                account.getConsumerCategory(),
                "Login successful"
        );
    }

    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        Optional<DeveloperAccountEntity> accountOptional = accountRepository.findByEmail(normalizedEmail);
        if (accountOptional.isEmpty()) {
            return;
        }

        DeveloperAccountEntity account = accountOptional.get();
        Instant now = Instant.now();
        passwordResetTokenRepository.findByAccountIdAndUsedAtIsNull(account.getId()).forEach(token -> {
            token.setUsedAt(now);
            passwordResetTokenRepository.save(token);
        });

        String resetCode = generateResetCode();
        PasswordResetTokenEntity token = new PasswordResetTokenEntity();
        token.setId("prt_" + UUID.randomUUID().toString().replace("-", ""));
        token.setAccountId(account.getId());
        token.setCodeHash(passwordEncoder.encode(resetCode));
        token.setCreatedAt(now);
        token.setExpiresAt(now.plusSeconds(RESET_CODE_EXPIRY_MINUTES * 60L));
        passwordResetTokenRepository.save(token);

        log.info("Password reset code generated for account {}. Code: {}", account.getEmail(), resetCode);
    }

    @Transactional
    public void confirmPasswordReset(ForgotPasswordConfirmRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        DeveloperAccountEntity account = accountRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("Invalid reset code or email"));

        PasswordResetTokenEntity token = passwordResetTokenRepository
                .findFirstByAccountIdAndUsedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(account.getId(), Instant.now())
                .orElseThrow(() -> new BadRequestException("Invalid reset code or email"));

        if (!passwordEncoder.matches(request.getResetCode().trim(), token.getCodeHash())) {
            throw new BadRequestException("Invalid reset code or email");
        }

        account.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        accountRepository.save(account);

        token.setUsedAt(Instant.now());
        passwordResetTokenRepository.save(token);
    }

    public DeveloperAccount getAuthenticatedAccount(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }

        String token = authorizationHeader.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            throw new UnauthorizedException("Token is required");
        }

        AuthTokenEntity tokenEntity = authTokenRepository.findById(token)
                .orElseThrow(() -> new UnauthorizedException("Invalid or expired token"));

        DeveloperAccountEntity entity = accountRepository.findById(tokenEntity.getAccountId())
                .orElseThrow(() -> new UnauthorizedException("Account not found"));
        return toModel(entity);
    }

    public Optional<DeveloperAccount> tryGetAuthenticatedAccount(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(getAuthenticatedAccount(authorizationHeader));
    }

    public DeveloperAccount requireAdmin(String authorizationHeader) {
        DeveloperAccount account = getAuthenticatedAccount(authorizationHeader);
        if (!ROLE_ADMIN.equalsIgnoreCase(account.getRole())) {
            throw new UnauthorizedException("Admin access is required");
        }
        return account;
    }

    private DeveloperAccount toModel(DeveloperAccountEntity entity) {
        if (entity == null) {
            throw new UnauthorizedException("Invalid or expired token");
        }
        return new DeveloperAccount(
                entity.getId(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getCompany(),
                entity.getUseCase(),
                defaultRole(entity.getRole()),
                defaultCategory(entity.getConsumerCategory()),
                defaultAccountStatus(entity.getAccountStatus()),
                entity.getCreatedAt(),
                new DeveloperCredential(
                        entity.getClientId(),
                        entity.getClientSecret(),
                        entity.getApiKey()
                )
        );
    }

    private String issueToken(String accountId) {
        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        AuthTokenEntity entity = new AuthTokenEntity();
        entity.setToken(token);
        entity.setAccountId(accountId);
        entity.setIssuedAt(Instant.now());
        authTokenRepository.save(entity);
        return token;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void ensureCntxtCompany(String company) {
        if (company == null || !CNTXT_COMPANY.equalsIgnoreCase(company.trim())) {
            throw new BadRequestException("Company must be CNTXT");
        }
    }

    private String resolveConsumerCategory(String normalizedEmail) {
        return normalizedEmail.endsWith(CNTXT_DOMAIN_SUFFIX) ? CATEGORY_INTERNAL : CATEGORY_EXTERNAL;
    }

    private String defaultRole(String role) {
        if (role == null || role.isBlank()) {
            return ROLE_CONSUMER;
        }
        return role.trim().toUpperCase(Locale.ROOT);
    }

    private String defaultCategory(String consumerCategory) {
        if (consumerCategory == null || consumerCategory.isBlank()) {
            return CATEGORY_EXTERNAL;
        }
        return consumerCategory.trim().toUpperCase(Locale.ROOT);
    }

    private String defaultAccountStatus(String accountStatus) {
        if (accountStatus == null || accountStatus.isBlank()) {
            return ACCOUNT_STATUS_APPROVED;
        }
        return accountStatus.trim().toUpperCase(Locale.ROOT);
    }

    private String generateResetCode() {
        int value = secureRandom.nextInt(1_000_000);
        return String.format("%06d", value);
    }
}
