package com.example.Chatbot.Controller;

import com.example.Chatbot.Model.ChatMessage;
import com.example.Chatbot.Model.ChatResponse;
import com.example.Chatbot.Service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/message")
    public ResponseEntity<ChatResponse> sendMessage(@RequestBody ChatMessage chatMessage) {
        try {
            String response = chatService.processQuery(chatMessage.getMessage(), chatMessage.getCompanyUrl());
            return ResponseEntity.ok(new ChatResponse(response));
        } catch (Exception e) {
            return ResponseEntity.ok(ChatResponse.error("Sorry, something went wrong. Please try again."));
        }
    }
}