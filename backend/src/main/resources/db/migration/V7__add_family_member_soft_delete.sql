
ALTER TABLE family_members
    ADD COLUMN deleted_at TIMESTAMP WITH TIME ZONE;

CREATE INDEX idx_family_members_owner_active
    ON family_members (owner_user_id, full_name)
    WHERE deleted_at IS NULL;
