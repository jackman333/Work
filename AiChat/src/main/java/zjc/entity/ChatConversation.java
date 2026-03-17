package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
对话会话实体
 */
@Data
@TableName("chat_conversation")
public class ChatConversation {

    //会话ID
    @TableId(type = IdType.AUTO)
    private Long id;

    //会话编号
    private String conversationNo;

    //用户ID
    private Long userId;

    //用户类型
    private String userType;

    //会话标题
    private String title;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
