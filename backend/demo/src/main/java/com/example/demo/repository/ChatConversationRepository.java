package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.ChatConversation;

public interface ChatConversationRepository extends JpaRepository<ChatConversation, Long> {

    List<ChatConversation> findByBuyerIdOrSellerIdOrderByUpdatedAtDesc(Long buyerId, Long sellerId);

    List<ChatConversation> findAllByListingId(Long listingId);

    Optional<ChatConversation> findByUser1IdAndUser2Id(Long user1Id, Long user2Id);

    @Query("""
            select count(sale) > 0
            from ChatSale sale
            where ((sale.conversation.buyer.id = :firstUserId
                    and sale.conversation.seller.id = :secondUserId)
                or (sale.conversation.buyer.id = :secondUserId
                    and sale.conversation.seller.id = :firstUserId))
            """)
    boolean existsCompletedTransactionBetweenUsers(
            @Param("firstUserId") Long firstUserId,
            @Param("secondUserId") Long secondUserId);
}
