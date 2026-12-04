ALTER TABLE chat_conversations
    ADD COLUMN IF NOT EXISTS user_1_id BIGINT,
    ADD COLUMN IF NOT EXISTS user_2_id BIGINT;

UPDATE chat_conversations
SET user_1_id = LEAST(buyer_id, seller_id),
    user_2_id = GREATEST(buyer_id, seller_id)
WHERE user_1_id IS NULL
   OR user_2_id IS NULL
   OR user_1_id <> LEAST(buyer_id, seller_id)
   OR user_2_id <> GREATEST(buyer_id, seller_id);

ALTER TABLE chat_conversations
    ALTER COLUMN user_1_id SET NOT NULL,
    ALTER COLUMN user_2_id SET NOT NULL;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_chat_conversation_listing_buyer'
          AND conrelid = 'chat_conversations'::regclass
    ) THEN
        ALTER TABLE chat_conversations
            DROP CONSTRAINT uk_chat_conversation_listing_buyer;
    END IF;
END $$;

DROP INDEX IF EXISTS uk_chat_conversation_listing_buyer;

ALTER TABLE chat_messages
    ADD COLUMN IF NOT EXISTS listing_id BIGINT REFERENCES listings (id) ON DELETE SET NULL;

UPDATE chat_messages message
SET listing_id = conversation.listing_id
FROM chat_conversations conversation
WHERE message.conversation_id = conversation.id
  AND message.listing_id IS NULL;

ALTER TABLE chat_reviews
    ADD COLUMN IF NOT EXISTS listing_id BIGINT REFERENCES listings (id) ON DELETE CASCADE;

UPDATE chat_reviews review
SET listing_id = conversation.listing_id
FROM chat_conversations conversation
WHERE review.conversation_id = conversation.id
  AND review.listing_id IS NULL;

ALTER TABLE chat_reviews
    ALTER COLUMN listing_id SET NOT NULL;

CREATE TABLE IF NOT EXISTS chat_sales (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL REFERENCES chat_conversations (id) ON DELETE CASCADE,
    listing_id BIGINT NOT NULL REFERENCES listings (id) ON DELETE CASCADE,
    confirmed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_chat_sales_conversation_listing UNIQUE (conversation_id, listing_id)
);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'uk_chat_reviews_conversation_reviewer'
          AND conrelid = 'chat_reviews'::regclass
    ) THEN
        ALTER TABLE chat_reviews
            DROP CONSTRAINT uk_chat_reviews_conversation_reviewer;
    END IF;

    IF EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'uk_chat_reviews_conversation_listing_reviewer'
          AND conrelid = 'chat_reviews'::regclass
    ) THEN
        ALTER TABLE chat_reviews
            DROP CONSTRAINT uk_chat_reviews_conversation_listing_reviewer;
    END IF;

    IF EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'uk_chat_sales_conversation_listing'
          AND conrelid = 'chat_sales'::regclass
    ) THEN
        ALTER TABLE chat_sales
            DROP CONSTRAINT uk_chat_sales_conversation_listing;
    END IF;
END $$;

DROP INDEX IF EXISTS uk_reports_pending_duplicate;

WITH canonical_conversations AS (
    SELECT id,
           MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
UPDATE chat_messages message
SET conversation_id = canonical.canonical_id
FROM canonical_conversations canonical
WHERE message.conversation_id = canonical.id
  AND canonical.id <> canonical.canonical_id;

WITH canonical_conversations AS (
    SELECT id,
           MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
UPDATE chat_reviews review
SET conversation_id = canonical.canonical_id
FROM canonical_conversations canonical
WHERE review.conversation_id = canonical.id
  AND canonical.id <> canonical.canonical_id;

DELETE FROM chat_reviews review
USING chat_reviews duplicate
WHERE duplicate.id < review.id
  AND duplicate.conversation_id = review.conversation_id
  AND duplicate.listing_id = review.listing_id
  AND duplicate.reviewer_id = review.reviewer_id;

WITH canonical_conversations AS (
    SELECT id,
           MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
UPDATE reports report
SET chat_room_id = canonical.canonical_id
FROM canonical_conversations canonical
WHERE report.chat_room_id = canonical.id
  AND canonical.id <> canonical.canonical_id;

WITH canonical_conversations AS (
    SELECT id,
           MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
UPDATE chat_sales sale
SET conversation_id = canonical.canonical_id
FROM canonical_conversations canonical
WHERE sale.conversation_id = canonical.id
  AND canonical.id <> canonical.canonical_id;

DELETE FROM chat_sales sale
USING chat_sales duplicate
WHERE duplicate.id < sale.id
  AND duplicate.conversation_id = sale.conversation_id
  AND duplicate.listing_id = sale.listing_id;

WITH ranked_conversations AS (
    SELECT id,
           MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id,
           ROW_NUMBER() OVER (
               PARTITION BY user_1_id, user_2_id
               ORDER BY updated_at DESC, id DESC
           ) AS active_rank,
           MAX(updated_at) OVER (PARTITION BY user_1_id, user_2_id) AS latest_updated_at,
           MIN(created_at) OVER (PARTITION BY user_1_id, user_2_id) AS earliest_created_at
    FROM chat_conversations
)
UPDATE chat_conversations conversation
SET listing_id = latest.listing_id,
    updated_at = ranked.latest_updated_at,
    created_at = ranked.earliest_created_at
FROM ranked_conversations ranked
JOIN chat_conversations latest ON latest.id = ranked.id
WHERE conversation.id = ranked.canonical_id
  AND ranked.active_rank = 1;

WITH canonical_conversations AS (
    SELECT id,
           MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
DELETE FROM chat_conversations conversation
USING canonical_conversations canonical
WHERE conversation.id = canonical.id
  AND canonical.id <> canonical.canonical_id;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_chat_conversation_listing_buyer'
          AND conrelid = 'chat_conversations'::regclass
    ) THEN
        ALTER TABLE chat_conversations
            DROP CONSTRAINT uk_chat_conversation_listing_buyer;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_chat_conversations_user_1'
          AND conrelid = 'chat_conversations'::regclass
    ) THEN
        ALTER TABLE chat_conversations
            ADD CONSTRAINT fk_chat_conversations_user_1
            FOREIGN KEY (user_1_id) REFERENCES user_accounts (id) ON DELETE CASCADE;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_chat_conversations_user_2'
          AND conrelid = 'chat_conversations'::regclass
    ) THEN
        ALTER TABLE chat_conversations
            ADD CONSTRAINT fk_chat_conversations_user_2
            FOREIGN KEY (user_2_id) REFERENCES user_accounts (id) ON DELETE CASCADE;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'ck_chat_conversations_ordered_users'
          AND conrelid = 'chat_conversations'::regclass
    ) THEN
        ALTER TABLE chat_conversations
            ADD CONSTRAINT ck_chat_conversations_ordered_users
            CHECK (user_1_id < user_2_id);
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_chat_conversation_user_pair'
          AND conrelid = 'chat_conversations'::regclass
    ) THEN
        ALTER TABLE chat_conversations
            ADD CONSTRAINT uk_chat_conversation_user_pair
            UNIQUE (user_1_id, user_2_id);
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_chat_reviews_conversation_listing_reviewer'
          AND conrelid = 'chat_reviews'::regclass
    ) THEN
        ALTER TABLE chat_reviews
            ADD CONSTRAINT uk_chat_reviews_conversation_listing_reviewer
            UNIQUE (conversation_id, listing_id, reviewer_id);
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_chat_sales_conversation_listing'
          AND conrelid = 'chat_sales'::regclass
    ) THEN
        ALTER TABLE chat_sales
            ADD CONSTRAINT uk_chat_sales_conversation_listing
            UNIQUE (conversation_id, listing_id);
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS uk_reports_pending_duplicate
    ON reports (
        reporter_id,
        reported_user_id,
        source_type,
        (COALESCE(post_id, 0)),
        (COALESCE(chat_room_id, 0))
    )
    WHERE status = 'PENDING';
