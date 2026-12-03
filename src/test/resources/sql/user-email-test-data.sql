DELETE FROM email_data WHERE 1 = 1;
DELETE FROM users WHERE 1 = 1;

INSERT INTO users (id, name, password)
VALUES (1, 'Ivan Ivanovich', '12345678');

INSERT INTO email_data (id, user_id, email)
VALUES (1, 1, 'test@example.com');

SELECT setval(pg_get_serial_sequence('users', 'id'), COALESCE((SELECT MAX(id) FROM users), 1));
SELECT setval(pg_get_serial_sequence('email_data', 'id'),COALESCE((SELECT MAX(id) FROM email_data), 1));
