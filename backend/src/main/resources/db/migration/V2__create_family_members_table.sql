
CREATE TABLE family_members (
    id UUID PRIMARY KEY,

    owner_user_id UUID NOT NULL,
    is_self BOOLEAN NOT NULL DEFAULT FALSE,

    full_name VARCHAR(200) NOT NULL,

    date_of_birth DATE,

    gender VARCHAR(30) NOT NULL,

    address TEXT,
    phone_number VARCHAR(30),
    email VARCHAR(255),

    place_of_birth VARCHAR(200),
    native_place VARCHAR(200),

    occupation VARCHAR(150),
    education VARCHAR(150),

    blood_group VARCHAR(10),

    living_status VARCHAR(20) NOT NULL DEFAULT 'ALIVE',
    date_of_death DATE,

    notes TEXT,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_family_members_owner
        FOREIGN KEY (owner_user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_family_members_living_status
        CHECK (living_status IN ('ALIVE', 'DECEASED')),

    CONSTRAINT chk_family_members_death_date
        CHECK (
            (living_status = 'ALIVE' AND date_of_death IS NULL)
            OR
            (living_status = 'DECEASED')
        ),

    CONSTRAINT chk_family_members_birth_death_dates
        CHECK (
            date_of_death IS NULL
            OR date_of_birth IS NULL
            OR date_of_death >= date_of_birth
        ),

         CONSTRAINT uk_family_members_id_owner
                UNIQUE (id, owner_user_id)
);
