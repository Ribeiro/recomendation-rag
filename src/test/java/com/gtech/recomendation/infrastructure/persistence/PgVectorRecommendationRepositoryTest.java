package com.gtech.recomendation.infrastructure.persistence;

import com.gtech.recomendation.domain.model.Item;
import com.gtech.recomendation.domain.model.ItemType;
import com.gtech.recomendation.domain.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

/**
 * Testa apenas a logica de mapeamento (dominio -> Document, metadados,
 * texto embutido, resultado -> texto), sem depender de um Postgres real.
 * A cobertura contra um pgvector real fica em
 * {@link PgVectorRecommendationRepositoryIT}.
 */
@ExtendWith(MockitoExtension.class)
class PgVectorRecommendationRepositoryTest {

    @Mock
    private VectorStore vectorStore;

    private PgVectorRecommendationRepository repository;

    @BeforeEach
    void setUp() {
        repository = new PgVectorRecommendationRepository(vectorStore);
    }

    @Test
    void savesItemWithExpectedIdTextAndMetadata() {
        Item item = new Item(UUID.randomUUID(), "Fone Bluetooth", "Fone com cancelamento de ruido",
                ItemType.PRODUCT, "Eletronicos", 499.90, "BRL", List.of("audio", "bluetooth"), null);

        repository.saveItem(item);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Document>> captor = ArgumentCaptor.forClass(List.class);
        then(vectorStore).should().add(captor.capture());
        Document saved = captor.getValue().get(0);

        assertThat(saved.getId()).isEqualTo(item.id().toString());
        assertThat(saved.getText())
                .contains("Fone Bluetooth")
                .contains("Eletronicos")
                .contains("audio, bluetooth")
                .contains("BRL")
                .doesNotContain(" in null");
        assertThat(saved.getMetadata())
                .containsEntry("type", "ITEM")
                .containsEntry("itemId", item.id().toString())
                .containsEntry("name", "Fone Bluetooth")
                .containsEntry("category", "Eletronicos")
                .containsEntry("currency", "BRL");
    }

    @Test
    void savesItemLocationInEmbeddableTextWhenPresent() {
        Item item = new Item(UUID.randomUUID(), "Manutencao de Ar-Condicionado", "Servico presencial",
                ItemType.SERVICE, "Servicos Domesticos", 220.0, "BRL", List.of("manutencao"), "Fortaleza, CE");

        repository.saveItem(item);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Document>> captor = ArgumentCaptor.forClass(List.class);
        then(vectorStore).should().add(captor.capture());

        assertThat(captor.getValue().get(0).getText()).contains("Manutencao de Ar-Condicionado in Fortaleza, CE");
    }

    @Test
    void savesOrderHistoryWithExpectedIdTextAndMetadata() {
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID(), "Item X", "Categoria Y", "Fortaleza, CE");

        repository.saveOrderHistory(order);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Document>> captor = ArgumentCaptor.forClass(List.class);
        then(vectorStore).should().add(captor.capture());
        Document saved = captor.getValue().get(0);

        assertThat(saved.getId()).isEqualTo(order.orderId().toString());
        assertThat(saved.getText())
                .contains(order.itemName())
                .contains(order.itemCategory())
                .contains(order.itemLocation());
        assertThat(saved.getMetadata())
                .containsEntry("type", "ORDER_HISTORY")
                .containsEntry("customerId", order.customerId().toString())
                .containsEntry("orderId", order.orderId().toString());
    }

    @Test
    void findSimilarItemsMapsDocumentsToText() {
        Document doc1 = Document.builder().id("1").text("Texto do item 1").build();
        Document doc2 = Document.builder().id("2").text("Texto do item 2").build();
        given(vectorStore.similaritySearch(any(SearchRequest.class))).willReturn(List.of(doc1, doc2));

        List<String> results = repository.findSimilarItems("consulta de teste", 4);

        assertThat(results).containsExactly("Texto do item 1", "Texto do item 2");
    }

    @Test
    void findCustomerHistoryMapsDocumentsToText() {
        Document doc = Document.builder().id("1").text("Historico do cliente").build();
        given(vectorStore.similaritySearch(any(SearchRequest.class))).willReturn(List.of(doc));

        List<String> results = repository.findCustomerHistory(UUID.randomUUID(), "consulta", 4);

        assertThat(results).containsExactly("Historico do cliente");
    }
}
