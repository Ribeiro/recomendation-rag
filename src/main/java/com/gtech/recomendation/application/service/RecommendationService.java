package com.gtech.recomendation.application.service;

import com.gtech.recomendation.domain.model.Order;
import com.gtech.recomendation.domain.port.RecommendationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class RecommendationService {

    private static final int TOP_K = 4;

    private final ChatClient chatClient;
    private final RecommendationRepository recommendationRepository;

    public RecommendationService(ChatClient recommendationChatClient,
                                  RecommendationRepository recommendationRepository) {
        this.chatClient = recommendationChatClient;
        this.recommendationRepository = recommendationRepository;
    }

    public String recommendFor(Order order) {
        String searchQuery = buildSearchQuery(order);

        // ===== FASE 1: RETRIEVAL =====
        // Embeda a consulta e busca no pgvector tanto os itens disponiveis quanto
        // o historico de aquisicoes deste cliente (busca por similaridade vetorial).
        log.info("[RETRIEVAL] Searching pgvector for available items and history of customer {}",
                order.customerId());
        List<String> availableItems = recommendationRepository.findSimilarItems(searchQuery, TOP_K);
        List<String> purchaseHistory = recommendationRepository.findCustomerHistory(
                order.customerId(), searchQuery, TOP_K);
        log.info("[RETRIEVAL] Retrieved {} candidate items and {} history entries",
                availableItems.size(), purchaseHistory.size());

        // ===== FASE 2: AUGMENTATION =====
        // Injeta o contexto recuperado no prompt que sera enviado ao LLM.
        String augmentedPrompt = buildAugmentedPrompt(order, availableItems, purchaseHistory);
        log.info("[AUGMENTATION] Built augmented prompt with the retrieved context");

        // ===== FASE 3: GENERATION =====
        // O LLM infere o perfil do cliente e produz a recomendacao fundamentada
        // apenas no contexto recuperado (evita alucinacao de itens inexistentes).
        log.info("[GENERATION] Asking the LLM to generate recommendations for order {}", order.orderId());
        return chatClient.prompt()
                .user(augmentedPrompt)
                .call()
                .content();
    }

    /** Texto em linguagem natural usado para gerar o embedding de busca. */
    private String buildSearchQuery(Order order) {
        StringBuilder query = new StringBuilder("Products or services related to: ").append(order.itemName());
        if (hasText(order.itemCategory())) {
            query.append(" (category: ").append(order.itemCategory()).append(")");
        }
        if (hasText(order.itemLocation())) {
            query.append(" in ").append(order.itemLocation());
        }
        return query.toString();
    }

    private String buildAugmentedPrompt(Order order, List<String> availableItems, List<String> purchaseHistory) {
        String categorySuffix = hasText(order.itemCategory())
                ? " (category: %s)".formatted(order.itemCategory())
                : "";
        String locationGuidance = hasText(order.itemLocation())
                ? "Prefer items located in the same city/region as \"%s\", but only when location is a relevant attribute for the item (ignore this for items where location does not apply)."
                        .formatted(order.itemLocation())
                : "Location is not a relevant attribute for this recommendation - ignore it and focus on category and tags.";

        return """
                The customer just acquired "%s"%s.

                == AVAILABLE PRODUCTS/SERVICES (retrieved from the catalog) ==
                %s

                == CUSTOMER PURCHASE HISTORY (previously acquired) ==
                %s

                Infer the customer's interests and profile from the acquired item and history above.
                Recommend up to 3 products or services chosen ONLY from the AVAILABLE section that best
                complement that profile, by category and tags, so that together they make sense as a
                coherent set of recommendations.
                %s
                Do NOT recommend any item the customer has already acquired (avoid repetition).
                Keep the whole response to 5 lines maximum: be short, explanatory and to the point.
                Write the final recommendation in Brazilian Portuguese.
                """.formatted(
                order.itemName(),
                categorySuffix,
                renderContext(availableItems),
                purchaseHistory.isEmpty() ? "No previous purchases." : renderContext(purchaseHistory),
                locationGuidance);
    }

    private String renderContext(List<String> texts) {
        return String.join("\n---\n", texts);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
