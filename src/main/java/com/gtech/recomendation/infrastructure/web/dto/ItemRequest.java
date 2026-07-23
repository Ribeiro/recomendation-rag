package com.gtech.recomendation.infrastructure.web.dto;

import com.gtech.recomendation.domain.model.Item;
import com.gtech.recomendation.domain.model.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/**
 * Tamanhos limitados de proposito: o texto de cada item vira embedding e
 * entra no prompt do LLM (ate 4 itens por vez, ver RecommendationService.TOP_K).
 * Sem esse limite, uma description gigante indexada por engano poderia
 * inflar memoria e estourar o contexto do modelo quando recuperada.
 */
public record ItemRequest(
        @NotNull UUID itemId,

        @NotBlank
        @Size(max = 200)
        String name,

        @NotBlank
        @Size(max = 2000)
        String description,

        @NotNull ItemType type,

        @NotBlank
        @Size(max = 100)
        String category,

        @Positive double price,

        @NotBlank
        @Size(min = 3, max = 3)
        String currency,

        @Size(max = 20)
        List<@Size(max = 50) String> tags,

        @Size(max = 200)
        String location
) {
    public Item toDomain() {
        return new Item(itemId, name, description, type, category, price, currency, tags, location);
    }
}