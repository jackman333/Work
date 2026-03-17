package zjc.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import zjc.enums.UserRoleEnum;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/*
文档加载器,将知识库文档加载到向量存储
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DocumentLoader {

    private final VectorStore vectorStore;

    @Value("classpath:knowledge/doctor/**/*.md")
    private Resource[] doctorResources;

    @Value("classpath:knowledge/owner/**/*.md")
    private Resource[] ownerResources;

    // 加载文档
    @PostConstruct
    public void loadDocuments() {
        try {
            int totalDocs = 0;
            
            totalDocs += loadResources(doctorResources, UserRoleEnum.DOCTOR);
            totalDocs += loadResources(ownerResources, UserRoleEnum.OWNER);
            
            log.info("知识库文档加载完成", totalDocs);
        } catch (Exception e) {
            log.error("知识库加载失败", e.getMessage(), e);
        }
    }

    // 重新加载文档
    public void reloadDocuments() {
        log.info("========== 开始重新加载知识库 ==========");
        loadDocuments();
    }
    // 加载资源
    private int loadResources(Resource[] resources, UserRoleEnum role) {
        if (resources == null || resources.length == 0) {
            log.warn("未找到 {} 角色的知识库文档", role.getCode());
            return 0;
        }

        log.info("找到 {} 个 {} 角色的文档文件", resources.length, role.getCode());

        List<Document> allDocuments = new ArrayList<>();
        // 遍历资源
        for (Resource resource : resources) {
            try {
                
                TextReader reader = new TextReader(resource);
                List<Document> documents = reader.get();
                
                log.info("文档 {} 读取到 {} 个原始文档", resource.getFilename(), documents.size());

                TokenTextSplitter splitter = TokenTextSplitter.builder()
                        .withChunkSize(500)
                        .withMinChunkSizeChars(100)
                        .withMinChunkLengthToEmbed(5)
                        .withMaxNumChunks(10000)
                        .withKeepSeparator(true)
                        .build();
                        
                List<Document> splitDocuments = splitter.split(documents);

                splitDocuments.forEach(doc -> {
                    doc.getMetadata().put("user_role", role.getCode());
                    doc.getMetadata().put("source", resource.getFilename());
                });

                allDocuments.addAll(splitDocuments);
                
                log.info("文档 {} 分割后共 {} 个片段", resource.getFilename(), splitDocuments.size());

            } catch (Exception e) {
                log.error("加载文档失败: {}", resource.getFilename(), e);
            }
        }

        if (!allDocuments.isEmpty()) {
            vectorStore.add(allDocuments);
            log.info("向量化存储完成");
        }

        return allDocuments.size();
    }
}
