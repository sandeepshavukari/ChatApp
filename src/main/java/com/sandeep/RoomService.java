package com.sandeep;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RoomService {

    // roomId -> (sessionId -> username)
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, String>> rooms = new ConcurrentHashMap<>();
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private final SecureRandom random = new SecureRandom();

    public String createRoom() {
        String id;
        do { id = generateId(); } while (rooms.containsKey(id));
        rooms.put(id, new ConcurrentHashMap<>());
        return id;
    }

    public boolean exists(String roomId) {
        return rooms.containsKey(roomId);
    }

    public void addUser(String roomId, String sessionId, String username) {
        rooms.computeIfAbsent(roomId, k -> new ConcurrentHashMap<>()).put(sessionId, username);
    }

    /** Removes user from whichever room they're in; returns the roomId or null. */
    public String removeUser(String sessionId) {
        for (Iterator<Map.Entry<String, ConcurrentHashMap<String, String>>> it = rooms.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<String, ConcurrentHashMap<String, String>> entry = it.next();
            if (entry.getValue().remove(sessionId) != null) {
                String roomId = entry.getKey();
                if (entry.getValue().isEmpty()) it.remove();
                return roomId;
            }
        }
        return null;
    }

    public List<String> getUsers(String roomId) {
        ConcurrentHashMap<String, String> users = rooms.get(roomId);
        return users == null ? Collections.emptyList() : new ArrayList<>(users.values());
    }

    private String generateId() {
        char[] id = new char[6];
        for (int i = 0; i < 6; i++) id[i] = CHARS.charAt(random.nextInt(CHARS.length()));
        return new String(id);
    }
}
