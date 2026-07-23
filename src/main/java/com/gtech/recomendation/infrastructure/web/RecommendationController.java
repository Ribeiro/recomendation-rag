package com.gtech.recomendation.infrastructure.web;

import com.gtech.recomendation.application.service.ItemIndexingService;
import com.gtech.recomendation.application.service.OrderIndexingService;
import com.gtech.recomendation.application.service.RecommendationService;
import com.gtech.recomendation.domain.model.Item;
import com.gtech.recomendation.domain.model.Order;
import com.gtech.recomendation.infrastructure.demo.SampleEvents;
import com.gtech.recomendation.infrastructure.web.dto.ItemRequest;
import com.gtech.recomendation.infrastructure.web.dto.OrderRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/demo")
@Tag(name = "Recomendacao", description = "Indexacao de itens/pedidos e geracao de recomendacoes via RAG")
public class RecommendationController {

    private final ItemIndexingService itemIndexingService;
    private final RecommendationService recommendationService;
    private final OrderIndexingService orderIndexingService;

    public RecommendationController(ItemIndexingService itemIndexingService,
                                     RecommendationService recommendationService,
                                     OrderIndexingService orderIndexingService) {
        this.itemIndexingService = itemIndexingService;
        this.recommendationService = recommendationService;
        this.orderIndexingService = orderIndexingService;
    }

    @Operation(summary = "Indexa o catalogo de exemplo",
            description = "Indexa no vector store o catalogo de demonstracao definido em SampleEvents "
                    + "(mistura de produtos, assinaturas e servicos).")
    @PostMapping("/index-catalog")
    public String indexCatalog() {
        List<Item> catalog = SampleEvents.catalog();
        catalog.forEach(itemIndexingService::index);
        return "Indexed " + catalog.size() + " items into the vector store.";
    }

    @Operation(summary = "Indexa um item customizado",
            description = "Recebe um produto ou servico e o indexa no vector store para uso futuro em recomendacoes.")
    @PostMapping("/items")
    public String indexItem(@Valid @RequestBody ItemRequest itemRequest) {
        Item item = itemRequest.toDomain();
        itemIndexingService.index(item);
        return "Indexed item '" + item.name() + "'.";
    }

    @Operation(summary = "Gera recomendacao para o pedido de exemplo",
            description = "Indexa o pedido de demonstracao definido em SampleEvents e retorna a recomendacao gerada.")
    @PostMapping("/orders/sample")
    public String recommendForSampleOrder() {
        return process(SampleEvents.sampleOrder());
    }

    @Operation(summary = "Indexa um pedido e gera recomendacao",
            description = "Indexa o pedido informado como historico do cliente e retorna a recomendacao gerada "
                    + "via RAG (retrieval + augmentation + generation).")
    @PostMapping("/orders")
    public String recommend(@Valid @RequestBody OrderRequest orderRequest) {
        return process(orderRequest.toDomain());
    }

    private String process(Order order) {
        orderIndexingService.index(order);
        return recommendationService.recommendFor(order);
    }
}