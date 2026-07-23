package com.gtech.recomendation.domain.model;

import java.util.List;
import java.util.UUID;

/**
 * Um item generico ofertado no catalogo: pode ser um produto fisico, um
 * produto digital ou um servico (presencial ou remoto).
 * <p>
 * {@code location} e opcional: faz sentido para servicos presenciais ou
 * experiencias atreladas a um lugar (ex: um passeio turistico, um servico
 * de manutencao domiciliar), mas nao se aplica a produtos de e-commerce
 * comuns ou assinaturas digitais - nesses casos deve ser {@code null}.
 */
public record Item(
        UUID id,
        String name,
        String description,
        ItemType type,
        String category,
        double price,
        String currency,
        List<String> tags,
        String location
) {
}
