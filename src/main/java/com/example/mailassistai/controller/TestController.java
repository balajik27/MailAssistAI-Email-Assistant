
package com.example.mailassistai.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.mailassistai.service.TestAiService;

@RestController
public class TestController {

    private final TestAiService service;

    public TestController(TestAiService service) {
        this.service = service;
    }

    @GetMapping("/test")
    public String test() {
        return service.generateTestReply();
    }

}
