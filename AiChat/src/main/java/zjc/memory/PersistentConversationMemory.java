package zjc.memory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import zjc.entity.ChatMessage;
import zjc.mapper.ChatMessageMapper;
import zjc.service.CacheService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
/*
会话记忆
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PersistentConversationMemory implements ConversationMemory {

    private final ChatMessageMapper chatMessageMapper;
    private final CacheService cacheService;
    private final ObjectMapper objectMapper;

    @Value("${ai.memory.cache.enabled:true}")
    private boolean cacheEnabled;

    @Value("${ai.memory.cache.ttl-hours:2}")
    private int cacheTtlHours;

    @Value("${ai.memory.max-messages:10}")
    private int maxMessages;

    private static final String CACHE_PREFIX = "ai:memory:";
    private static final int DEFAULT_MAX_MESSAGES = 10;
    //内存存储
    private final Map<String, List<Message>> localCache = new ConcurrentHashMap<>();

    //添加会话消息
    @Override
    public void addMessage(String conversationId, Message message) {
        if (cacheEnabled) {
            String key = getCacheKey(conversationId);
            // 从缓存中获取
            List<Message> history = getHistory(conversationId, Integer.MAX_VALUE);
            history.add(message);
            //会话长度超过限制，则截取最后几条
            if (history.size() > maxMessages * 2) {
                history = new ArrayList<>(history.subList(history.size() - maxMessages, history.size()));
            }
            //缓存
            cacheToRedis(key, history);
        } else {
            //使用本地缓存
            List<Message> history = localCache.computeIfAbsent(conversationId, 
                k -> loadFromDatabase(conversationId));
            history.add(message);

            if (history.size() > DEFAULT_MAX_MESSAGES * 2) {
                history = history.subList(history.size() - DEFAULT_MAX_MESSAGES, history.size());
                localCache.put(conversationId, history);
            }
        }
    }
    //获取历史对话
    @Override
    public List<Message> getHistory(String conversationId, int maxMessages) {
        List<Message> history;
        //从缓存中获取
        if (cacheEnabled) {
            String key = getCacheKey(conversationId);
            history = getFromRedis(key);
            // 缓存未命中，则从数据库中加载
            if (history == null) {
                history = loadFromDatabase(conversationId);
                cacheToRedis(key, history);
            }
        } else {
            //从本地缓存
            history = localCache.computeIfAbsent(conversationId, 
                k -> loadFromDatabase(conversationId));
        }
        //截取指定长度
        int start = Math.max(0, history.size() - maxMessages);
        return new ArrayList<>(history.subList(start, history.size()));
    }
    //清空历史对话
    @Override
    public void clearHistory(String conversationId) {
        if (cacheEnabled) {
            String key = getCacheKey(conversationId);
            cacheService.delete(key);
        } else {
            localCache.remove(conversationId);
        }
        log.info("已清除会话记忆: {}", conversationId);
    }
    //持久化对话记录
    @Override
    public void saveToDatabase(String conversationId, String userMessage, String assistantMessage) {
        LocalDateTime now = LocalDateTime.now();

        ChatMessage userMsg = new ChatMessage();
        userMsg.setConversationId(Long.parseLong(conversationId));
        userMsg.setRole("USER");
        userMsg.setContent(userMessage);
        userMsg.setCreateTime(now);
        chatMessageMapper.insert(userMsg);

        ChatMessage assistantMsg = new ChatMessage();
        assistantMsg.setConversationId(Long.parseLong(conversationId));
        assistantMsg.setRole("ASSISTANT");
        assistantMsg.setContent(assistantMessage);
        assistantMsg.setCreateTime(now);
        chatMessageMapper.insert(assistantMsg);

        log.debug("已保存对话记录: conversationId={}", conversationId);
    }
    //从数据库中加载对话记录
    private List<Message> loadFromDatabase(String conversationId) {
        List<ChatMessage> messages = chatMessageMapper.selectByConversationId(
            Long.parseLong(conversationId));

        return messages.stream()
            .map(msg -> "USER".equals(msg.getRole()) 
                ? new UserMessage(msg.getContent())
                : new AssistantMessage(msg.getContent())
            )
            .collect(Collectors.toList());
    }
    //生成缓存键
    private String getCacheKey(String conversationId) {
        return CACHE_PREFIX + conversationId;
    }
    //从缓存中获取会话记录
    private List<Message> getFromRedis(String key) {
        try {
            String cached = cacheService.get(key, String.class);
            if (cached == null) {
                return null;
            }
            //反序列化
            List<Map<String, String>> messageList = objectMapper.readValue(
                cached,
                //指定类型
                new TypeReference<List<Map<String, String>>>() {}
            );
            //转换为集合对象
            return messageList.stream()
                .map(m -> {
                    String role = m.get("role");
                    String content = m.get("content");
                    return "USER".equals(role) 
                        ? new UserMessage(content) 
                        : new AssistantMessage(content);
                })
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("从Redis读取会话记忆失败: {}", e.getMessage());
            return null;
        }
    }
    //缓存会话记录
    private void cacheToRedis(String key, List<Message> messages) {
        try {
            List<Map<String, String>> messageList = messages.stream()
                .map(msg -> {
                    Map<String, String> m = Map.of(
                        "role", msg instanceof UserMessage ? "USER" : "ASSISTANT",
                        "content", msg.getText()
                    );
                    return m;
                })
                .collect(Collectors.toList());
            
            String json = objectMapper.writeValueAsString(messageList);
            cacheService.set(key, json, Duration.ofHours(cacheTtlHours));
        } catch (JsonProcessingException e) {
            log.warn("序列化会话记忆失败: {}", e.getMessage());
        }
    }
    //预加载会话记录
    public void preloadConversation(String conversationId) {
        if (cacheEnabled) {
            String key = getCacheKey(conversationId);
            if (!cacheService.hasKey(key)) {
                List<Message> history = loadFromDatabase(conversationId);
                cacheToRedis(key, history);
            }
        } else {
            if (!localCache.containsKey(conversationId)) {
                localCache.put(conversationId, loadFromDatabase(conversationId));
            }
        }
    }
    //清空所有缓存
    public void clearAllCache() {
        cacheService.deleteByPattern(CACHE_PREFIX + "*");
        log.info("已清除所有会话记忆缓存");
    }
}
