package com.example.rag.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class RagController {

    private static final Logger log = LoggerFactory.getLogger(RagController.class);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Autowired
    public RagController(ChatModel chatModel, VectorStore vectorStore) {
        this.chatClient = ChatClient.builder(chatModel).build();
        this.vectorStore = vectorStore;
    }

    @GetMapping("/ask")
    public String askQuestion(@RequestParam("question") String question) {
        log.info("Received question: {}", question);

        // Step 1: Retrieve relevant documents from the vector store
        log.info("Retrieving relevant documents from vector store...");
        List<Document> documents = vectorStore.similaritySearch(question);

        if (documents.isEmpty()) {
            log.warn("No relevant documents found. Answering with general knowledge.");
            PromptTemplate promptTemplate = new PromptTemplate(question);
            Prompt prompt = promptTemplate.create();
            ChatResponse response = chatClient.prompt(prompt).call().chatResponse();
            return response.getResult().getOutput().getText();
        }

        log.info("Found {} relevant documents.", documents.size());

        // Step 2: Create a context string from the retrieved documents
        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));
        log.debug("Context for LLM: {}", context);

        // Step 3: Create a prompt with the user's question and the context
        PromptTemplate promptTemplate = new PromptTemplate("""
                You are a helpful assistant. Use the following information to answer the question.
                If you don't know the answer, just say "I don't know" and do not make anything up.

                Context:
                {context}

                Question: {question}
                """);

        Prompt prompt = promptTemplate.create(Map.of("question", question, "context", context));

        // Step 4: Call the LLM with the augmented prompt
        log.info("Sending augmented prompt to LLM...");
        ChatResponse response = chatClient.prompt(prompt).call().chatResponse();

        String answer = response.getResult().getOutput().getText();
        log.info("Received answer from LLM: {}", answer);

        return answer;
    }
}
