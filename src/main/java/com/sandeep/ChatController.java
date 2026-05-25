package com.sandeep;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.List;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messaging;

    @Autowired
    private RoomService roomService;

    @MessageMapping("/room.join")
    public void join(ChatMessage message, SimpMessageHeaderAccessor header) {
        roomService.addUser(message.getRoomId(), header.getSessionId(), message.getSender());
        broadcastPresence(message.getRoomId());
    }

    @MessageMapping("/chat.send")
    public void send(ChatMessage message) {
        message.setType("CHAT");
        messaging.convertAndSend("/topic/room/" + message.getRoomId(), message);
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());
        String roomId = roomService.removeUser(sha.getSessionId());
        if (roomId != null) broadcastPresence(roomId);
    }

    private void broadcastPresence(String roomId) {
        List<String> users = roomService.getUsers(roomId);
        ChatMessage msg = new ChatMessage();
        msg.setType("PRESENCE");
        msg.setRoomId(roomId);
        msg.setUsers(users);
        messaging.convertAndSend("/topic/presence/" + roomId, msg);
    }
}
