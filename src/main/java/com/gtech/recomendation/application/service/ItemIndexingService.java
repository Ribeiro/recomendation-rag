package com.gtech.recomendation.application.service;

import com.gtech.recomendation.domain.model.Item;
import com.gtech.recomendation.domain.port.RecommendationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ItemIndexingService {

    private final RecommendationRepository recommendationRepository;

    public ItemIndexingService(RecommendationRepository recommendationRepository) {
        this.recommendationRepository = recommendationRepository;
    }

    public void index(Item item) {
        recommendationRepository.saveItem(item);
        log.info("[INDEXING] Indexed item '{}' ({}) into the vector store", item.name(), item.id());
    }
}
