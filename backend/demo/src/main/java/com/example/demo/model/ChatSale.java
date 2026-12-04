package com.example.demo.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "chat_sales",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_chat_sales_conversation_listing",
                columnNames = {"conversation_id", "listing_id"}))
public class ChatSale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private ChatConversation conversation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    @Column(name = "confirmed_at", nullable = false)
    private Instant confirmedAt = Instant.now();

    protected ChatSale() {
    }

    public ChatSale(ChatConversation conversation, Listing listing) {
        this.conversation = conversation;
        this.listing = listing;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }
}
