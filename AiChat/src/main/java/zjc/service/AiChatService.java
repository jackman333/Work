package zjc.service;

import reactor.core.publisher.Flux;
import zjc.dto.ChatRequestDto;
import zjc.dto.ChatResponseDto;

public interface AiChatService {

    ChatResponseDto chat(ChatRequestDto request);

    Flux<String> chatStream(ChatRequestDto request);

    void deleteConversation(Long conversationId);

    void clearAllConversations();
}
