
package com.example.mailassistai.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.mailassistai.dto.EmailReplyRequest;
import com.example.mailassistai.dto.EmailReplyResponse;
import com.example.mailassistai.service.ReplyAssistService;

@RestController
public class ReplyAssistController {

    private final ReplyAssistService service;

    @Autowired
    public ReplyAssistController(ReplyAssistService service) {
        this.service = service;
    }

    @CrossOrigin(origins = "https://mail.google.com")
    @PostMapping("/generate-reply")
    public EmailReplyResponse emailReply(@RequestBody EmailReplyRequest request) {
        return service.generateReply(request);
    }

}
