package com.gtech.recomendation.application.service;

import com.gtech.recomendation.domain.model.Item;
import com.gtech.recomendation.domain.model.ItemType;
import com.gtech.recomendation.domain.port.RecommendationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class ItemIndexingServiceTest {

    @Mock
    private RecommendationRepository recommendationRepository;

    @Test
    void delegatesItemPersistenceToRepository() {
        ItemIndexingService itemIndexingService = new ItemIndexingService(recommendationRepository);
        Item item = new Item(UUID.randomUUID(), "Item Teste", "Descricao de teste",
                ItemType.PRODUCT, "Categoria Teste", 10.0, "BRL", List.of("tag"), null);

        itemIndexingService.index(item);

        then(recommendationRepository).should().saveItem(item);
    }
}
