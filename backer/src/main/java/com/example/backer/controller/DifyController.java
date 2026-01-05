package com.example.backer.controller;

import com.example.backer.utils.DifyClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/dify")
@RequiredArgsConstructor
public class DifyController {
    private final DifyClient difyClient;

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestParam String query, @RequestParam String bot) {
        SseEmitter emitter = new SseEmitter(0L);
        emitter.onTimeout(emitter::complete);
        emitter.onError(e -> emitter.complete());
        difyClient.sendChatMessageStream(query, bot, emitter);
        return emitter;
    }

    @PostMapping("/chat")
    public String chat(@RequestParam String query, @RequestParam String bot) {
        return difyClient.sendChatMessage(query, bot);
    }
}
