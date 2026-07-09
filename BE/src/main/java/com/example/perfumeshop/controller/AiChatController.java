package com.example.perfumeshop.controller;
import org.springframework.web.bind.annotation.*;
import com.example.perfumeshop.service.AiChatService;
import java.util.Map;

@RestController
@RequestMapping("/ai")
@CrossOrigin(origins = "*")
public class AiChatController {
    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> req) {
        String message = req.get("message");
        String reply = aiChatService.chat(message);
        return Map.of("reply", reply);
    }
}
