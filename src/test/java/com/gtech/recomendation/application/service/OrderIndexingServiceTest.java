package com.gtech.recomendation.application.service;

import com.gtech.recomendation.domain.model.Order;
import com.gtech.recomendation.domain.port.RecommendationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class OrderIndexingServiceTest {

    @Mock
    private RecommendationRepository recommendationRepository;

    @Test
    void delegatesOrderHistoryPersistenceToRepository() {
        OrderIndexingService orderIndexingService = new OrderIndexingService(recommendationRepository);
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID(), "Item Teste", "Categoria Teste", null);

        orderIndexingService.index(order);

        then(recommendationRepository).should().saveOrderHistory(order);
    }
}
