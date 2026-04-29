-- =============================================================================
-- Placement Predictor — MySQL schema (matches JPA entity Student)
-- Run once as a MySQL user with CREATE privileges:
--   mysql -u root -p < mysql-placement-schema.sql
-- Or paste into MySQL Workbench / IntelliJ database console.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS placement_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE placement_db;

-- Drop if you need a clean reinstall (comment out if you have data to keep)
-- DROP TABLE IF EXISTS students;

CREATE TABLE IF NOT EXISTS students (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    cgpa                 DECIMAL(4, 2)   NOT NULL,
    internships          INT             NOT NULL,
    projects             INT             NOT NULL,
    branch               VARCHAR(10)     NOT NULL,
    has_backlogs         BOOLEAN         NOT NULL,
    coding_test_score    INT             NULL,
    english_test_score   INT             NULL,
    probability          DECIMAL(5, 2)   NOT NULL,
    verdict              VARCHAR(20)     NOT NULL,
    ip_address           VARCHAR(45)     NULL,
    created_at           TIMESTAMP(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT chk_cgpa_range CHECK (cgpa >= 0 AND cgpa <= 10),
    CONSTRAINT chk_internships CHECK (internships >= 0 AND internships <= 10),
    CONSTRAINT chk_projects CHECK (projects >= 0 AND projects <= 20),
    CONSTRAINT chk_coding CHECK (coding_test_score IS NULL OR (coding_test_score >= 0 AND coding_test_score <= 10)),
    CONSTRAINT chk_english CHECK (english_test_score IS NULL OR (english_test_score >= 0 AND english_test_score <= 5)),
    CONSTRAINT chk_probability CHECK (probability >= 0 AND probability <= 100),
    CONSTRAINT chk_branch CHECK (branch IN ('cse', 'ece', 'mech', 'civil', 'other')),
    CONSTRAINT chk_verdict CHECK (verdict IN ('LIKELY', 'MODERATE', 'LOW CHANCE'))
);

CREATE INDEX idx_branch       ON students (branch);
CREATE INDEX idx_probability  ON students (probability);
CREATE INDEX idx_created_at    ON students (created_at);
