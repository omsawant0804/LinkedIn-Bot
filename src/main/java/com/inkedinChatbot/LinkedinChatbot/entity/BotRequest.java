package com.inkedinChatbot.LinkedinChatbot.entity;

import lombok.Data;

import java.util.List;

@Data
public class BotRequest {
    private List<String> searchQueries;
}
