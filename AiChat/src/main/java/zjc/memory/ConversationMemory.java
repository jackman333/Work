package zjc.memory;

import org.springframework.ai.chat.messages.Message;

import java.util.List;

public interface ConversationMemory {

    void addMessage(String conversationId, Message message);

    List<Message> getHistory(String conversationId, int maxMessages);

    void clearHistory(String conversationId);

    void saveToDatabase(String conversationId, String userMessage, String assistantMessage);

    void clearAllCache();
}
