CREATE UNIQUE INDEX IF NOT EXISTS uk_resident_active_unit
ON resident_property (unit_id)
WHERE application_status IN ('PENDING', 'APPROVED');