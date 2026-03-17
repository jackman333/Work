package zjc.memory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;
import zjc.entity.ChatMessage;
import zjc.mapper.ChatMessageMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/*
持久化会话记忆
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PersistentConversationMemory implements ConversationMemory {

    private final ChatMessageMapper chatMessageMapper;

    // 会话记忆缓存
    private final Map<String, List<Message>> memoryCache = new ConcurrentHashMap<>();

    // 默认最大消息数
    private static final int DEFAULT_MAX_MESSAGES = 10;

    // 添加消息
    @Override
    public void addMessage(String conversationId, Message message) {
        List<Message> history = memoryCache.computeIfAbsent(conversationId, k -> 
            loadFromDatabase(conversationId));
        
        history.add(message);

        if (history.size() > DEFAULT_MAX_MESSAGES * 2) {
            history = history.subList(history.size() - DEFAULT_MAX_MESSAGES, history.size());
            memoryCache.put(conversationId, history);
        }
    }

    // 获取历史消息
    @Override
    public List<Message> getHistory(String conversationId, int maxMessages) {
        List<Message> history = memoryCache.computeIfAbsent(conversationId, k -> 
            loadFromDatabase(conversationId));

        int start = Math.max(0, history.size() - maxMessages);
        return history.subList(start, history.size());
    }

    // 清除历史消息
    @Override
    public void clearHistory(String conversationId) {
        memoryCache.remove(conversationId);
        log.info("已清除会话记忆: {}", conversationId);
    }

    // 保存对话记录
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

    // 从数据库加载对话记录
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

    // 预加载会话
    public void preloadConversation(String conversationId) {
        if (!memoryCache.containsKey(conversationId)) {
            memoryCache.put(conversationId, loadFromDatabase(conversationId));
        }
    }
}
