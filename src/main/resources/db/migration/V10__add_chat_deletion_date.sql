ALTER TABLE chats ADD COLUMN deletion_date TIMESTAMP;

UPDATE chats SET deletion_date = created_at + INTERVAL '90 days' WHERE status = 'ARCHIVED';
