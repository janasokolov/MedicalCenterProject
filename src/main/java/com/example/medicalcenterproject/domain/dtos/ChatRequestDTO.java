package com.example.medicalcenterproject.domain.dtos;

import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

public class ChatRequestDTO {

        private List<ChatMessageDTO> history = new ArrayList<>();
        @NotBlank
        private String message;

        public List<ChatMessageDTO> getHistory() { return history; }
        public ChatRequestDTO setHistory(List<ChatMessageDTO> history) { this.history = history; return this; }
        public String getMessage() { return message; }
        public ChatRequestDTO setMessage(String message) { this.message = message; return this; }

}
