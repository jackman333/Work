package zjc.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import zjc.enums.UserRoleEnum;

import java.util.List;
import java.util.stream.Collectors;

//知识检索器
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeRetriever {

    private final VectorStore vectorStore;

    @Value("${ai.rag.top-k:5}")
    private int topK;

    @Value("${ai.rag.similarity-threshold:0.3}")
    private double similarityThreshold;

    //检索相关知识
    public String retrieve(String query, UserRoleEnum userRole) {
        log.info("开始RAG检索 - query: {}, role: {}, topK: {}, threshold: {}", 
            query, userRole.getCode(), topK, similarityThreshold);
        //创建搜索请求
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(similarityThreshold)
                .build();
        List<Document> documents = vectorStore.similaritySearch(searchRequest);

        log.info("向量搜索返回文档数: {}", documents.size());
        //判断是否找到相关知识
        if (documents.isEmpty()) {
            log.info("未找到相关知识: query={}, role={}", query, userRole.getCode());
            return null;
        }
        //构建知识
        return documents.stream()
                .map(doc -> {
                    Object role = doc.getMetadata().get("user_role");
                    Object sourceObj = doc.getMetadata().get("source");
                    String source = sourceObj != null ? sourceObj.toString() : "未知来源";
                    return "【角色:" + role + "】【来源】" + source + "\n" + doc.getText();
                })
                .collect(Collectors.joining("\n\n---\n\n"));
    }
}
