-- 20261207_studio_images.sql 적용 후 실행합니다.
CREATE TABLE IF NOT EXISTS studio_product_images (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    created_by BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    content_type VARCHAR(20) NOT NULL,
    image_data MEDIUMBLOB NOT NULL,
    created_at DATETIME(6) NOT NULL,
    INDEX ix_studio_product_images_workspace (workspace_id, id),
    FOREIGN KEY (workspace_id) REFERENCES workspaces (id),
    FOREIGN KEY (created_by) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE creative_draft_images ADD COLUMN product_image_id BIGINT NULL,
    ADD CONSTRAINT fk_creative_draft_product_image FOREIGN KEY (product_image_id) REFERENCES studio_product_images (id);
