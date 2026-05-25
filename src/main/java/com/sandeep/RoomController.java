package com.sandeep;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @PostMapping
    public ResponseEntity<Map<String, String>> create() {
        return ResponseEntity.ok(Map.of("roomId", roomService.createRoom()));
    }

    @GetMapping("/{roomId}/exists")
    public ResponseEntity<Map<String, Boolean>> exists(@PathVariable String roomId) {
        return ResponseEntity.ok(Map.of("exists", roomService.exists(roomId.toUpperCase())));
    }
}
