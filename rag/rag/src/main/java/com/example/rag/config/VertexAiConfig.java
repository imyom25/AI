package com.example.rag.config;

import org.springframework.ai.chroma.vectorstore.ChromaApi;
import org.springframework.ai.chroma.vectorstore.ChromaVectorStore;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vertexai.embedding.VertexAiEmbeddingConnectionDetails;
import org.springframework.ai.vertexai.embedding.text.VertexAiTextEmbeddingModel;
import org.springframework.ai.vertexai.embedding.text.VertexAiTextEmbeddingModelName;
import org.springframework.ai.vertexai.embedding.text.VertexAiTextEmbeddingOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class VertexAiConfig {

    @Value("${spring.ai.vertex.ai.gemini.project-id}")
    private String projectId;

    @Value("${spring.ai.vertex.ai.gemini.location}")
    private String location;

//    @Value("${spring.ai.vectorstore.chroma.host}")
//    private String host;
//    @Value("${spring.ai.vectorstore.chroma.port}")
//    private int port;

    /**
     * Updates and provides the connection details for Vertex AI.
     * This class encapsulates project and location information.
     *
     * @return a configured VertexAiEmbeddingConnectionDetails instance.
     */
    @Bean
    public VertexAiEmbeddingConnectionDetails vertexAiEmbeddingConnectionDetails() {
        return VertexAiEmbeddingConnectionDetails.builder()
                .projectId(projectId) // Use environment variable
                .location(location) // Use environment variable
                .build();
    }

    @Bean
    public VertexAiTextEmbeddingModel textEmbeddingModel(VertexAiEmbeddingConnectionDetails connectionDetails) throws IOException {
        VertexAiTextEmbeddingOptions options = VertexAiTextEmbeddingOptions.builder()
                .model(VertexAiTextEmbeddingModelName.TEXT_EMBEDDING_004)
                .build();
        return new VertexAiTextEmbeddingModel(connectionDetails, options);
    }

//    @Bean
//    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
//        return ChromaVectorStore.builder(ChromaApi.builder().baseUrl("http://localhost:8000").build(), embeddingModel)
//                // other properties omitted here
//                .build();
//    }
}

