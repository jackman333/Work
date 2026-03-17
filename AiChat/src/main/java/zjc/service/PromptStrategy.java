package zjc.service;

import org.springframework.ai.chat.messages.SystemMessage;
import zjc.enums.UserRoleEnum;

public interface PromptStrategy {

    SystemMessage buildSystemPrompt(String knowledge);

    UserRoleEnum getSupportedRole();
}
