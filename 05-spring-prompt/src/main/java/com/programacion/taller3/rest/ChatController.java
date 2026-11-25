package com.programacion.taller3.rest;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
public class ChatController {

    final ChatClient chatClient;

    @Value("classpath:/prompts/system-prompt.st")
    Resource systemPrompt;

    @Value("classpath:/prompts/user-prompt.st")
    Resource userPrompt;

    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(
                        // Log request/response del chat
                        new SimpleLoggerAdvisor())
                .build();
    }

    @PostMapping(path = "/chat")
    public String chat(@RequestBody ChatRequest request) {
        return chatClient.prompt()
                .system(promptSystemSpec -> promptSystemSpec
                        .text(systemPrompt))
                .user(promptUserSpec -> promptUserSpec
                        .text(userPrompt)
                        .param("pregunta", request.message()))
                .call()
                .content();
    }
}
