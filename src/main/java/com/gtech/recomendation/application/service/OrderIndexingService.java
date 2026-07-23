package com.gtech.recomendation.application.service;

import com.gtech.recomendation.domain.model.Order;
import com.gtech.recomendation.domain.port.RecommendationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderIndexingService {

    private final RecommendationRepository recommendationRepository;

    public OrderIndexingService(RecommendationRepository recommendationRepository) {
        this.recommendationRepository = recommendationRepository;
    }

    public void index(Order order) {
        recommendationRepository.saveOrderHistory(order);
        log.info("[INDEXING] Saved order {} as purchase history for customer {}",
                order.orderId(), order.customerId());
    }
}
