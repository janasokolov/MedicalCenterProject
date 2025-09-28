package com.example.medicalcenterproject.domain.dtos;

public class ChatResponseDTO {

        private String reply;

        public ChatResponseDTO() {}
        public ChatResponseDTO(String reply) { this.reply = reply; }

        public String getReply() { return reply; }
        public ChatResponseDTO setReply(String reply) { this.reply = reply; return this; }
}

