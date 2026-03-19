package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import zjc.entity.ChatConversation;

import java.util.List;

/**
 * 会话数据访问层
 * 
 * 作用：提供会话表的CRUD操作
 */
@Mapper
public interface ChatConversationMapper extends BaseMapper<ChatConversation> {

    /**
     * 根据用户ID查询会话列表
     * 
     * @param userId 用户ID
     * @return 会话列表，按更新时间倒序排列
     */
    @Select("SELECT * FROM chat_conversation WHERE user_id = #{userId} ORDER BY update_time DESC")
    List<ChatConversation> selectByUserId(Long userId);

    /**
     * 根据会话编号查询
     * 
     * @param conversationNo 会话编号
     * @return 会话实体
     */
    @Select("SELECT * FROM chat_conversation WHERE conversation_no = #{conversationNo}")
    ChatConversation selectByConversationNo(String conversationNo);

    /**
     * 根据用户ID删除所有会话
     * 
     * @param userId 用户ID
     * @return 删除的会话数量
     */
    @Delete("DELETE FROM chat_conversation WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);
}
