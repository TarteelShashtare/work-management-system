
CREATE TABLE projects (
id BIGSERIAL PRIMARY KEY,
name VARCHAR(255) NOT NULL,
description TEXT,
owner_id BIGINT NOT NULL,
organization_id BIGINT NOT NULL,
status VARCHAR(50) NOT NULL,
start_date DATE,
end_date DATE,
CONSTRAINT fk_projects_owner
FOREIGN KEY (owner_id)
REFERENCES users(id),
CONSTRAINT fk_projects_organization
FOREIGN KEY (organization_id)
REFERENCES organizations(id)
);
