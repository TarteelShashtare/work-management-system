CREATE TABLE team_users (
team_id BIGINT NOT NULL,
user_id BIGINT NOT NULL,
PRIMARY KEY (team_id, user_id),
CONSTRAINT fk_team_users_team
    FOREIGN KEY (team_id)
        REFERENCES teams(id),
CONSTRAINT fk_team_users_user
FOREIGN KEY (user_id)
REFERENCES users(id)
);