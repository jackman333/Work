package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
对话消息实体
 */
@Data
@TableName("chat_message")
public class ChatMessage {

    //消息ID
    @TableId(type = IdType.AUTO)
    private Long id;

    //会话ID
    private Long conversationId;

    //消息角色
    private String role;

    //消息内容
    private String content;

    private LocalDateTime createTime;
}
