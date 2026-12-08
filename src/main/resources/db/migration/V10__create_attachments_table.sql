
CREATE TABLE attachments (
id BIGSERIAL PRIMARY KEY,
file_name VARCHAR(255) NOT NULL,
stored_file_name VARCHAR(255) NOT NULL UNIQUE,
file_type VARCHAR(255),
file_path TEXT NOT NULL,
task_id BIGINT NOT NULL,
uploaded_by BIGINT NOT NULL,
created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

CONSTRAINT fk_attachments_task
 FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,

CONSTRAINT fk_attachments_user
FOREIGN KEY (uploaded_by) REFERENCES users(id)
);

CREATE INDEX idx_attachments_task_id
    ON attachments(task_id);
