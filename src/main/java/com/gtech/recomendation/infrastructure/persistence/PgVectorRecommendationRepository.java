package com.gtech.recomendation.infrastructure.persistence;

import com.gtech.recomendation.domain.model.Item;
import com.gtech.recomendation.domain.model.Order;
import com.gtech.recomendation.domain.port.RecommendationRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Implementacao da porta {@link RecommendationRepository} usando o
 * {@link VectorStore} do Spring AI (pgvector). Esta e a UNICA classe do
 * projeto acoplada ao tipo {@code Document} do Spring AI - o restante da
 * aplicacao trabalha apenas com texto puro.
 */
@Repository
public class PgVectorRecommendationRepository implements RecommendationRepository {

    private static final String METADATA_TYPE = "type";
    private static final String METADATA_CUSTOMER_ID = "customerId";
    private static final String TYPE_ITEM = "ITEM";
    private static final String TYPE_ORDER_HISTORY = "ORDER_HISTORY";

    private final VectorStore vectorStore;

    public PgVectorRecommendationRepository(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void saveItem(Item item) {
        Document document = Document.builder()
                .id(item.id().toString())
                .text(toEmbeddableText(item))
                .metadata(Map.of(
                        METADATA_TYPE, TYPE_ITEM,
                        "itemId", item.id().toString(),
                        "name", item.name(),
                        "category", item.category(),
                        "price", item.price(),
                        "currency", item.currency()))
                .build();
        vectorStore.add(List.of(document));
    }

    @Override
    public void saveOrderHistory(Order order) {
        Document document = Document.builder()
                .id(order.orderId().toString())
                .text(toEmbeddableText(order))
                .metadata(Map.of(
                        METADATA_TYPE, TYPE_ORDER_HISTORY,
                        METADATA_CUSTOMER_ID, order.customerId().toString(),
                        "orderId", order.orderId().toString()))
                .build();
        vectorStore.add(List.of(document));
    }

    @Override
    public List<String> findSimilarItems(String query, int topK) {
        String filter = "%s == '%s'".formatted(METADATA_TYPE, TYPE_ITEM);
        return search(query, topK, filter);
    }

    @Override
    public List<String> findCustomerHistory(UUID customerId, String query, int topK) {
        String filter = "%s == '%s' && %s == '%s'".formatted(
                METADATA_TYPE, TYPE_ORDER_HISTORY, METADATA_CUSTOMER_ID, customerId);
        return search(query, topK, filter);
    }

    private List<String> search(String query, int topK, String filterExpression) {
        return vectorStore.similaritySearch(SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .filterExpression(filterExpression)
                        .build())
                .stream()
                .map(Document::getText)
                .toList();
    }

    /**
     * Representacao em linguagem natural do item, usada para gerar o
     * embedding. {@code location} so entra no texto quando presente, para
     * nao enviesar a busca em itens onde esse atributo nao existe.
     */
    private String toEmbeddableText(Item item) {
        StringBuilder text = new StringBuilder(item.name());
        if (item.location() != null && !item.location().isBlank()) {
            text.append(" in ").append(item.location());
        }
        text.append(".\nType: ").append(item.type()).append(".");
        text.append("\nCategory: ").append(item.category()).append(".");
        text.append("\n").append(item.description());
        if (item.tags() != null && !item.tags().isEmpty()) {
            text.append("\nTags: ").append(String.join(", ", item.tags())).append(".");
        }
        text.append("\nPrice: ").append("%.2f %s.".formatted(item.price(), item.currency()));
        return text.toString();
    }

    private String toEmbeddableText(Order order) {
        StringBuilder text = new StringBuilder("Customer ")
                .append(order.customerId())
                .append(" acquired \"")
                .append(order.itemName())
                .append("\"");
        if (order.itemCategory() != null && !order.itemCategory().isBlank()) {
            text.append(" (category: ").append(order.itemCategory()).append(")");
        }
        if (order.itemLocation() != null && !order.itemLocation().isBlank()) {
            text.append(" in ").append(order.itemLocation());
        }
        text.append(".");
        return text.toString();
    }
}