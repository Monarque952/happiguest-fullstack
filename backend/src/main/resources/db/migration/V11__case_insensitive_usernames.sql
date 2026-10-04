CREATE UNIQUE INDEX users_username_normalized_unique
    ON users (lower(btrim(username)));
