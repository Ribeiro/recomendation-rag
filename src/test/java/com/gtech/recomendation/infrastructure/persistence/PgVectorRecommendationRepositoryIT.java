package com.gtech.recomendation.infrastructure.persistence;

import com.gtech.recomendation.domain.model.Item;
import com.gtech.recomendation.domain.model.ItemType;
import com.gtech.recomendation.domain.model.Order;
import com.gtech.recomendation.domain.port.RecommendationRepository;
import com.gtech.recomendation.support.FixedDimensionEmbeddingModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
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

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sobe um Postgres real com a extensao pgvector via Testcontainers e valida
 * o comportamento do repositorio contra o banco de verdade: persistencia,
 * filtragem por tipo de documento (ITEM/ORDER_HISTORY) e isolamento por
 * customerId. O EmbeddingModel real (Google GenAI) e substituido por um
 * dublê local (sem rede) - ver {@link FixedDimensionEmbeddingModel}.
 */
@Testcontainers
@SpringBootTest
@ActiveProfiles("it")
@Import(PgVectorRecommendationRepositoryIT.TestEmbeddingModelConfig.class)
class PgVectorRecommendationRepositoryIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres"));

    @Autowired
    private RecommendationRepository recommendationRepository;

    @Test
    void indexesAndRetrievesItemsFilteredByType() {
        Item eletronico = new Item(UUID.randomUUID(), "Fone Bluetooth Teste IT",
                "Fone de teste para integracao", ItemType.PRODUCT, "Eletronicos",
                199.90, "BRL", List.of("audio"), null);
        Item servicoFortaleza = new Item(UUID.randomUUID(), "Manutencao de Ar-Condicionado Teste IT",
                "Servico de teste em Fortaleza", ItemType.SERVICE, "Servicos Domesticos",
                220.00, "BRL", List.of("manutencao"), "Fortaleza, CE");

        recommendationRepository.saveItem(eletronico);
        recommendationRepository.saveItem(servicoFortaleza);

        List<String> results = recommendationRepository.findSimilarItems("manutencao domestica em Fortaleza", 10);

        assertThat(results)
                .anyMatch(text -> text.contains("Fone Bluetooth Teste IT"))
                .anyMatch(text -> text.contains("Manutencao de Ar-Condicionado Teste IT"));
    }

    @Test
    void isolatesCustomerHistoryByCustomerId() {
        UUID customerA = UUID.randomUUID();
        UUID customerB = UUID.randomUUID();

        recommendationRepository.saveOrderHistory(
                new Order(UUID.randomUUID(), customerA, "Item do Cliente A Teste IT", "Categoria X", null));
        recommendationRepository.saveOrderHistory(
                new Order(UUID.randomUUID(), customerB, "Item do Cliente B Teste IT", "Categoria X", null));

        List<String> historyA = recommendationRepository.findCustomerHistory(customerA, "Categoria X", 10);

        assertThat(historyA)
                .anyMatch(text -> text.contains("Item do Cliente A Teste IT"))
                .noneMatch(text -> text.contains("Item do Cliente B Teste IT"));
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
