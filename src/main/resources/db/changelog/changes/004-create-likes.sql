--liquibase formatted sql

--changeset mykhailo:004-likes
CREATE TABLE likes (
                       user_id    BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                       post_id    BIGINT      NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                       PRIMARY KEY (user_id, post_id)
);
CREATE INDEX idx_likes_post ON likes (post_id);