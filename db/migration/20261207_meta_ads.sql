-- 20261207_workspace_features.sql 적용 후 실행합니다.
ALTER TABLE platform_connections
    MODIFY COLUMN account VARCHAR(200) NOT NULL,
    ADD COLUMN external_account_id VARCHAR(40) NULL,
    ADD COLUMN currency VARCHAR(3) NULL,
    ADD COLUMN access_token VARCHAR(8192) NULL,
    ADD COLUMN token_expires_at DATETIME(6) NULL;

CREATE TABLE meta_oauth_flows (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    state_hash VARCHAR(64) NOT NULL,
    claimed BIT(1) NOT NULL DEFAULT 0,
    access_token VARCHAR(8192) NULL,
    token_expires_at DATETIME(6) NULL,
    expires_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_meta_oauth_state (state_hash),
    INDEX ix_meta_oauth_expiry (expires_at),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id),
    FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
