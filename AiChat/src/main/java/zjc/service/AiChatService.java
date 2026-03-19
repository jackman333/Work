package zjc.service;

import reactor.core.publisher.Flux;
import zjc.dto.ChatRequestDto;
import zjc.dto.ChatResponseDto;
import zjc.entity.ChatConversation;
import zjc.entity.ChatMessage;

import java.util.List;

public interface AiChatService {

    ChatResponseDto chat(ChatRequestDto request);

    Flux<String> chatStream(ChatRequestDto request);

    List<ChatConversation> getConversationList();

    List<ChatMessage> getMessageList(Long conversationId);

    void deleteConversation(Long conversationId);

    void clearAllConversations();
}
