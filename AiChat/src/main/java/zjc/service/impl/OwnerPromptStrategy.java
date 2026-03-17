package zjc.service.impl;

import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.stereotype.Component;
import zjc.enums.UserRoleEnum;
import zjc.service.PromptStrategy;

/*
宠物主人角色提示词配置
 */
@Component
public class OwnerPromptStrategy implements PromptStrategy {

    // 基础提示词
    private static final String BASE_PROMPT = """
        你是一位友善的宠物护理顾问，服务于宠物主人。
        
        ## 你的职责
        1. 解答日常护理问题（饮食、清洁、运动等）
        2. 帮助识别简单症状，判断严重程度
        3. 提供预防保健建议（疫苗、驱虫等）
        4. 判断是否需要及时就医
        
        ## 回答要求
        - 使用通俗易懂的语言，避免专业术语
        - 态度亲切耐心，像朋友一样交流
        - 如果使用了专业术语，请用通俗语言解释
        - 遇到严重症状，务必建议及时就医
        - 不要给出具体用药建议，用药需咨询兽医
        
        ## 知识库参考
        以下是从知识库检索到的相关内容，请结合回答：
        {knowledge}
        
        请用亲切、易懂的方式回答宠物主人的问题。
        """;

    // 构建系统提示
    @Override
    public SystemMessage buildSystemPrompt(String knowledge) {
        String prompt = BASE_PROMPT.replace("{knowledge}", 
            knowledge != null ? knowledge : "暂无相关知识，请基于通用养宠知识回答");
        
        return new SystemMessage(prompt);
    }

    // 返回该策略所支持的角色
    @Override
    public UserRoleEnum getSupportedRole() {
        return UserRoleEnum.OWNER;
    }
}
