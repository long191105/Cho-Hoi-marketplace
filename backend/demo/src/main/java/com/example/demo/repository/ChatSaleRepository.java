package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.ChatSale;

public interface ChatSaleRepository extends JpaRepository<ChatSale, Long> {

    boolean existsByConversationIdAndListingId(Long conversationId, Long listingId);
}
