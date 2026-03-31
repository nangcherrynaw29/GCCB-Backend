ALTER TABLE activities
    DROP CONSTRAINT activities_status_check;

ALTER TABLE activities
    ADD CONSTRAINT activities_status_check
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'COMPLETED'));
