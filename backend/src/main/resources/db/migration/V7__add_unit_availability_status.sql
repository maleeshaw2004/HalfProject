ALTER TABLE units
ADD COLUMN availability_status VARCHAR(20)
NOT NULL DEFAULT 'AVAILABLE';

ALTER TABLE units
ADD CONSTRAINT chk_unit_availability_status
CHECK (
    availability_status IN ('AVAILABLE', 'ON_HOLD')
);