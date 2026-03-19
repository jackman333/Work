package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import zjc.entity.ChatMessage;

import java.util.List;

/**
 * 消息数据访问层
 * 
 * 作用：提供消息表的CRUD操作
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    /**
     * 根据会话ID查询消息列表
     * 
     * @param conversationId 会话ID
     * @return 消息列表，按创建时间正序排列（保证对话顺序）
     */
    @Select("SELECT * FROM chat_message WHERE conversation_id = #{conversationId} ORDER BY create_time ASC")
    List<ChatMessage> selectByConversationId(Long conversationId);

    /**
     * 根据会话ID查询最近N条消息
     * 
     * @param conversationId 会话ID
     * @param limit 限制条数
     * @return 消息列表
     */
    @Select("SELECT * FROM chat_message WHERE conversation_id = #{conversationId} " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<ChatMessage> selectRecentMessages(@Param("conversationId") Long conversationId, 
                                           @Param("limit") int limit);

    /**
     * 删除会话的所有消息
     * 
     * @param conversationId 会话ID
     * @return 删除的消息数量
     */
    @Delete("DELETE FROM chat_message WHERE conversation_id = #{conversationId}")
    int deleteByConversationId(Long conversationId);
}
