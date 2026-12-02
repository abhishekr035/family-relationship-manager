
ALTER TABLE media_files
    ADD COLUMN is_current BOOLEAN NOT NULL DEFAULT FALSE;

WITH ranked_profile_photos AS (
    SELECT
        id,
        ROW_NUMBER() OVER (
            PARTITION BY owner_user_id, family_member_id
            ORDER BY created_at DESC, id DESC
        ) AS photo_rank
    FROM media_files
    WHERE media_category = 'PROFILE_PHOTO'
)
UPDATE media_files
SET is_current = TRUE
WHERE id IN (
    SELECT id
    FROM ranked_profile_photos
    WHERE photo_rank = 1
);

CREATE UNIQUE INDEX uk_media_one_current_profile_photo
    ON media_files (owner_user_id, family_member_id)
    WHERE media_category = 'PROFILE_PHOTO'
      AND is_current = TRUE;

CREATE INDEX idx_media_member_category_current
    ON media_files (
        owner_user_id,
        family_member_id,
        media_category,
        is_current
    );
