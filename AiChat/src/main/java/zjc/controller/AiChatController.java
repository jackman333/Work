package zjc.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import zjc.dto.ChatRequestDto;
import zjc.dto.ChatResponseDto;
import zjc.result.Result;
import zjc.service.AiChatService;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    /*
    同步对话接口
     */
    @PostMapping("/chat")
    public Result<ChatResponseDto> chat(@RequestBody ChatRequestDto request) {
        log.info("收到同步对话请求: {}", request.getMessage());
        return Result.success(aiChatService.chat(request));
    }

    /*
    流式对话接口（Flux 方式）
     */
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam String message,
                                    @RequestParam(required = false) String conversationId) {
        log.info("收到流式对话请求: {}", message);
        ChatRequestDto request = new ChatRequestDto();
        request.setMessage(message);
        request.setConversationId(conversationId);

        return aiChatService.chatStream(request);
    }
}
