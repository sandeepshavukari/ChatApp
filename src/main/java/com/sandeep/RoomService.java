// package com.sandeep;

// import org.springframework.stereotype.Service;

// import java.security.SecureRandom;
// import java.util.*;
// import java.util.concurrent.ConcurrentHashMap;

// @Service
// public class RoomService {

//     // roomId -> (sessionId -> username)
//     private final ConcurrentHashMap<String, ConcurrentHashMap<String, String>> rooms = new ConcurrentHashMap<>();
//     private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
//     private final SecureRandom random = new SecureRandom();

//     public String createRoom() {
//         String id;
//         do { id = generateId(); } while (rooms.containsKey(id));
//         rooms.put(id, new ConcurrentHashMap<>());
//         return id;
//     }

//     public boolean exists(String roomId) {
//         return rooms.containsKey(roomId);
//     }

//     public void addUser(String roomId, String sessionId, String username) {
//         rooms.computeIfAbsent(roomId, k -> new ConcurrentHashMap<>()).put(sessionId, username);
//     }

//     /** Removes user from whichever room they're in; returns the roomId or null. */
//     public String removeUser(String sessionId) {
//         for (Iterator<Map.Entry<String, ConcurrentHashMap<String, String>>> it = rooms.entrySet().iterator(); it.hasNext(); ) {
//             Map.Entry<String, ConcurrentHashMap<String, String>> entry = it.next();
//             if (entry.getValue().remove(sessionId) != null) {
//                 String roomId = entry.getKey();
//                 if (entry.getValue().isEmpty()) it.remove();
//                 return roomId;
//             }
//         }
//         return null;
//     }

//     public List<String> getUsers(String roomId) {
//         ConcurrentHashMap<String, String> users = rooms.get(roomId);
//         return users == null ? Collections.emptyList() : new ArrayList<>(users.values());
//     }

//     private String generateId() {
//         char[] id = new char[6];
//         for (int i = 0; i < 6; i++) id[i] = CHARS.charAt(random.nextInt(CHARS.length()));
//         return new String(id);
//     }
// }
package com.sandeep;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RoomService {

    // roomId -> (sessionId -> username)
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, String>> rooms = new ConcurrentHashMap<>();
    // roomId -> (sessionId -> isActivelyViewingChatPage)
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, Boolean>> activeByRoom = new ConcurrentHashMap<>();
    // roomId -> (messageId -> Set<username>)
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, Set<String>>> seenByRoom = new ConcurrentHashMap<>();

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private final SecureRandom random = new SecureRandom();

    public record RemovalResult(String roomId, String username) {}

    public String createRoom() {
        String id;
        do { id = generateId(); } while (rooms.containsKey(id));
        rooms.put(id, new ConcurrentHashMap<>());
        activeByRoom.put(id, new ConcurrentHashMap<>());
        seenByRoom.put(id, new ConcurrentHashMap<>());
        return id;
    }

    public boolean exists(String roomId) {
        return roomId != null && rooms.containsKey(roomId.toUpperCase(Locale.ROOT));
    }

    public void addUser(String roomId, String sessionId, String username) {
        if (roomId == null || sessionId == null || username == null) return;
        String rid = roomId.toUpperCase(Locale.ROOT);
        rooms.computeIfAbsent(rid, k -> new ConcurrentHashMap<>()).put(sessionId, username);
        activeByRoom.computeIfAbsent(rid, k -> new ConcurrentHashMap<>()).put(sessionId, Boolean.TRUE);
        seenByRoom.computeIfAbsent(rid, k -> new ConcurrentHashMap<>());
    }

    public void setActive(String roomId, String sessionId, boolean active) {
        if (roomId == null || sessionId == null) return;
        String rid = roomId.toUpperCase(Locale.ROOT);
        ConcurrentHashMap<String, String> users = rooms.get(rid);
        if (users == null || !users.containsKey(sessionId)) return;
        activeByRoom.computeIfAbsent(rid, k -> new ConcurrentHashMap<>()).put(sessionId, active);
    }

    public RemovalResult removeUser(String sessionId) {
        if (sessionId == null) return null;
        var it = rooms.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            ConcurrentHashMap<String, String> users = entry.getValue();
            String removedUser = users.remove(sessionId);
            if (removedUser != null) {
                String roomId = entry.getKey();

                ConcurrentHashMap<String, Boolean> roomActive = activeByRoom.get(roomId);
                if (roomActive != null) roomActive.remove(sessionId);

                if (users.isEmpty()) {
                    it.remove();
                    activeByRoom.remove(roomId);
                    seenByRoom.remove(roomId);
                }
                return new RemovalResult(roomId, removedUser);
            }
        }
        return null;
    }

    public List<String> getUsers(String roomId) {
        if (roomId == null) return Collections.emptyList();
        ConcurrentHashMap<String, String> users = rooms.get(roomId.toUpperCase(Locale.ROOT));
        return users == null ? Collections.emptyList() : new ArrayList<>(users.values());
    }

    public List<String> getActiveUsers(String roomId) {
        if (roomId == null) return Collections.emptyList();
        String rid = roomId.toUpperCase(Locale.ROOT);
        ConcurrentHashMap<String, String> users = rooms.get(rid);
        ConcurrentHashMap<String, Boolean> states = activeByRoom.get(rid);
        if (users == null || states == null) return Collections.emptyList();

        LinkedHashSet<String> activeNames = new LinkedHashSet<>();
        for (Map.Entry<String, String> entry : users.entrySet()) {
            if (Boolean.TRUE.equals(states.get(entry.getKey()))) {
                activeNames.add(entry.getValue());
            }
        }
        return new ArrayList<>(activeNames);
    }

    public void markSeen(String roomId, String messageId, String username) {
        if (roomId == null || messageId == null || username == null) return;
        String rid = roomId.toUpperCase(Locale.ROOT);
        seenByRoom
                .computeIfAbsent(rid, k -> new ConcurrentHashMap<>())
                .computeIfAbsent(messageId, k -> ConcurrentHashMap.newKeySet())
                .add(username);
    }

    public Map<String, Set<String>> getSeenMap(String roomId) {
        if (roomId == null) return Collections.emptyMap();
        ConcurrentHashMap<String, Set<String>> map = seenByRoom.get(roomId.toUpperCase(Locale.ROOT));
        return map == null ? Collections.emptyMap() : new HashMap<>(map);
    }

    private String generateId() {
        char[] id = new char[6];
        for (int i = 0; i < 6; i++) id[i] = CHARS.charAt(random.nextInt(CHARS.length()));
        return new String(id);
    }
}