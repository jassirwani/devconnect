package com.portal.devconnect.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;

import java.sql.Timestamp;
import java.time.Instant;

@Component
public class DatabaseBootstrapConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseBootstrapConfig.class);
    private static final String DEFAULT_ADMIN_EMAIL = "admin@cntxt.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "Admin@12345";
    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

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

            ensureDefaultAdminAccount();
        } catch (Exception ex) {
            // Keep startup resilient for first-run ordering; JPA may create table afterward.
            log.warn("Database bootstrap warning: {}", ex.getMessage());
        }
    }

    private void ensureDefaultAdminAccount() {
        try {
            Integer exists = jdbcTemplate.queryForObject(
                    "SELECT 1 FROM developer_accounts WHERE email = ?",
                    Integer.class,
                    DEFAULT_ADMIN_EMAIL
            );
            if (exists != null) {
                return;
            }
        } catch (EmptyResultDataAccessException ignored) {
            // continue with insert
        }

        Timestamp now = Timestamp.from(Instant.now());
        String accountId = "dev_admin_0001";
        String encodedPassword = passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD);

        jdbcTemplate.update(
                "INSERT INTO developer_accounts " +
                        "(id, full_name, email, password_hash, company, use_case, role, consumer_category, account_status, created_at, client_id, client_secret, api_key) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                accountId,
                "Portal Administrator",
                DEFAULT_ADMIN_EMAIL,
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
        log.info("Seeded default admin account: {} (password: {})", DEFAULT_ADMIN_EMAIL, DEFAULT_ADMIN_PASSWORD);
    }
}
