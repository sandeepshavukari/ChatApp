package com.sandeep;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DeviceSessionRegistry {

    public record SessionMeta(String roomId, String sender, String deviceId, String tabId) {}

    private final Map<String, Map<String, String>> roomDeviceSessions = new ConcurrentHashMap<>();
    private final Map<String, SessionMeta> sessionIndex = new ConcurrentHashMap<>();
    private final Set<String> replacedSessions = ConcurrentHashMap.newKeySet();

    private String normRoom(String roomId) {
        return roomId == null ? null : roomId.toUpperCase(Locale.ROOT);
    }

    public String register(String roomId, String sender, String deviceId, String tabId, String newSessionId) {
        String rid = normRoom(roomId);
        SessionMeta previousMeta = sessionIndex.put(newSessionId, new SessionMeta(rid, sender, deviceId, tabId));
        if (previousMeta != null && (!previousMeta.roomId().equals(rid) || !previousMeta.deviceId().equals(deviceId))) {
            removeSession(previousMeta.roomId(), previousMeta.deviceId(), newSessionId);
        }

        if (rid == null || deviceId == null || deviceId.isBlank()) {
            return null;
        }

        Map<String, String> deviceMap = roomDeviceSessions.computeIfAbsent(rid, k -> new ConcurrentHashMap<>());
        String oldSessionId = deviceMap.put(deviceId, newSessionId);

        if (oldSessionId != null && !oldSessionId.equals(newSessionId)) {
            replacedSessions.add(oldSessionId);
            sessionIndex.remove(oldSessionId);
            return oldSessionId;
        }
        return null;
    }

    public boolean consumeIfReplaced(String sessionId) {
        return replacedSessions.remove(sessionId);
    }

    public SessionMeta removeBySessionId(String sessionId) {
        SessionMeta meta = sessionIndex.remove(sessionId);
        if (meta == null) {
            return null;
        }
        Map<String, String> deviceMap = roomDeviceSessions.get(meta.roomId());
        if (deviceMap != null && meta.deviceId() != null) {
            deviceMap.remove(meta.deviceId(), sessionId);
            if (deviceMap.isEmpty()) {
                roomDeviceSessions.remove(meta.roomId(), deviceMap);
            }
        }
        return meta;
    }

    private void removeSession(String roomId, String deviceId, String sessionId) {
        Map<String, String> deviceMap = roomDeviceSessions.get(roomId);
        if (deviceMap != null && deviceId != null) {
            deviceMap.remove(deviceId, sessionId);
        }
    }

    public int activeDeviceCount(String roomId) {
        String rid = normRoom(roomId);
        Map<String, String> deviceMap = rid == null ? null : roomDeviceSessions.get(rid);
        return deviceMap == null ? 0 : deviceMap.size();
    }
}
