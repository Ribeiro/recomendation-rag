package com.gtech.recomendation.domain.model;

import java.util.UUID;

/**
 * Evento de aquisicao de um item por um cliente (compra de produto ou
 * contratacao de servico). Carrega os dados do item no proprio evento
 * (event-carried state transfer), sem exigir uma nova consulta ao catalogo.
 * <p>
 * {@code itemCategory} e {@code itemLocation} sao opcionais: usados quando
 * disponiveis para melhorar a busca por similaridade e a composicao do
 * prompt, mas a recomendacao funciona mesmo quando ausentes.
 */
public record Order(
        UUID orderId,
        UUID customerId,
        String itemName,
        String itemCategory,
        String itemLocation
) {
}
