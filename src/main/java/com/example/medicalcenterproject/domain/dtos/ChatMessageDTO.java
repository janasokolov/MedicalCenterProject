package com.example.medicalcenterproject.domain.dtos;

import jakarta.validation.constraints.NotBlank;

public class ChatMessageDTO {
    @NotBlank
    private String role;
    @NotBlank
    private String content;

    public String getRole() { return role; }
    public ChatMessageDTO setRole(String role) { this.role = role; return this; }
    public String getContent() { return content; }
    public ChatMessageDTO setContent(String content) { this.content = content; return this; }
}
