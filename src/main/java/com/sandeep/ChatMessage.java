// package com.sandeep;

// import java.util.List;

// public class ChatMessage {
//     private String type;    // CHAT | PRESENCE | JOIN
//     private String content;
//     private String sender;
//     private String roomId;
//     private List<String> users;

//     public ChatMessage() {}

//     public String getType() { return type; }
//     public void setType(String type) { this.type = type; }

//     public String getContent() { return content; }
//     public void setContent(String content) { this.content = content; }

//     public String getSender() { return sender; }
//     public void setSender(String sender) { this.sender = sender; }

//     public String getRoomId() { return roomId; }
//     public void setRoomId(String roomId) { this.roomId = roomId; }

//     public List<String> getUsers() { return users; }
//     public void setUsers(List<String> users) { this.users = users; }
// }
package com.sandeep;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class ChatMessage {
    private String messageId;
    private String type; // CHAT | PRESENCE | JOIN | LEAVE | SEEN | TYPING
    private String content;
    private String sender;
    private String roomId;
    private List<String> users;

    // Snapchat-style active-on-page presence
    private Boolean active;
    private List<String> activeUsers;

    // WhatsApp-style typing indicator
    private Boolean typing;

    // WhatsApp-style drag-to-reply
    private String replyToSender;
    private String replyToContent;

    // Instagram-style seen receipts
    private Set<String> seenBy;
    private Map<String, Set<String>> roomSeenMap;

    public ChatMessage() {}

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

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

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public List<String> getActiveUsers() { return activeUsers; }
    public void setActiveUsers(List<String> activeUsers) { this.activeUsers = activeUsers; }

    public Boolean getTyping() { return typing; }
    public void setTyping(Boolean typing) { this.typing = typing; }

    public String getReplyToSender() { return replyToSender; }
    public void setReplyToSender(String replyToSender) { this.replyToSender = replyToSender; }

    public String getReplyToContent() { return replyToContent; }
    public void setReplyToContent(String replyToContent) { this.replyToContent = replyToContent; }

    public Set<String> getSeenBy() { return seenBy; }
    public void setSeenBy(Set<String> seenBy) { this.seenBy = seenBy; }

    public Map<String, Set<String>> getRoomSeenMap() { return roomSeenMap; }
    public void setRoomSeenMap(Map<String, Set<String>> roomSeenMap) { this.roomSeenMap = roomSeenMap; }
}