package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.ChatSale;

public interface ChatSaleRepository extends JpaRepository<ChatSale, Long> {

    boolean existsByConversationIdAndListingId(Long conversationId, Long listingId);

    Optional<ChatSale> findByConversationIdAndListingId(Long conversationId, Long listingId);
}
