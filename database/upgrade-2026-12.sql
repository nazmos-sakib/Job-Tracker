BEGIN;
ALTER TABLE job_application
 ADD COLUMN IF NOT EXISTS contact_person varchar(200),
 ADD COLUMN IF NOT EXISTS job_id varchar(200),
 ADD COLUMN IF NOT EXISTS status_updated_on timestamp(6) with time zone;
-- Historical status changes were not tracked. Use the last update as the initial value.
UPDATE job_application SET status_updated_on = updated_at WHERE status_updated_on IS NULL;
ALTER TABLE job_application ALTER COLUMN status_updated_on SET NOT NULL;
COMMIT;
