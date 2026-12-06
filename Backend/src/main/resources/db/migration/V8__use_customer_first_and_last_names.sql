ALTER TABLE users
    ADD COLUMN first_name VARCHAR(80) NULL AFTER id,
    ADD COLUMN last_name VARCHAR(80) NULL AFTER first_name;

UPDATE users
SET first_name = SUBSTRING_INDEX(TRIM(username), ' ', 1),
    last_name = CASE
        WHEN LOCATE(' ', TRIM(username)) > 0
            THEN TRIM(SUBSTRING(TRIM(username), LOCATE(' ', TRIM(username)) + 1))
        ELSE ''
    END;

ALTER TABLE users
    MODIFY COLUMN first_name VARCHAR(80) NOT NULL,
    MODIFY COLUMN last_name VARCHAR(80) NOT NULL,
    DROP INDEX uk_users_username,
    DROP COLUMN username;
