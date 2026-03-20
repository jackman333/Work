package zjc.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import zjc.dto.ChatRequestDto;
import zjc.dto.ChatResponseDto;
import zjc.entity.ChatConversation;
import zjc.entity.ChatMessage;
import zjc.enums.UserRoleEnum;
import zjc.exception.BusinessException;
import zjc.mapper.ChatConversationMapper;
import zjc.mapper.ChatMessageMapper;
import zjc.memory.ConversationMemory;
import zjc.rag.KnowledgeRetriever;
import zjc.service.AiChatService;
import zjc.service.PromptStrategy;
import zjc.utils.OrderNoGenerator;
import zjc.utils.SecurityContextUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/*
核心流程：
 * 1. 身份识别 → 确定用户角色
 * 2. RAG 检索 → 获取相关知识
 * 3. 会话记忆 → 加载历史对话
 * 4. 提示词构建 → 组装完整 Prompt
 * 5. AI 调用 → 生成回复
 * 6. 结果存储 → 保存对话记录
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private final ChatClient chatClient;
    private final KnowledgeRetriever knowledgeRetriever;
    private final ConversationMemory conversationMemory;
    private final ChatConversationMapper conversationMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final List<PromptStrategy> promptStrategies;

    private Map<UserRoleEnum, PromptStrategy> strategyMap;
    @Autowired
    @Qualifier("aiTaskExecutor")
    private Executor aiTaskExecutor;
    // 同步对话
    @Override
    @Transactional
    public ChatResponseDto chat(ChatRequestDto request) {
        UserRoleEnum userRole = determineUserRole();
        Long userId = SecurityContextUtil.getCurrentUserId();
        log.info("用户身份: {}", userRole.getDesc());
        // 获取提示词
        PromptStrategy strategy = getStrategy(userRole);
        String conversationId = getOrCreateConversationId(request, userRole, userId);
        //并行任务
        //异步获取相关知识
        CompletableFuture<String> ragFuture=CompletableFuture.supplyAsync(()->
                knowledgeRetriever.retrieve(request.getMessage(), userRole),aiTaskExecutor
        );
        //异步获取会话历史
        CompletableFuture<List<Message>> historyFuture=CompletableFuture.supplyAsync(()->
                conversationMemory.getHistory(conversationId, 10),aiTaskExecutor
        );
        //等待任务全部完成
        CompletableFuture.allOf(ragFuture,historyFuture).join();
        String knowledge=ragFuture.join();
        List<Message> history=historyFuture.join();
        //同步获取
//        String knowledge = knowledgeRetriever.retrieve(request.getMessage(), userRole);
        log.debug("RAG 检索结果: {}", knowledge != null ? "找到相关知识" : "未找到相关知识");
        // 构建 Prompt
        SystemMessage systemPrompt = strategy.buildSystemPrompt(knowledge);
        //同步获取会话历史
//        List<Message> history = conversationMemory.getHistory(conversationId, 10);
        List<Message> allMessages = buildMessages(systemPrompt, history, request.getMessage());
        // 调用 AI
        String response = chatClient.prompt()
                .messages(allMessages)
                .call()
                .content();
        // 保存对话记录
        conversationMemory.addMessage(conversationId, new UserMessage(request.getMessage()));
        conversationMemory.addMessage(conversationId, new AssistantMessage(response));
        conversationMemory.saveToDatabase(conversationId, request.getMessage(), response);
        // 返回结果
        return ChatResponseDto.builder()
                .conversationId(conversationId)
                .content(response)
                .createTime(LocalDateTime.now())
                .build();
    }

    //流式对话
    @Override
    public Flux<String> chatStream(ChatRequestDto request) {
        //使用 Controller 传入的用户信息（避免 SecurityContext 在异步线程中丢失）
        UserRoleEnum userRole = "STAFF".equals(request.getUserType()) ? UserRoleEnum.DOCTOR : UserRoleEnum.OWNER;
        PromptStrategy strategy = getStrategy(userRole);
        //获取或创建会话ID
        AtomicReference<String> conversationIdRef = new AtomicReference<>();
        conversationIdRef.set(getOrCreateConversationId(request, userRole, request.getUserId()));
        //获取相关知识添加到系统提示词的参数中
        String knowledge = knowledgeRetriever.retrieve(request.getMessage(), userRole);
        SystemMessage systemPrompt = strategy.buildSystemPrompt(knowledge);
        //构建 Prompt
        List<Message> history = conversationMemory.getHistory(conversationIdRef.get(), 10);
        List<Message> allMessages = buildMessages(systemPrompt, history, request.getMessage());
        //调用 AI
        conversationMemory.addMessage(conversationIdRef.get(), new UserMessage(request.getMessage()));
        StringBuilder fullResponse = new StringBuilder();
        return chatClient.prompt()
                .messages(allMessages)
                .stream()
                .content()
                .doOnNext(chunk -> fullResponse.append(chunk))
                .doOnComplete(() -> {
                    String response = fullResponse.toString();
                    conversationMemory.addMessage(conversationIdRef.get(), new AssistantMessage(response));
//                    conversationMemory.saveToDatabase(conversationIdRef.get(), request.getMessage(), response);
                    log.info("流式对话完成，会话ID: {}", conversationIdRef.get());
                })
                .doOnError(error -> log.error("流式对话异常", error));
    }

    //确定用户角色
    private UserRoleEnum determineUserRole() {
        String userType = SecurityContextUtil.getCurrentUserType();
        return "STAFF".equals(userType) ? UserRoleEnum.DOCTOR : UserRoleEnum.OWNER;
    }

    //获取提示词
    private PromptStrategy getStrategy(UserRoleEnum role) {
        if (strategyMap == null) {
            strategyMap = promptStrategies.stream()
                    .collect(Collectors.toMap(
                            PromptStrategy::getSupportedRole,
                            Function.identity()
                    ));
        }
        return strategyMap.get(role);
    }

    //获取或创建会话ID
    private String getOrCreateConversationId(ChatRequestDto request, UserRoleEnum userRole, Long userId) {
        //历史会话，尝试使用传入的会话ID
        if (request.getConversationId() != null && !request.getConversationId().isEmpty()) {
            //验证会话ID
            ChatConversation conversation = conversationMapper.selectById(request.getConversationId());
            return conversation.getId().toString();
        }
        //新会话
        ChatConversation conversation = new ChatConversation();
        conversation.setConversationNo(OrderNoGenerator.generate("CONV"));
        conversation.setUserId(userId);
        conversation.setUserType(userRole.getCode());
        conversation.setTitle(truncateTitle(request.getMessage()));
        conversation.setCreateTime(LocalDateTime.now());
        conversation.setUpdateTime(LocalDateTime.now());
        //保存会话
        conversationMapper.insert(conversation);
        return conversation.getId().toString();
    }

    //构建消息
    private List<Message> buildMessages(SystemMessage systemPrompt, 
                                         List<Message> history, 
                                         String userMessage) {
        List<Message> allMessages = new ArrayList<>();
        allMessages.add(systemPrompt);
        allMessages.addAll(history);
        allMessages.add(new UserMessage(userMessage));
        return allMessages;
    }

    //截取标题
    private String truncateTitle(String message) {
        return message.length() > 20 ? message.substring(0, 20) + "..." : message;
    }

    //删除单个会话
    @Override
    @Transactional
    public void deleteConversation(Long conversationId) {
        Long userId = SecurityContextUtil.getCurrentUserId();
        
        ChatConversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException(404, "会话不存在");
        }
        
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除此会话");
        }
        //删除会话历史
        conversationMemory.clearHistory(conversationId.toString());
        //删除会话消息
        chatMessageMapper.deleteByConversationId(conversationId);
        //删除会话
        conversationMapper.deleteById(conversationId);
    }

    //清空用户所有会话
    @Override
    @Transactional
    public void clearAllConversations() {
        Long userId = SecurityContextUtil.getCurrentUserId();
        
        List<ChatConversation> conversations = conversationMapper.selectByUserId(userId);
        //todo 批量删除待优化
        for (ChatConversation conversation : conversations) {
            conversationMemory.clearHistory(conversation.getId().toString());
            chatMessageMapper.deleteByConversationId(conversation.getId());
        }
        //删除会话
        conversationMapper.deleteByUserId(userId);
        //清空缓存
        conversationMemory.clearAllCache();
    }

    //获取会话列表
    @Override
    public List<ChatConversation> getConversationList() {
        Long userId = SecurityContextUtil.getCurrentUserId();
        List<ChatConversation> conversations = conversationMapper.selectByUserId(userId);
        return conversations;
    }

    //获取会话消息列表
    @Override
    public List<ChatMessage> getMessageList(Long conversationId) {
        Long userId = SecurityContextUtil.getCurrentUserId();
        
        ChatConversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException(404, "会话不存在");
        }
        
        if (!conversation.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权查看此会话");
        }
        
        List<ChatMessage> messages = chatMessageMapper.selectByConversationId(conversationId);
        return messages;
    }
}
