package zjc.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import zjc.dto.ChatRequestDto;
import zjc.dto.ChatResponseDto;
import zjc.entity.ChatConversation;
import zjc.entity.ChatMessage;
import zjc.exception.BusinessException;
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
    @PreAuthorize("isAuthenticated()")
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
        
        try {
            // 手动进行权限验证（在流式响应开始之前）
            Long userId;
            String userType;
            
            try {
                userId = SecurityContextUtil.getCurrentUserId();
                userType = SecurityContextUtil.getCurrentUserType();
            } catch (BusinessException e) {
                log.error("流式对话权限验证失败: {}", e.getMessage());
                return Flux.just("{\"error\": true, \"message\": \"" + e.getMessage() + "\"}");
            }
            
            // 权限验证通过，构建请求
            ChatRequestDto request = new ChatRequestDto();
            request.setMessage(message);
            request.setConversationId(conversationId);
            request.setUserId(userId);
            request.setUserType(userType);

            return aiChatService.chatStream(request);
        } catch (Exception e) {
            log.error("流式对话异常", e);
            return Flux.just("{\"error\": true, \"message\": \"系统异常，请稍后重试\"}");
        }
    }

    /*
    获取会话列表
     */
    @GetMapping("/conversation/list")
    @PreAuthorize("isAuthenticated()")
    public Result<List<ChatConversation>> getConversationList() {
        Long userId = SecurityContextUtil.getCurrentUserId();
        log.info("获取会话列表请求: userId={}", userId);
        return Result.success(aiChatService.getConversationList());
    }

    /*
    获取会话消息列表
     */
    @GetMapping("/conversation/{conversationId}/messages")
    @PreAuthorize("isAuthenticated()")
    public Result<List<ChatMessage>> getMessageList(@PathVariable Long conversationId) {
        log.info("获取会话消息列表请求: conversationId={}", conversationId);
        return Result.success(aiChatService.getMessageList(conversationId));
    }

    /*
    删除单个会话
     */
    @DeleteMapping("/conversation/{conversationId}")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> deleteConversation(@PathVariable Long conversationId) {
        log.info("删除会话请求: conversationId={}", conversationId);
        aiChatService.deleteConversation(conversationId);
        return Result.success();
    }

    /*
    清空用户所有会话
     */
    @DeleteMapping("/conversation/all")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> clearAllConversations() {
        Long userId = SecurityContextUtil.getCurrentUserId();
        log.info("清空所有会话请求: userId={}", userId);
        aiChatService.clearAllConversations();
        return Result.success();
    }
}
