
CREATE TABLE media_files (
    id UUID PRIMARY KEY,

    owner_user_id UUID NOT NULL,
    family_member_id UUID NOT NULL,

    original_filename VARCHAR(255) NOT NULL,
    storage_key VARCHAR(500) NOT NULL UNIQUE,

    content_type VARCHAR(150) NOT NULL,
    file_size_bytes BIGINT NOT NULL,

    media_category VARCHAR(30) NOT NULL,

    alt_text VARCHAR(255),

    created_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_media_files_owner
        FOREIGN KEY (owner_user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_media_files_family_member
        FOREIGN KEY (family_member_id, owner_user_id)
        REFERENCES family_members(id, owner_user_id)
        ON DELETE CASCADE,

    CONSTRAINT chk_media_files_size
        CHECK (file_size_bytes > 0),

    CONSTRAINT chk_media_files_category
        CHECK (
            media_category IN (
                'PROFILE_PHOTO',
                'GALLERY_IMAGE',
                'DOCUMENT'
            )
        )
);
