--liquibase formatted sql

--changeset mykhailo:002-posts
CREATE TABLE posts (
                       id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       author_id  BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                       text       VARCHAR(280) NOT NULL,
                       parent_id  BIGINT       REFERENCES posts (id) ON DELETE CASCADE,
                       created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_posts_author_created ON posts (author_id, created_at DESC);