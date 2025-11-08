package com.example.rag.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chroma.vectorstore.ChromaVectorStore;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PdfController {

    private static final Logger log = LoggerFactory.getLogger(PdfController.class);

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private RetryTemplate retryTemplate;

    @PostMapping("/ingest-pdf")
    public String ingestPdf(@RequestParam("file") MultipartFile file) {
        log.info("Received PDF file for ingestion: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            return "File is empty. Please upload a PDF file.";
        }

        try {
            // Save the uploaded file temporarily
            Path tempFile = Files.createTempFile("temp-pdf-", ".pdf");
            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

            // Wrap the temp file as a Resource for Spring AI
            FileSystemResource resource = new FileSystemResource(tempFile.toFile());

            // Read the PDF document
            DocumentReader pdfReader = new PagePdfDocumentReader(resource);
            List<Document> documents = pdfReader.get();
            log.info("Read {} pages from the PDF.", documents.size());

            // Split the documents into smaller chunks
            TextSplitter textSplitter = new TokenTextSplitter();
            List<Document> chunks = textSplitter.apply(documents);
            log.info("Split the documents into {} chunks.", chunks.size());

            // Store the documents in the vector store with retry
            retryTemplate.execute(context -> {
                vectorStore.add(chunks);
                log.info("Ingested {} documents into the vector store.", chunks.size());
                return null;
            });

            // Clean up the temporary file
            Files.delete(tempFile);

            return "PDF ingested successfully! Vector store now contains " + chunks.size() + " document chunks.";
        } catch (IOException e) {
            log.error("Error ingesting PDF file", e);
            return "Error ingesting PDF: " + e.getMessage();
        } catch (Exception e) {
            log.error("Error connecting to vector store", e);
            return "Error connecting to vector store: " + e.getMessage();
        }
    }
}