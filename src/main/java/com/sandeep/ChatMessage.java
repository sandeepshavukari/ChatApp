package com.sandeep;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class ChatMessage {
    private String type;             // JOIN, LEAVE, CHAT, PRESENCE, SEEN, TYPING
    private String roomId;
    private String sender;
    private String content;
    private String messageId;
    private String replyToMessageId;
    private String replyToSender;
    private String replyToContent;
    private String imageData;        // compressed data:image/jpeg;base64,...
    private String deviceId;
    private String tabId;
    private boolean active;
    private boolean typing;
    private List<String> users;
    private List<String> activeUsers;
    private Map<String, Set<String>> roomSeenMap;

    public ChatMessage() {
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public String getReplyToMessageId() { return replyToMessageId; }
    public void setReplyToMessageId(String replyToMessageId) { this.replyToMessageId = replyToMessageId; }

    public String getReplyToSender() { return replyToSender; }
    public void setReplyToSender(String replyToSender) { this.replyToSender = replyToSender; }

    public String getReplyToContent() { return replyToContent; }
    public void setReplyToContent(String replyToContent) { this.replyToContent = replyToContent; }

    public String getImageData() { return imageData; }
    public void setImageData(String imageData) { this.imageData = imageData; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getTabId() { return tabId; }
    public void setTabId(String tabId) { this.tabId = tabId; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isTyping() { return typing; }
    public void setTyping(boolean typing) { this.typing = typing; }

    public List<String> getUsers() { return users; }
    public void setUsers(List<String> users) { this.users = users; }

    public List<String> getActiveUsers() { return activeUsers; }
    public void setActiveUsers(List<String> activeUsers) { this.activeUsers = activeUsers; }

    public Map<String, Set<String>> getRoomSeenMap() { return roomSeenMap; }
    public void setRoomSeenMap(Map<String, Set<String>> roomSeenMap) { this.roomSeenMap = roomSeenMap; }
}