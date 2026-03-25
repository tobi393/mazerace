CREATE TABLE IF NOT EXISTS score (
    id        SERIAL PRIMARY KEY,
    game      VARCHAR(64) NOT NULL,
    player    VARCHAR(64) NOT NULL,
    score     INT         NOT NULL,
    played_on TIMESTAMP   NOT NULL
);

CREATE TABLE IF NOT EXISTS comment (
    id           SERIAL PRIMARY KEY,
    game         VARCHAR(64) NOT NULL,
    player       VARCHAR(64) NOT NULL,
    comment      TEXT        NOT NULL,
    commented_on TIMESTAMP   NOT NULL
);

CREATE TABLE IF NOT EXISTS rating (
    id       SERIAL PRIMARY KEY,
    game     VARCHAR(64) NOT NULL,
    player   VARCHAR(64) NOT NULL,
    rating   INT         NOT NULL,
    rated_on TIMESTAMP   NOT NULL,
    UNIQUE (game, player)
);