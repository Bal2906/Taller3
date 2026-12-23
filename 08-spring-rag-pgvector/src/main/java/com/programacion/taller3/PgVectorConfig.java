package com.programacion.taller3;

import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

public final class PgVectorConfig {

    public static final String JDBC_URL = "jdbc:postgresql://localhost:5432/vectordb";
    public static final String DB_USER = "postgres";
    public static final String DB_PASSWORD = "postgres";
    public static final int EMBEDDING_DIMENSIONS = 384;
    public static final String TABLE_NAME = "vector_store";

    private PgVectorConfig() {
    }

    public static TransformersEmbeddingModel createEmbeddingModel() throws Exception {
        TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL);
        embeddingModel.setModelResource("classpath:models/model.onnx");
        embeddingModel.setTokenizerResource("classpath:models/tokenizer.json");
        embeddingModel.afterPropertiesSet();
        return embeddingModel;
    }

    public static JdbcTemplate createJdbcTemplate() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(JDBC_URL);
        dataSource.setUsername(DB_USER);
        dataSource.setPassword(DB_PASSWORD);
        return new JdbcTemplate(dataSource);
    }

    public static PgVectorStore createVectorStore(JdbcTemplate jdbcTemplate,
                                                  EmbeddingModel embeddingModel,
                                                  boolean initializeSchema) throws Exception {
        PgVectorStore vectorStore = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .dimensions(EMBEDDING_DIMENSIONS)
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(initializeSchema)
                .schemaName("public")
                .vectorTableName(TABLE_NAME)
                .build();
        vectorStore.afterPropertiesSet();
        return vectorStore;
    }
}
