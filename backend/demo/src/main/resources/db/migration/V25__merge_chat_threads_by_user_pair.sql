ALTER TABLE chat_conversations
    ADD COLUMN user_1_id BIGINT,
    ADD COLUMN user_2_id BIGINT;

UPDATE chat_conversations
SET user_1_id = LEAST(buyer_id, seller_id),
    user_2_id = GREATEST(buyer_id, seller_id);

ALTER TABLE chat_conversations
    ALTER COLUMN user_1_id SET NOT NULL,
    ALTER COLUMN user_2_id SET NOT NULL;

ALTER TABLE chat_messages
    ADD COLUMN listing_id BIGINT REFERENCES listings (id) ON DELETE SET NULL;

UPDATE chat_messages message
SET listing_id = conversation.listing_id
FROM chat_conversations conversation
WHERE message.conversation_id = conversation.id;

ALTER TABLE chat_reviews
    ADD COLUMN listing_id BIGINT REFERENCES listings (id) ON DELETE CASCADE;

UPDATE chat_reviews review
SET listing_id = conversation.listing_id
FROM chat_conversations conversation
WHERE review.conversation_id = conversation.id;

ALTER TABLE chat_reviews
    DROP CONSTRAINT uk_chat_reviews_conversation_reviewer;

CREATE TABLE chat_sales (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL REFERENCES chat_conversations (id) ON DELETE CASCADE,
    listing_id BIGINT NOT NULL REFERENCES listings (id) ON DELETE CASCADE,
    confirmed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_chat_sales_conversation_listing UNIQUE (conversation_id, listing_id)
);

INSERT INTO chat_sales (conversation_id, listing_id, confirmed_at)
SELECT id, listing_id, sale_confirmed_at
FROM chat_conversations
WHERE sale_confirmed_at IS NOT NULL;

WITH canonical_conversations AS (
    SELECT id, MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
DELETE FROM reports report
USING (
    SELECT report_id
    FROM (
        SELECT report.id AS report_id,
               ROW_NUMBER() OVER (
                   PARTITION BY report.reporter_id,
                       report.reported_user_id,
                       COALESCE(canonical.canonical_id, report.chat_room_id)
                   ORDER BY report.created_at, report.id
               ) AS duplicate_number
        FROM reports report
        JOIN canonical_conversations canonical ON canonical.id = report.chat_room_id
        WHERE report.source_type = 'CHAT' AND report.status = 'PENDING'
    ) pending_reports
    WHERE duplicate_number > 1
) duplicates
WHERE report.id = duplicates.report_id;

WITH canonical_conversations AS (
    SELECT id, MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
UPDATE chat_messages message
SET conversation_id = canonical.canonical_id
FROM canonical_conversations canonical
WHERE message.conversation_id = canonical.id
  AND canonical.id <> canonical.canonical_id;

WITH canonical_conversations AS (
    SELECT id, MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
UPDATE chat_reviews review
SET conversation_id = canonical.canonical_id
FROM canonical_conversations canonical
WHERE review.conversation_id = canonical.id
  AND canonical.id <> canonical.canonical_id;

WITH canonical_conversations AS (
    SELECT id, MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
UPDATE chat_sales sale
SET conversation_id = canonical.canonical_id
FROM canonical_conversations canonical
WHERE sale.conversation_id = canonical.id
  AND canonical.id <> canonical.canonical_id;

WITH canonical_conversations AS (
    SELECT id, MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
UPDATE reports report
SET chat_room_id = canonical.canonical_id
FROM canonical_conversations canonical
WHERE report.chat_room_id = canonical.id
  AND canonical.id <> canonical.canonical_id;

ALTER TABLE chat_conversations
    DROP CONSTRAINT uk_chat_conversation_listing_buyer;

WITH ranked_conversations AS (
    SELECT id,
           MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id,
           ROW_NUMBER() OVER (PARTITION BY user_1_id, user_2_id ORDER BY updated_at DESC, id DESC) AS active_rank,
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
    SELECT id, MIN(id) OVER (PARTITION BY user_1_id, user_2_id) AS canonical_id
    FROM chat_conversations
)
DELETE FROM chat_conversations conversation
USING canonical_conversations canonical
WHERE conversation.id = canonical.id
  AND canonical.id <> canonical.canonical_id;

ALTER TABLE chat_conversations
    DROP COLUMN sale_confirmed_at,
    ADD CONSTRAINT uk_chat_conversation_user_pair UNIQUE (user_1_id, user_2_id),
    ADD CONSTRAINT fk_chat_conversations_user_1
        FOREIGN KEY (user_1_id) REFERENCES user_accounts (id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_chat_conversations_user_2
        FOREIGN KEY (user_2_id) REFERENCES user_accounts (id) ON DELETE CASCADE,
    ADD CONSTRAINT ck_chat_conversations_ordered_users CHECK (user_1_id < user_2_id);

ALTER TABLE chat_reviews
    ALTER COLUMN listing_id SET NOT NULL,
    ADD CONSTRAINT uk_chat_reviews_conversation_listing_reviewer
        UNIQUE (conversation_id, listing_id, reviewer_id);

CREATE INDEX idx_chat_messages_conversation_listing_sent
    ON chat_messages (conversation_id, listing_id, sent_at);
