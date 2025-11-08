package com.example.spring_ai_mcp.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class FinanceAdvisorService {

    private final ChatClient chatClient;

    public FinanceAdvisorService(
            ChatClient.Builder chatClientBuilder,
            ToolCallbackProvider toolCallbackProvider) {

        this.chatClient = chatClientBuilder
                .defaultToolCallbacks(toolCallbackProvider)
                .build();
    }

    public String handleUserQuery(String userQuery) {
        String prompt = chatClient.prompt().user(userQuery).toString();
        log.info("prompt {}", prompt);

        return chatClient
                .prompt()
                .user(userQuery)
                .call()
                .content();
    }

}