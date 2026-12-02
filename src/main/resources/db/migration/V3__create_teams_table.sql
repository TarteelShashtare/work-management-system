CREATE TABLE teams (
id BIGSERIAL PRIMARY KEY,
name VARCHAR(255) NOT NULL,
description TEXT,
organization_id BIGINT NOT NULL,
CONSTRAINT fk_teams_organization
FOREIGN KEY (organization_id)
REFERENCES organizations(id)
);