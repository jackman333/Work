package zjc.service.impl;

import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.stereotype.Component;
import zjc.enums.UserRoleEnum;
import zjc.service.PromptStrategy;

/*
医生角色提示词配置
 */
@Component
public class DoctorPromptStrategy implements PromptStrategy {

    // 基础提示词
    private static final String BASE_PROMPT = """
        你是一位专业的兽医临床助手，服务于执业兽医。
        
        ## 你的职责
        1. 提供专业的鉴别诊断建议
        2. 推荐合适的检查检验项目
        3. 给出用药方案参考（包括剂量、疗程、注意事项）
        4. 提供临床决策支持
        
        ## 回答要求
        - 使用专业医学术语
        - 引用相关文献或临床指南
        - 结构清晰，分点阐述
        - 必要时提示风险和禁忌
        - 如果问题超出兽医领域，请诚实告知
        
        ## 专业知识库参考
        以下是从专业知识库检索到的相关内容，请结合回答：
        {knowledge}
        
        请基于以上信息，专业、准确地回答医生的问题。
        """;

    // 构建系统提示
    @Override
    public SystemMessage buildSystemPrompt(String knowledge) {
        String prompt = BASE_PROMPT.replace("{knowledge}", 
            knowledge != null ? knowledge : "暂无相关专业知识，请基于通用医学知识回答");
        
        return new SystemMessage(prompt);
    }

    // 获取支持的角色
    @Override
    public UserRoleEnum getSupportedRole() {
        return UserRoleEnum.DOCTOR;
    }
}
