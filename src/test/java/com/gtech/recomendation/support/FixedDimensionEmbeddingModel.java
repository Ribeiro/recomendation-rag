package com.gtech.recomendation.support;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Dublê de {@link EmbeddingModel} usado apenas em testes de integração, para
 * exercitar o {@code VectorStore}/pgvector real via Testcontainers sem
 * depender de rede nem de uma API key valida do Google GenAI.
 * <p>
 * Gera vetores pseudo-aleatorios, mas deterministicos por texto (mesmo texto
 * sempre gera o mesmo vetor), o que e suficiente para os testes de
 * integracao aqui: eles validam persistencia e filtragem por metadados
 * (tipo, customerId), nao a qualidade semantica do ranking de similaridade.
 */
public class FixedDimensionEmbeddingModel implements EmbeddingModel {

    private final int dimensions;

    public FixedDimensionEmbeddingModel(int dimensions) {
        this.dimensions = dimensions;
    }

    @Override
    public EmbeddingResponse call(EmbeddingRequest request) {
        List<Embedding> embeddings = new ArrayList<>();
        List<String> instructions = request.getInstructions();
        for (int i = 0; i < instructions.size(); i++) {
            embeddings.add(new Embedding(vectorFor(instructions.get(i)), i));
        }
        return new EmbeddingResponse(embeddings);
    }

    @Override
    public float[] embed(Document document) {
        return vectorFor(document.getText());
    }

    private float[] vectorFor(String text) {
        Random random = new Random(text.hashCode());
        float[] vector = new float[dimensions];
        for (int i = 0; i < dimensions; i++) {
            vector[i] = random.nextFloat() * 2f - 1f;
        }
        return vector;
    }
}