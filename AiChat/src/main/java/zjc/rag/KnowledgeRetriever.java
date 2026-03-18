package zjc.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import zjc.enums.UserRoleEnum;
import zjc.service.CacheService;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
/*
RAG检索
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeRetriever {

    private final VectorStore vectorStore;
    private final CacheService cacheService;

    @Value("${ai.rag.top-k:5}")
    private int topK;

    @Value("${ai.rag.similarity-threshold:0.3}")
    private double similarityThreshold;

    @Value("${ai.rag.cache.enabled:true}")
    private boolean cacheEnabled;

    @Value("${ai.rag.cache.ttl-minutes:30}")
    private int cacheTtlMinutes;

    private static final String CACHE_PREFIX = "ai:rag:cache:";
    // RAG检索
    public String retrieve(String query, UserRoleEnum userRole) {
        log.info("开始RAG检索 - query: {}, role: {}, topK: {}, threshold: {}", 
            query, userRole.getCode(), topK, similarityThreshold);

        if (!cacheEnabled) {
            return doRetrieve(query, userRole);
        }
        // 缓存键
        String cacheKey = buildCacheKey(query, userRole);
        // 缓存
        String result = cacheService.getOrLoad(cacheKey, String.class,
            () -> doRetrieve(query, userRole),
            Duration.ofMinutes(cacheTtlMinutes));

        if (result != null) {
            log.info("RAG检索完成 - 缓存状态: {}", 
                cacheService.hasKey(cacheKey) ? "命中" : "未命中");
        }
        
        return result;
    }
    // RAG执行检索
    private String doRetrieve(String query, UserRoleEnum userRole) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(similarityThreshold)
                .build();
        
        List<Document> documents = vectorStore.similaritySearch(searchRequest);

        log.info("向量搜索返回文档数: {}", documents.size());
        
        if (documents.isEmpty()) {
            log.info("未找到相关知识: query={}, role={}", query, userRole.getCode());
            return null;
        }
        //处理返回数据
        return documents.stream()
                .map(doc -> {
                    Object role = doc.getMetadata().get("user_role");
                    Object sourceObj = doc.getMetadata().get("source");
                    String source = sourceObj != null ? sourceObj.toString() : "未知来源";
                    return "【角色:" + role + "】【来源】" + source + "\n" + doc.getText();
                })
                .collect(Collectors.joining("\n\n---\n\n"));
    }
    // 生成缓存键
    private String buildCacheKey(String query, UserRoleEnum userRole) {
        int queryHash = (query + "_" + userRole.getCode()).hashCode();
        return CACHE_PREFIX + Math.abs(queryHash);
    }
    // 清除缓存
    public void clearCache() {
        cacheService.deleteByPattern(CACHE_PREFIX + "*");
        log.info("已清除所有RAG缓存");
    }
    public void clearCache(String query, UserRoleEnum userRole) {
        String cacheKey = buildCacheKey(query, userRole);
        cacheService.delete(cacheKey);
        log.info("已清除RAG缓存: key={}", cacheKey);
    }
}
