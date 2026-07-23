package com.gtech.recomendation;

import com.gtech.recomendation.support.FixedDimensionEmbeddingModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/**
 * Verifica apenas que o contexto Spring sobe corretamente. Usa Testcontainers
 * (pgvector real) e um EmbeddingModel de teste para nao depender de
 * infraestrutura externa nem de uma API key real do Google GenAI.
 */
@Testcontainers
@SpringBootTest
@ActiveProfiles("it")
@Import(RecomendationApplicationIT.TestEmbeddingModelConfig.class)
class RecomendationApplicationIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres"));

    @Test
    void contextLoads() {
    }

    @TestConfiguration
    static class TestEmbeddingModelConfig {

        @Bean
        @Primary
        EmbeddingModel fixedDimensionEmbeddingModel() {
            return new FixedDimensionEmbeddingModel(8);
        }
    }
}
