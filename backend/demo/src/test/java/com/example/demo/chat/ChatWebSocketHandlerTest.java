package com.example.demo.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.example.demo.model.ChatMessageType;
import com.example.demo.model.UserAccount;
import com.example.demo.security.JwtService;
import com.example.demo.service.ChatService;
import com.example.demo.support.TestDataFactory;

import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class ChatWebSocketHandlerTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private ChatService chatService;

    @Mock
    private WebSocketSession buyerSession;

    @Mock
    private WebSocketSession sellerSession;

    @Test
    @SuppressWarnings("unchecked")
    void shouldBroadcastSaleConfirmationToBothParticipants() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        ChatWebSocketHandler handler = new ChatWebSocketHandler(
                jwtService, userDetailsService, chatService, objectMapper);
        Map<Long, Set<WebSocketSession>> sessions =
                (Map<Long, Set<WebSocketSession>>) ReflectionTestUtils.getField(handler, "sessionsByUser");
        sessions.put(11L, Set.of(buyerSession));
        sessions.put(12L, Set.of(sellerSession));
        when(chatService.getParticipantIds(31L)).thenReturn(Set.of(11L, 12L));
        when(buyerSession.isOpen()).thenReturn(true);
        when(sellerSession.isOpen()).thenReturn(true);

        handler.broadcastSaleConfirmed(31L);

        ArgumentCaptor<TextMessage> eventCaptor = ArgumentCaptor.forClass(TextMessage.class);
        verify(buyerSession).sendMessage(eventCaptor.capture());
        verify(sellerSession).sendMessage(any(TextMessage.class));
        var event = objectMapper.readTree(eventCaptor.getValue().getPayload());
        assertEquals("sale-confirmed", event.path("type").asString());
        assertEquals("31", event.path("conversationId").asString());
    }

    @Test
    void shouldRejectCallSignalsUntilSellerApprovesContact() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        ChatWebSocketHandler handler = new ChatWebSocketHandler(
                jwtService, userDetailsService, chatService, objectMapper);
        authenticate(buyerSession);
        when(buyerSession.isOpen()).thenReturn(true);
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Người bán chưa xác nhận yêu cầu liên hệ."))
                .when(chatService).requireSellerContactApproval(31L);

        handler.handleTextMessage(buyerSession, new TextMessage(
                "{\"type\":\"call-invite\",\"conversationId\":\"31\",\"callType\":\"audio\"}"));

        ArgumentCaptor<TextMessage> eventCaptor = ArgumentCaptor.forClass(TextMessage.class);
        verify(buyerSession).sendMessage(eventCaptor.capture());
        var event = objectMapper.readTree(eventCaptor.getValue().getPayload());
        assertEquals("call-error", event.path("type").asString());
        assertTrue(event.path("message").asString().contains("chưa xác nhận"));
        verifyNoInteractions(sellerSession);
    }

    @Test
    void shouldTellSenderWhenChatMediaCannotBeSavedBecauseSchemaIsOutOfDate() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        ChatWebSocketHandler handler = new ChatWebSocketHandler(
                jwtService, userDetailsService, chatService, objectMapper);
        authenticate(buyerSession);
        when(buyerSession.isOpen()).thenReturn(true);
        doThrow(new DataIntegrityViolationException("check constraint"))
                .when(chatService).sendMediaMessage(
                        31L,
                        "Đã gửi ảnh",
                        "https://res.cloudinary.com/demo/image/upload/photo.jpg",
                        ChatMessageType.IMAGE);

        handler.handleTextMessage(buyerSession, new TextMessage(
                "{\"type\":\"message\",\"conversationId\":\"31\",\"content\":\"Đã gửi ảnh\","
                        + "\"messageType\":\"IMAGE\",\"mediaUrl\":\"https://res.cloudinary.com/demo/image/upload/photo.jpg\"}"));

        ArgumentCaptor<TextMessage> eventCaptor = ArgumentCaptor.forClass(TextMessage.class);
        verify(buyerSession).sendMessage(eventCaptor.capture());
        var event = objectMapper.readTree(eventCaptor.getValue().getPayload());
        assertEquals("error", event.path("type").asString());
        assertTrue(event.path("message").asString().contains("migration V21"));
        verifyNoInteractions(sellerSession);
    }

    private void authenticate(WebSocketSession session) {
        UserAccount buyer = TestDataFactory.member();
        ReflectionTestUtils.setField(buyer, "id", 11L);
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("chatUser", buyer);
        attributes.put("chatUserId", 11L);
        when(session.getAttributes()).thenReturn(attributes);
        when(userDetailsService.loadUserByUsername(buyer.getEmail())).thenReturn(buyer);
    }
}
