package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.demo.model.ChatMessage;

public record ChatMessageResponse(
        String id,
        String conversationId,
        String senderId,
        String senderName,
        String content,
        String messageType,
        Double latitude,
        Double longitude,
        String mapUrl,
        String productId,
        String productTitle,
        String productImage,
        BigDecimal productPrice,
        boolean productGiveaway,
        Instant sentAt) {

    public static ChatMessageResponse from(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId().toString(),
                message.getConversation().getId().toString(),
                message.getSender().getId().toString(),
                message.getSender().getFullName(),
                message.getContent(),
                message.getMessageType().name(),
                message.getLatitude(),
                message.getLongitude(),
                message.getMapUrl(),
                message.getListing() == null ? null : message.getListing().getId().toString(),
                message.getListing() == null ? null : message.getListing().getTitle(),
                message.getListing() == null ? null : message.getListing().getImageUrl(),
                message.getListing() == null ? null : message.getListing().getPrice(),
                message.getListing() != null && message.getListing().isGiveaway(),
                message.getSentAt());
    }
}
