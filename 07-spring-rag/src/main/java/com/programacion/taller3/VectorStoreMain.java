package com.programacion.taller3;

import io.qdrant.client.PointIdFactory;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.ValueFactory;
import io.qdrant.client.VectorsFactory;
import io.qdrant.client.grpc.Collections;
import io.qdrant.client.grpc.Points;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.util.List;
import java.util.Map;

public class VectorStoreMain {

    public static void main(String[] args) throws Exception {
        System.out.println("Spring Boot application started!");
        // You can add your logic here to interact with the RAG model or perform other tasks.

        // leer el PDF
        Resource pdfResource = new ClassPathResource("document/example.pdf");

        // PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfResource);
        TikaDocumentReader reader = new TikaDocumentReader(pdfResource);

        List<Document> documents = reader.get();

        System.out.println("Number of documents read: " + documents.size());

        //-- Dividir los documentos en chunks de tamaño personalizado
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(300)
                .build();

        List<Document> customChunks = splitter.apply(documents);

        System.out.println("Number of custom chunks: " + customChunks.size());

        //--embeddings
        try (TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL)) {
            embeddingModel.setModelResource("classpath:models/model.onnx");
            embeddingModel.setTokenizerResource("classpath:models/tokenizer.json");
            embeddingModel.afterPropertiesSet();

            var textos = customChunks.stream()
                    .map(Document::getText)
                    .toList();

            EmbeddingRequest request = new EmbeddingRequest(textos, null);

            EmbeddingResponse response = embeddingModel.call(request);

            System.out.println("Number of embeddings generated: " + response.getResults().size());

            //--base vectorial
            String collectionName = "test-rag";
            try (QdrantClient client = new QdrantClient(
                    QdrantGrpcClient.newBuilder("localhost", 6334, false).build())) {

                if (!response.getResults().isEmpty()) {
                    int vectorSize = response.getResults().getFirst().getOutput().length;
                    boolean exists = client.collectionExistsAsync(collectionName).get();
                    if (!exists) {
                        client.createCollectionAsync(
                                collectionName,
                                Collections.VectorParams.newBuilder()
                                        .setSize(vectorSize)
                                        .setDistance(Collections.Distance.Cosine)
                                        .build()
                        ).get();
                        System.out.println("Collection created: " + collectionName + " (size=" + vectorSize + ")");
                    }
                }

                int index = 1;
                for (var it : response.getResults()) {
                    var vector = it.getOutput();
                    System.out.println("Embedding size: " + vector.length);

                    //insertar en la DB
                    var puntos = List.of(
                            Points.PointStruct.newBuilder()
                                    .setId(PointIdFactory.id(index))
                                    .setVectors(VectorsFactory.vectors(vector))
                                    .putAllPayload(Map.of(
                                            "text", ValueFactory.value(textos.get(index - 1))
                                    ))
                                    .build()
                    );
                    client.upsertAsync(collectionName, puntos).get();
                    index++;
                }
                System.out.println("Points inserted into Qdrant: " + (index - 1));
            }
        }
    }
}
