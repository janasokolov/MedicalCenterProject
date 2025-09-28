package com.example.medicalcenterproject.domain.web;

import com.example.medicalcenterproject.domain.dtos.ChatRequestDTO;
import com.example.medicalcenterproject.domain.dtos.ChatResponseDTO;
import com.example.medicalcenterproject.domain.services.ChatService;
import com.openai.models.chat.completions.ChatCompletionMessageParam;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/chat")
public class ChatApiController extends BaseController{

    private static final Logger log = (Logger) LoggerFactory.getLogger(ChatApiController.class);
    private final ChatService chat;

    public ChatApiController(ChatService chat) {
        this.chat = chat;
    }

    @PostMapping
    public ResponseEntity<Map<String,String>> chat(@RequestBody Map<String,String> body) {
        String msg = body.getOrDefault("message", "").trim();
        if (msg.isBlank()) return ResponseEntity.badRequest().body(Map.of("reply",""));

        try {
            String reply = chat.reply(msg);
            return ResponseEntity.ok(Map.of("reply", reply));
        } catch (Exception e) {
            log.error("Chat API error", e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("reply", "Sorry, I’m having trouble right now."));
        }
    }
}
