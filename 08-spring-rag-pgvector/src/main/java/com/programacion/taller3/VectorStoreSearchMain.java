package com.programacion.taller3;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class VectorStoreSearchMain {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Pipeline de consulta en PGVector ===");

        String textToSearch = (args.length > 0)
                ? String.join(" ", args)
                : "modalidades de titulación";

        System.out.println("Query: " + textToSearch);

        try (TransformersEmbeddingModel embeddingModel = PgVectorConfig.createEmbeddingModel()) {
            JdbcTemplate jdbcTemplate = PgVectorConfig.createJdbcTemplate();
            PgVectorStore vectorStore = PgVectorConfig.createVectorStore(jdbcTemplate, embeddingModel, false);

            SearchRequest searchRequest = SearchRequest.builder()
                    .query(textToSearch)
                    .topK(3)
                    .build();

            List<Document> results = vectorStore.similaritySearch(searchRequest);

            if (results == null || results.isEmpty()) {
                System.out.println("No results found.");
                return;
            }

            for (Document doc : results) {
                System.out.println("----------------------------------------");
                System.out.println("Score: " + doc.getScore());
                System.out.println("Text: " + doc.getText());
            }
        }
    }
}
