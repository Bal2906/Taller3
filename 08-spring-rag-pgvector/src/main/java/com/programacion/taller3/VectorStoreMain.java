package com.programacion.taller3;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class VectorStoreMain {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Pipeline de carga de documentos a PGVector ===");

        // 1. Leer el documento PDF desde resources/document/example.pdf
        Resource pdfResource = new ClassPathResource("document/example.pdf");
        TikaDocumentReader reader = new TikaDocumentReader(pdfResource);
        List<Document> documents = reader.get();
        System.out.println("Number of documents read: " + documents.size());

        // 2. Dividir los documentos en chunks de tamaño personalizado
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(300)
                .build();
        List<Document> customChunks = splitter.apply(documents);
        System.out.println("Number of custom chunks: " + customChunks.size());

        // 3. Generar embeddings con modelo ONNX local y guardar en PGVector
        try (TransformersEmbeddingModel embeddingModel = PgVectorConfig.createEmbeddingModel()) {
            JdbcTemplate jdbcTemplate = PgVectorConfig.createJdbcTemplate();
            PgVectorStore vectorStore = PgVectorConfig.createVectorStore(jdbcTemplate, embeddingModel, true);

            // Limpiar registros previos para evitar duplicados al re-ejecutar el pipeline
            jdbcTemplate.execute("TRUNCATE TABLE public." + PgVectorConfig.TABLE_NAME);

            vectorStore.add(customChunks);
            System.out.println("Chunks inserted into PGVector: " + customChunks.size());
        }
    }
}
