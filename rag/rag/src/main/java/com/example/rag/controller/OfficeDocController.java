package com.example.rag.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api")
public class OfficeDocController {

    private static final Logger log = LoggerFactory.getLogger(OfficeDocController.class);

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private RetryTemplate retryTemplate;

    @PostMapping("/ingest-officedoc")
    public String ingestOfficeDoc(@RequestParam("file") MultipartFile file) {
        log.info("Received Office document for ingestion: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            return "File is empty. Please upload an Office document (e.g., .docx).";
        }

        try (InputStream inputStream = file.getInputStream()) {
            // Read the document based on its type. This example supports .docx.
            // You can add logic here for .xlsx, .pptx, etc. if needed.
            String fileExtension = getFileExtension(file.getOriginalFilename());
            List<Document> documents = Collections.emptyList();

            if ("docx".equalsIgnoreCase(fileExtension)) {
                documents = readWordDocument(inputStream);
            } else {
                return "Unsupported file type. This endpoint only supports .docx files.";
            }

            if (documents.isEmpty()) {
                return "No content found in the document.";
            }

            log.info("Read {} document from the file.", documents.size());

            // Split the documents into smaller chunks
            TextSplitter textSplitter = new TokenTextSplitter();
            List<Document> chunks = textSplitter.apply(documents);
            log.info("Split the documents into {} chunks.", chunks.size());

            // Store the documents in the vector store with retry
            retryTemplate.execute(context -> {
                vectorStore.add(chunks);
                log.info("Ingested {} document chunks into the vector store.", chunks.size());
                return null;
            });

            return "Office document ingested successfully! Vector store now contains " + chunks.size() + " document chunks.";
        } catch (IOException e) {
            log.error("Error ingesting Office document", e);
            return "Error ingesting document: " + e.getMessage();
        } catch (Exception e) {
            log.error("Error connecting to vector store or during processing", e);
            return "Error processing file: " + e.getMessage();
        }
    }

    /**
     * Reads a .docx file and returns its content as a single document.
     * @param inputStream The input stream of the uploaded file.
     * @return A list containing a single Document with the full text content.
     * @throws IOException if there is an error reading the stream.
     */
    private List<Document> readWordDocument(InputStream inputStream) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(inputStream)) {
            XWPFWordExtractor extractor = new XWPFWordExtractor(doc);
            String text = extractor.getText();
            return List.of(new Document(text));
        }
    }

    /**
     * Helper method to get the file extension.
     * @param fileName The name of the file.
     * @return The file extension in lowercase, or an empty string if not found.
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1).toLowerCase();
        }
        return "";
    }
}
