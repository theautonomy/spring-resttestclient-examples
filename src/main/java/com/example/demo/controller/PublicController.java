package com.example.demo.controller;

import com.example.demo.model.Message;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final List<Message> messages = new ArrayList<>();

    public PublicController() {
        messages.add(new Message(1L, "Welcome to the public API", "System"));
        messages.add(new Message(2L, "No authentication required", "System"));
        messages.add(new Message(3L, "Free access for everyone", "System"));
    }

    @GetMapping("/messages")
    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/messages/{id}")
    public ResponseEntity<Message> getMessageById(@PathVariable Long id) {
        Optional<Message> message = messages.stream()
                .filter(m -> m.id().equals(id))
                .findFirst();
        return message.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/messages")
    public ResponseEntity<Message> createMessage(@RequestBody Message message) {
        Message newMessage = new Message(
                (long) (messages.size() + 1),
                message.content(),
                message.author()
        );
        messages.add(newMessage);
        return ResponseEntity.status(HttpStatus.CREATED).body(newMessage);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Public API is running");
    }
}
