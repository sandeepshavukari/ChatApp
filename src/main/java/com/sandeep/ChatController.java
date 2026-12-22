// package com.sandeep;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.event.EventListener;
// import org.springframework.messaging.handler.annotation.MessageMapping;
// import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
// import org.springframework.messaging.simp.SimpMessagingTemplate;
// import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
// import org.springframework.stereotype.Controller;
// import org.springframework.web.socket.messaging.SessionDisconnectEvent;

// import java.util.List;

// @Controller
// public class ChatController {

//     @Autowired
//     private SimpMessagingTemplate messaging;

//     @Autowired
//     private RoomService roomService;

//     @MessageMapping("/room.join")
//     public void join(ChatMessage message, SimpMessageHeaderAccessor header) {
//         roomService.addUser(message.getRoomId(), header.getSessionId(), message.getSender());
//         broadcastPresence(message.getRoomId());
//     }

//     @MessageMapping("/chat.send")
//     public void send(ChatMessage message) {
//         message.setType("CHAT");
//         messaging.convertAndSend("/topic/room/" + message.getRoomId(), message);
//     }

//     @EventListener
//     public void onDisconnect(SessionDisconnectEvent event) {
//         StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());
//         String roomId = roomService.removeUser(sha.getSessionId());
//         if (roomId != null) broadcastPresence(roomId);
//     }

//     private void broadcastPresence(String roomId) {
//         List<String> users = roomService.getUsers(roomId);
//         ChatMessage msg = new ChatMessage();
//         msg.setType("PRESENCE");
//         msg.setRoomId(roomId);
//         msg.setUsers(users);
//         messaging.convertAndSend("/topic/presence/" + roomId, msg);
//     }
// }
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
import java.util.Locale;
import java.util.UUID;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messaging;

    @Autowired
    private RoomService roomService;

    @MessageMapping("/room.join")
    public void join(ChatMessage message, SimpMessageHeaderAccessor header) {
        if (message.getRoomId() == null || message.getSender() == null) return;
        String rid = message.getRoomId().toUpperCase(Locale.ROOT);
        roomService.addUser(rid, header.getSessionId(), message.getSender());

        ChatMessage joinMsg = new ChatMessage();
        joinMsg.setType("JOIN");
        joinMsg.setRoomId(rid);
        joinMsg.setSender(message.getSender());
        joinMsg.setContent(message.getSender() + " joined the room");
        messaging.convertAndSend("/topic/room/" + rid, joinMsg);

        broadcastPresence(rid);
    }

    @MessageMapping("/room.active")
    public void active(ChatMessage message, SimpMessageHeaderAccessor header) {
        if (message.getRoomId() == null || header.getSessionId() == null) return;
        String rid = message.getRoomId().toUpperCase(Locale.ROOT);
        roomService.setActive(rid, header.getSessionId(), Boolean.TRUE.equals(message.getActive()));
        broadcastPresence(rid);
    }

    @MessageMapping("/chat.send")
    public void send(ChatMessage message) {
        if (message.getRoomId() == null) return;
        String rid = message.getRoomId().toUpperCase(Locale.ROOT);
        message.setRoomId(rid);
        message.setType("CHAT");
        if (message.getMessageId() == null || message.getMessageId().isBlank()) {
            message.setMessageId(UUID.randomUUID().toString());
        }
        messaging.convertAndSend("/topic/room/" + rid, message);
    }

    @MessageMapping("/chat.seen")
    public void seen(ChatMessage payload) {
        if (payload.getRoomId() == null) return;
        String rid = payload.getRoomId().toUpperCase(Locale.ROOT);
        roomService.markSeen(rid, payload.getMessageId(), payload.getSender());

        ChatMessage update = new ChatMessage();
        update.setType("SEEN");
        update.setRoomId(rid);
        update.setRoomSeenMap(roomService.getSeenMap(rid));
        messaging.convertAndSend("/topic/seen/" + rid, update);
    }

    @MessageMapping("/chat.typing")
    public void typing(ChatMessage payload) {
        if (payload.getRoomId() == null || payload.getSender() == null) return;
        String rid = payload.getRoomId().toUpperCase(Locale.ROOT);
        payload.setType("TYPING");
        payload.setRoomId(rid);
        messaging.convertAndSend("/topic/typing/" + rid, payload);
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor sha = StompHeaderAccessor.wrap(event.getMessage());
        RoomService.RemovalResult removed = roomService.removeUser(sha.getSessionId());
        if (removed != null) {
            ChatMessage leaveMsg = new ChatMessage();
            leaveMsg.setType("LEAVE");
            leaveMsg.setRoomId(removed.roomId());
            leaveMsg.setSender(removed.username());
            leaveMsg.setContent(removed.username() + " left the room");
            messaging.convertAndSend("/topic/room/" + removed.roomId(), leaveMsg);

            ChatMessage stopTyping = new ChatMessage();
            stopTyping.setType("TYPING");
            stopTyping.setRoomId(removed.roomId());
            stopTyping.setSender(removed.username());
            stopTyping.setTyping(false);
            messaging.convertAndSend("/topic/typing/" + removed.roomId(), stopTyping);

            broadcastPresence(removed.roomId());
        }
    }

    private void broadcastPresence(String roomId) {
        List<String> users = roomService.getUsers(roomId);
        ChatMessage msg = new ChatMessage();
        msg.setType("PRESENCE");
        msg.setRoomId(roomId);
        msg.setUsers(users);
        msg.setActiveUsers(roomService.getActiveUsers(roomId));
        messaging.convertAndSend("/topic/presence/" + roomId, msg);
    }
}