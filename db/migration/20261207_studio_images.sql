-- 20261207_workspace_features.sql 적용 후 실행합니다.
CREATE TABLE creative_draft_images (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    created_by BIGINT NOT NULL,
    format ENUM('SQUARE', 'VERTICAL', 'HORIZONTAL') NOT NULL,
    image_data MEDIUMBLOB NOT NULL,
    expires_at DATETIME(6) NULL,
    INDEX ix_draft_images_expiry (expires_at),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id),
    FOREIGN KEY (created_by) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE creative_drafts
    ADD COLUMN image_id BIGINT NULL,
    ADD UNIQUE KEY uq_creative_drafts_image (image_id),
    ADD CONSTRAINT fk_creative_drafts_image FOREIGN KEY (image_id) REFERENCES creative_draft_images (id);
