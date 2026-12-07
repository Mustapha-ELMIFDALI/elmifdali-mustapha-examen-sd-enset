package elmifdali.chatbotservice.controllers;

import elmifdali.chatbotservice.agent.BankAssistant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final BankAssistant assistant;

    public ChatController(BankAssistant assistant) {
        this.assistant = assistant;
    }

    public record ChatRequest(String message, String conversationId) {
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@RequestBody ChatRequest request) {
        if (request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Message vide"));
        }
        String conversation = request.conversationId() == null ? "default" : request.conversationId();
        try {
            return ResponseEntity.ok(Map.of("answer", assistant.ask(conversation, request.message())));
        } catch (Exception e) {
            return ResponseEntity.status(503).body(Map.of("error", "Assistant indisponible : " + e.getMessage()));
        }
    }
}
