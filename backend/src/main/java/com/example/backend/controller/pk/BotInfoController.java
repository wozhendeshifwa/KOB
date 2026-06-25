package com.example.backend.controller.pk;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/pk")
public class BotInfoController {
    @GetMapping("getbotinfo/")
    public Map<String, String> getBotInfo() {
        Map<String, String> bot_1 = new HashMap<>();
        bot_1.put("name", "Bot1");
        bot_1.put("rating", "1500");
        return bot_1;
    }
}
