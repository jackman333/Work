package zjc.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import zjc.dto.ChatRequestDto;
import zjc.dto.ChatResponseDto;
import zjc.entity.ChatConversation;
import zjc.entity.ChatMessage;
import zjc.result.Result;
import zjc.service.AiChatService;
import zjc.utils.SecurityContextUtil;

import java.util.List;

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
        // 提前获取用户信息
        Long userId = SecurityContextUtil.getCurrentUserId();
        String userType = SecurityContextUtil.getCurrentUserType();
        
        ChatRequestDto request = new ChatRequestDto();
        request.setMessage(message);
        request.setConversationId(conversationId);
        request.setUserId(userId);
        request.setUserType(userType);

        return aiChatService.chatStream(request);
    }

    /*
    获取会话列表
     */
    @GetMapping("/conversation/list")
    public Result<List<ChatConversation>> getConversationList() {
        Long userId = SecurityContextUtil.getCurrentUserId();
        log.info("获取会话列表请求: userId={}", userId);
        return Result.success(aiChatService.getConversationList());
    }

    /*
    获取会话消息列表
     */
    @GetMapping("/conversation/{conversationId}/messages")
    public Result<List<ChatMessage>> getMessageList(@PathVariable Long conversationId) {
        log.info("获取会话消息列表请求: conversationId={}", conversationId);
        return Result.success(aiChatService.getMessageList(conversationId));
    }

    /*
    删除单个会话
     */
    @DeleteMapping("/conversation/{conversationId}")
    public Result<Void> deleteConversation(@PathVariable Long conversationId) {
        log.info("删除会话请求: conversationId={}", conversationId);
        aiChatService.deleteConversation(conversationId);
        return Result.success();
    }

    /*
    清空用户所有会话
     */
    @DeleteMapping("/conversation/all")
    public Result<Void> clearAllConversations() {
        Long userId = SecurityContextUtil.getCurrentUserId();
        log.info("清空所有会话请求: userId={}", userId);
        aiChatService.clearAllConversations();
        return Result.success();
    }
}
