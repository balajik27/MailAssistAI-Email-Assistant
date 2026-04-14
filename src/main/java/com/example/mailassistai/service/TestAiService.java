
package com.example.mailassistai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class TestAiService {

    private final ChatClient chatClient;

    public TestAiService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String generateTestReply() {
        System.out.println("Generating response...");
        return chatClient.prompt("Write a professional email greeting")
                .call()
                .chatResponse()
                .getResult()
                .getOutput().getText();

    }

}
