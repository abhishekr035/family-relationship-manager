
CREATE TABLE marriages (
    id UUID PRIMARY KEY,

    owner_user_id UUID NOT NULL,

    partner_one_id UUID NOT NULL,
    partner_two_id UUID NOT NULL,

    marriage_date DATE,
    end_date DATE,

    marriage_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    notes TEXT,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_marriages_owner
        FOREIGN KEY (owner_user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_marriages_partner_one
        FOREIGN KEY (partner_one_id, owner_user_id)
        REFERENCES family_members(id, owner_user_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_marriages_partner_two
        FOREIGN KEY (partner_two_id, owner_user_id)
        REFERENCES family_members(id, owner_user_id)
        ON DELETE CASCADE,

    CONSTRAINT chk_marriages_different_partners
        CHECK (partner_one_id <> partner_two_id),

        CONSTRAINT chk_marriages_partner_order
            CHECK (partner_one_id < partner_two_id),

    CONSTRAINT chk_marriages_status
        CHECK (
            marriage_status IN (
                'ACTIVE',
                'DIVORCED',
                'WIDOWED',
                'ANNULLED'
            )
        ),

    CONSTRAINT chk_marriages_dates
        CHECK (
            end_date IS NULL
            OR marriage_date IS NULL
            OR end_date >= marriage_date
        ),

    CONSTRAINT chk_marriages_active_end_date
        CHECK (
            marriage_status <> 'ACTIVE'
            OR end_date IS NULL
        )
);
