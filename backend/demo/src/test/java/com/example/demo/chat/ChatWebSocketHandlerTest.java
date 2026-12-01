package com.example.demo.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.example.demo.security.JwtService;
import com.example.demo.service.ChatService;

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
}
