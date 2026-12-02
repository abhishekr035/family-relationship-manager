
CREATE TABLE relationships (
    id UUID PRIMARY KEY,

    owner_user_id UUID NOT NULL,

    source_member_id UUID NOT NULL,
    target_member_id UUID NOT NULL,

    relationship_type VARCHAR(30) NOT NULL,
    parentage_type VARCHAR(30),

    created_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_relationships_owner
        FOREIGN KEY (owner_user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_relationships_source_member
        FOREIGN KEY (source_member_id, owner_user_id)
        REFERENCES family_members(id, owner_user_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_relationships_target_member
        FOREIGN KEY (target_member_id, owner_user_id)
        REFERENCES family_members(id, owner_user_id)
        ON DELETE CASCADE,

    CONSTRAINT chk_relationships_type
        CHECK (
            relationship_type IN ('PARENT_OF', 'SIBLING_OF')
        ),

     CONSTRAINT chk_relationships_parentage_type
         CHECK (
             (
                 relationship_type = 'PARENT_OF'
                 AND parentage_type IS NOT NULL
                 AND parentage_type IN ('BIOLOGICAL', 'ADOPTIVE')
             )
             OR
             (
                 relationship_type = 'SIBLING_OF'
                 AND parentage_type IS NULL
             )
         ),

    CONSTRAINT chk_relationships_different_members
        CHECK (source_member_id <> target_member_id),

    CONSTRAINT chk_relationships_sibling_order
        CHECK (
            relationship_type <> 'SIBLING_OF'
            OR source_member_id < target_member_id
        ),

    CONSTRAINT uk_relationships_unique_edge
        UNIQUE (
            owner_user_id,
            relationship_type,
            source_member_id,
            target_member_id
        )
);
