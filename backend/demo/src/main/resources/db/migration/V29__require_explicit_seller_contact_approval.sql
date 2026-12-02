UPDATE chat_conversations
SET seller_contact_approved = FALSE
WHERE seller_contact_approved = TRUE;
