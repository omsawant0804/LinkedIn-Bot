package com.inkedinChatbot.LinkedinChatbot.controller;

import com.inkedinChatbot.LinkedinChatbot.entity.BotRequest;
import com.inkedinChatbot.LinkedinChatbot.service.LinkedInBotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class JobBotController {
    private final LinkedInBotService botService;

    @PostMapping("/apply-jobs")
    public ResponseEntity<String> applyJobs(@RequestBody BotRequest request) {
        botService.runBot(request.getSearchQueries());
        return ResponseEntity.ok("Job bot ran successfully.");
    }
}
