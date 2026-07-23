package com.gtech.recomendation.domain.port;

import com.gtech.recomendation.domain.model.Item;
import com.gtech.recomendation.domain.model.Order;

import java.util.List;
import java.util.UUID;

/**
 * Porta (Onion Architecture) que isola a camada de aplicacao do mecanismo
 * concreto de armazenamento vetorial. A implementacao (pgvector, ou
 * qualquer outro vector store suportado pelo Spring AI) vive na camada de
 * infraestrutura e nao vaza tipos de framework (ex: {@code Document}) para
 * o dominio/aplicacao.
 */
public interface RecommendationRepository {

    void saveItem(Item item);

    void saveOrderHistory(Order order);

    /** RETRIEVAL: itens do catalogo mais similares a consulta. */
    List<String> findSimilarItems(String query, int topK);

    /** RETRIEVAL: historico de itens ja adquiridos pelo cliente informado. */
    List<String> findCustomerHistory(UUID customerId, String query, int topK);
}
