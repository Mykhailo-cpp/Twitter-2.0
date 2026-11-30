--liquibase formatted sql

--changeset mykhailo:003-follows
CREATE TABLE follows (
                         follower_id BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                         followee_id BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                         created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
                         PRIMARY KEY (follower_id, followee_id),
                         CHECK (follower_id <> followee_id)
);
CREATE INDEX idx_follows_followee ON follows (followee_id);