package com.sandeep;

import java.util.List;

public class ChatMessage {
    private String type;    // CHAT | PRESENCE | JOIN
    private String content;
    private String sender;
    private String roomId;
    private List<String> users;

    public ChatMessage() {}

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public List<String> getUsers() { return users; }
    public void setUsers(List<String> users) { this.users = users; }
}
