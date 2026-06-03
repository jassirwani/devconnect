package com.portal.devconnect.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;

@Component
public class DatabaseBootstrapConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseBootstrapConfig.class);

    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${devconnect.admin.bootstrap.enabled:false}")
    private boolean adminBootstrapEnabled;

    @Value("${devconnect.admin.email:admin@cntxt.com}")
    private String adminEmail;

    @Value("${devconnect.admin.password:}")
    private String adminPassword;

    public DatabaseBootstrapConfig(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void bootstrapSchemaAndAdmin() {
        try {
            jdbcTemplate.execute("ALTER TABLE consumer_apps ADD COLUMN IF NOT EXISTS status VARCHAR(32)");
            jdbcTemplate.update("UPDATE consumer_apps SET status = 'APPROVED' WHERE status IS NULL OR TRIM(status) = ''");

            jdbcTemplate.execute("ALTER TABLE developer_accounts ADD COLUMN IF NOT EXISTS role VARCHAR(24)");
            jdbcTemplate.execute("ALTER TABLE developer_accounts ADD COLUMN IF NOT EXISTS consumer_category VARCHAR(24)");
            jdbcTemplate.execute("ALTER TABLE developer_accounts ADD COLUMN IF NOT EXISTS account_status VARCHAR(24)");
            jdbcTemplate.update("UPDATE developer_accounts SET role = 'CONSUMER' WHERE role IS NULL OR TRIM(role) = ''");
            jdbcTemplate.update(
                    "UPDATE developer_accounts SET consumer_category = CASE " +
                            "WHEN LOWER(email) LIKE ? THEN 'INTERNAL' ELSE 'EXTERNAL' END " +
                            "WHERE consumer_category IS NULL OR TRIM(consumer_category) = ''",
                    "%@cntxt.com"
            );
            jdbcTemplate.update("UPDATE developer_accounts SET account_status = 'APPROVED' WHERE account_status IS NULL OR TRIM(account_status) = ''");

            jdbcTemplate.execute(
                    "CREATE TABLE IF NOT EXISTS api_publications (" +
                            "api_id VARCHAR(120) PRIMARY KEY," +
                            "audience VARCHAR(24) NOT NULL," +
                            "published BOOLEAN NOT NULL," +
                            "updated_at TIMESTAMP NOT NULL" +
                            ")"
            );
            jdbcTemplate.execute("ALTER TABLE api_subscriptions ADD COLUMN IF NOT EXISTS requested_scope CLOB");
            seedHrApiPublication();

            if (adminBootstrapEnabled) {
                ensureDefaultAdminAccount();
            }
        } catch (Exception ex) {
            // Keep startup resilient for first-run ordering; JPA may create table afterward.
            log.warn("Database bootstrap warning: {}", ex.getMessage());
        }
    }

    private void ensureDefaultAdminAccount() {
        if (adminPassword == null || adminPassword.isBlank()) {
            log.warn("Admin bootstrap is enabled but devconnect.admin.password is not set. Skipping admin seeding.");
            return;
        }

        try {
            Integer exists = jdbcTemplate.queryForObject(
                    "SELECT 1 FROM developer_accounts WHERE email = ?",
                    Integer.class,
                    adminEmail
            );
            if (exists != null) {
                return;
            }
        } catch (EmptyResultDataAccessException ignored) {
            // continue with insert
        }

        Timestamp now = Timestamp.from(Instant.now());
        String accountId = "dev_admin_0001";
        String encodedPassword = passwordEncoder.encode(adminPassword);

        jdbcTemplate.update(
                "INSERT INTO developer_accounts " +
                        "(id, full_name, email, password_hash, company, use_case, role, consumer_category, account_status, created_at, client_id, client_secret, api_key) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                accountId,
                "Portal Administrator",
                adminEmail,
                encodedPassword,
                "CNTXT",
                "Portal administration",
                "ADMIN",
                "INTERNAL",
                "APPROVED",
                now,
                "cid_admin_default",
                "cs_admin_default",
                "api_admin_default"
        );
        log.info("Seeded default admin account: {}", adminEmail);
    }

    private void seedHrApiPublication() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM api_publications WHERE api_id = ?",
                Integer.class,
                "hr-workforce-api"
        );
        if (count != null && count > 0) {
            return;
        }

        jdbcTemplate.update(
                "INSERT INTO api_publications (api_id, audience, published, updated_at) VALUES (?, ?, ?, ?)",
                "hr-workforce-api",
                "EXTERNAL",
                true,
                Timestamp.from(Instant.now())
        );
    }
}
