CREATE TABLE activities (
id BIGSERIAL PRIMARY KEY,
task_id BIGINT NOT NULL,
project_id BIGINT NOT NULL,
performed_by BIGINT NOT NULL,
action VARCHAR(50) NOT NULL,
description TEXT NOT NULL,
old_value VARCHAR(255),
new_value VARCHAR(255),
created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

CONSTRAINT fk_activities_task
FOREIGN KEY (task_id) REFERENCES tasks(id),
CONSTRAINT fk_activities_project
 FOREIGN KEY (project_id) REFERENCES projects(id),

 CONSTRAINT fk_activities_user
FOREIGN KEY (performed_by) REFERENCES users(id)
);

CREATE INDEX idx_activities_task_created
    ON activities(task_id, created_at DESC);

CREATE INDEX idx_activities_project_created
    ON activities(project_id, created_at DESC);