ALTER TABLE platform_connections ADD COLUMN authorized_user_id BIGINT NULL;

CREATE TABLE IF NOT EXISTS threads_oauth_flows (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    state_hash VARCHAR(64) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    claimed BIT(1) NOT NULL,
    UNIQUE KEY uq_threads_oauth_workspace (workspace_id),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
