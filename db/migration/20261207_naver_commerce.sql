CREATE TABLE IF NOT EXISTS naver_credentials (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    revision VARCHAR(36) NOT NULL,
    client_secret VARCHAR(512) NOT NULL,
    UNIQUE KEY uq_naver_credentials_workspace (workspace_id),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
