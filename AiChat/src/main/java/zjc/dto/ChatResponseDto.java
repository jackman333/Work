package zjc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 对话响应DTO
 * 
 * 作用：封装AI对话的响应数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponseDto {

    /**
     * 会话ID
     * 
     * 作用：
     * - 首次对话：返回新创建的会话ID，前端需保存用于后续对话
     * - 继续对话：返回传入的会话ID
     */
    private String conversationId;

    /**
     * AI回复内容
     */
    private String content;

    /**
     * 响应时间
     */
    private LocalDateTime createTime;
}
