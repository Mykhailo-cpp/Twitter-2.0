--liquibase formatted sql

--changeset mykhailo:001-users
CREATE TABLE users (
                       id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       username      VARCHAR(30)  NOT NULL UNIQUE,
                       email         VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(100) NOT NULL,
                       display_name  VARCHAR(50)  NOT NULL,
                       bio           VARCHAR(160),
                       created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);