
-- Exactly one Self profile per account
CREATE UNIQUE INDEX uk_family_members_one_self_per_user
    ON family_members(owner_user_id)
    WHERE is_self = TRUE;

-- Family member lookups
CREATE INDEX idx_family_members_owner
    ON family_members(owner_user_id);

CREATE INDEX idx_family_members_owner_name
    ON family_members(owner_user_id, full_name);

-- Relationship lookups
CREATE INDEX idx_relationships_source
    ON relationships(owner_user_id, source_member_id);

CREATE INDEX idx_relationships_target
    ON relationships(owner_user_id, target_member_id);

-- Marriage lookups
CREATE INDEX idx_marriages_partner_one
    ON marriages(owner_user_id, partner_one_id);

CREATE INDEX idx_marriages_partner_two
    ON marriages(owner_user_id, partner_two_id);

-- Media lookups
CREATE INDEX idx_media_files_family_member
    ON media_files(owner_user_id, family_member_id);
