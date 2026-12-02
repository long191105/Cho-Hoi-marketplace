package com.example.demo.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.ChatMessage;
import com.example.demo.model.ChatMessageType;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByConversationIdOrderBySentAtAsc(Long conversationId);

    Optional<ChatMessage> findFirstByConversationIdOrderBySentAtDesc(Long conversationId);

    long countByConversationId(Long conversationId);

    @Query("""
            select count(message)
            from ChatMessage message
            where message.conversation.id = :conversationId
              and message.listing.id = :listingId
              and message.sender.id = :senderId
              and message.messageType in :messageTypes
              and message.content not like 'Người nhận đang bận. Đã nhỡ cuộc gọi %'
              and message.content not like 'Người nhận đã từ chối cuộc gọi %'
              and message.content not like 'Người nhận hiện không trực tuyến để nhận cuộc gọi %'
              and message.content not like 'Cuộc gọi thoại đã bị hủy%'
              and message.content not like 'Cuộc gọi video đã bị hủy%'
              and message.content not like 'Không có phản hồi cho cuộc gọi %'
              and message.content not like 'Cuộc gọi thoại đã kết thúc%'
              and message.content not like 'Cuộc gọi video đã kết thúc%'
            """)
    long countByConversationIdAndListingIdAndSenderIdAndMessageTypeIn(
            @Param("conversationId") Long conversationId,
            @Param("listingId") Long listingId,
            @Param("senderId") Long senderId,
            @Param("messageTypes") Set<ChatMessageType> messageTypes);

    @Query("""
            select count(message) > 0
            from ChatMessage message
            where (message.conversation.buyer.id = :firstUserId
                    and message.conversation.seller.id = :secondUserId)
               or (message.conversation.buyer.id = :secondUserId
                    and message.conversation.seller.id = :firstUserId)
            """)
    boolean existsMessageBetweenUsers(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId);

    @Query("""
            select count(message)
            from ChatMessage message
            where message.conversation.id = :conversationId
              and message.sender.id <> :userId
              and message.readAt is null
            """)
    long countUnreadByConversationAndUser(
            @Param("conversationId") Long conversationId,
            @Param("userId") Long userId);

    @Modifying
    @Query("""
            update ChatMessage message
            set message.readAt = :readAt
            where message.conversation.id = :conversationId
              and message.sender.id <> :userId
              and message.readAt is null
            """)
    int markUnreadAsRead(
            @Param("conversationId") Long conversationId,
            @Param("userId") Long userId,
            @Param("readAt") Instant readAt);
}
