ALTER TABLE chat_conversations
    DROP CONSTRAINT IF EXISTS uk_chat_conversation_user_pair;

DROP INDEX IF EXISTS uk_chat_conversation_user_pair;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_chat_conversation_listing_buyer'
          AND conrelid = 'chat_conversations'::regclass
    ) THEN
        DROP INDEX IF EXISTS uk_chat_conversation_listing_buyer;

        ALTER TABLE chat_conversations
            ADD CONSTRAINT uk_chat_conversation_listing_buyer
                UNIQUE (listing_id, buyer_id);
    END IF;
END $$;
