package zjc.dto;

import lombok.Data;

/*
对话请求DTO
 */
@Data
public class ChatRequestDto {

    //会话ID（可选）
    private String conversationId;

    //用户消息
    private String message;
}
