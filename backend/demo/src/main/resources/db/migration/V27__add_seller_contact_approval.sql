ALTER TABLE chat_conversations
    ADD COLUMN seller_contact_approved BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE chat_conversations conversation
SET seller_contact_approved = TRUE
WHERE EXISTS (
    SELECT 1
    FROM chat_messages message
    WHERE message.conversation_id = conversation.id
);
