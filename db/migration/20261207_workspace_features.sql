-- 기존 users, workspaces, workspace_members, workspace_invitations 테이블에 한 번 적용합니다.
ALTER TABLE users
    ADD COLUMN email_updates BIT(1) NULL,
    ADD COLUMN weekly_digest BIT(1) NULL,
    ADD COLUMN show_recent_activity BIT(1) NULL,
    ADD COLUMN admin_page_size INT NULL;

ALTER TABLE workspaces
    ADD COLUMN pass_expires_at DATETIME(6) NULL,
    ADD INDEX ix_workspaces_status_pass (status, pass_expires_at);

ALTER TABLE workspace_members
    ADD INDEX ix_members_workspace_user_status (workspace_id, user_id, status),
    ADD INDEX ix_members_user_status (user_id, status);

ALTER TABLE workspace_invitations
    MODIFY COLUMN user_id BIGINT NULL,
    ADD COLUMN target_email VARCHAR(1536) NULL,
    ADD COLUMN target_email_hash VARCHAR(64) NULL,
    ADD INDEX ix_invitations_workspace_status_expiry (workspace_id, status, expires_at),
    ADD INDEX ix_invitations_token (uuid_hash);

CREATE TABLE activities (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NULL,
    kind ENUM('USER', 'WORKSPACE', 'CONNECTION', 'BILLING', 'SUPPORT', 'CONTENT') NOT NULL,
    title VARCHAR(120) NOT NULL,
    detail VARCHAR(300) NOT NULL,
    at DATETIME(6) NOT NULL,
    INDEX ix_activities_workspace_id (workspace_id, id),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE payments (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    amount INT NOT NULL,
    method ENUM('CARD', 'TRANSFER') NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    at DATETIME(6) NOT NULL,
    INDEX ix_payments_workspace_id (workspace_id, id),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE support_tickets (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    title VARCHAR(80) NOT NULL,
    category ENUM('PLATFORM', 'BILLING', 'WORKSPACE', 'OTHER') NOT NULL,
    message VARCHAR(2000) NOT NULL,
    status ENUM('RECEIVED', 'ANSWERED') NOT NULL,
    answer VARCHAR(2000) NULL,
    answered_at DATETIME(6) NULL,
    at DATETIME(6) NOT NULL,
    INDEX ix_tickets_workspace_id (workspace_id, id),
    INDEX ix_tickets_status (status),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE creative_drafts (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    title VARCHAR(50) NOT NULL,
    format ENUM('SQUARE', 'VERTICAL', 'HORIZONTAL') NOT NULL,
    copy VARCHAR(500) NOT NULL,
    at DATETIME(6) NOT NULL,
    INDEX ix_drafts_workspace_id (workspace_id, id),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE platform_connections (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    platform ENUM('META', 'THREADS', 'NAVER', 'IMWEB', 'COUPANG') NOT NULL,
    account VARCHAR(60) NOT NULL,
    linked_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_platform_connection (workspace_id, platform),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE platform_records (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    platform ENUM('META', 'THREADS', 'NAVER', 'IMWEB', 'COUPANG') NOT NULL,
    kind ENUM('CAMPAIGN', 'AD_SET', 'AD', 'ORDER', 'PRODUCT', 'POST') NOT NULL,
    name VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL,
    amount BIGINT NULL,
    body VARCHAR(500) NULL,
    parent_id BIGINT NULL,
    objective ENUM('AWARENESS', 'TRAFFIC', 'ENGAGEMENT', 'LEADS', 'APP_PROMOTION', 'SALES') NULL,
    daily_budget BIGINT NULL,
    region VARCHAR(80) NULL,
    placement ENUM('AUTOMATIC', 'FEED', 'STORIES', 'REELS') NULL,
    start_date DATE NULL,
    end_date DATE NULL,
    headline VARCHAR(100) NULL,
    destination_url VARCHAR(2048) NULL,
    at DATETIME(6) NOT NULL,
    INDEX ix_records_workspace_platform (workspace_id, platform, at, id),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id),
    FOREIGN KEY (parent_id) REFERENCES platform_records (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
