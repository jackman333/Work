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
    
    //用户ID（流式接口使用）
    private Long userId;
    
    //用户类型（流式接口使用）
    private String userType;
}
