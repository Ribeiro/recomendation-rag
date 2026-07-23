package com.gtech.recomendation.infrastructure.web;

import com.gtech.recomendation.application.service.ItemIndexingService;
import com.gtech.recomendation.application.service.OrderIndexingService;
import com.gtech.recomendation.application.service.RecommendationService;
import com.gtech.recomendation.infrastructure.demo.SampleEvents;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecommendationController.class)
class RecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ItemIndexingService itemIndexingService;
    @MockitoBean
    private OrderIndexingService orderIndexingService;
    @MockitoBean
    private RecommendationService recommendationService;

    @Test
    void indexCatalogIndexesAllSampleItems() throws Exception {
        mockMvc.perform(post("/demo/index-catalog"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("items into the vector store")));

        then(itemIndexingService).should(times(SampleEvents.catalog().size())).index(any());
    }

    @Test
    void recommendForSampleOrderIndexesOrderAndReturnsGeneratedRecommendation() throws Exception {
        given(recommendationService.recommendFor(any())).willReturn("Recomendacao de teste");

        mockMvc.perform(post("/demo/orders/sample"))
                .andExpect(status().isOk())
                .andExpect(content().string("Recomendacao de teste"));

        then(orderIndexingService).should().index(any());
    }

    @Test
    void indexItemReturnsConfirmationMessage() throws Exception {
        String body = """
                {
                  "itemId": "00000000-0000-0000-0000-000000000099",
                  "name": "Item via API",
                  "description": "Descricao de teste",
                  "type": "PRODUCT",
                  "category": "Categoria Teste",
                  "price": 10.0,
                  "currency": "BRL",
                  "tags": ["teste"],
                  "location": null
                }
                """;

        mockMvc.perform(post("/demo/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string("Indexed item 'Item via API'."));

        then(itemIndexingService).should().index(any());
    }

    @Test
    void recommendIndexesOrderAndReturnsGeneratedRecommendation() throws Exception {
        given(recommendationService.recommendFor(any())).willReturn("Outra recomendacao");
        String body = """
                {
                  "orderId": "00000000-0000-0000-0000-000000000088",
                  "customerId": "00000000-0000-0000-0000-000000000077",
                  "itemName": "Item Pedido",
                  "itemCategory": "Categoria Pedido",
                  "itemLocation": "Fortaleza, CE"
                }
                """;

        mockMvc.perform(post("/demo/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string("Outra recomendacao"));

        then(orderIndexingService).should().index(any());
    }

    @Test
    void indexItemRejectsBlankNameAndOversizedDescription() throws Exception {
        String oversizedDescription = "x".repeat(2001);
        String body = """
                {
                  "itemId": "00000000-0000-0000-0000-000000000099",
                  "name": "",
                  "description": "%s",
                  "type": "PRODUCT",
                  "category": "Categoria Teste",
                  "price": 10.0,
                  "currency": "BRL",
                  "tags": ["teste"],
                  "location": null
                }
                """.formatted(oversizedDescription);

        mockMvc.perform(post("/demo/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("name")))
                .andExpect(content().string(containsString("description")));

        then(itemIndexingService).should(never()).index(any());
    }

    @Test
    void indexItemRejectsNonPositivePrice() throws Exception {
        String body = """
                {
                  "itemId": "00000000-0000-0000-0000-000000000099",
                  "name": "Item Teste",
                  "description": "Descricao valida",
                  "type": "PRODUCT",
                  "category": "Categoria Teste",
                  "price": 0,
                  "currency": "BRL",
                  "tags": ["teste"],
                  "location": null
                }
                """;

        mockMvc.perform(post("/demo/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("price")));

        then(itemIndexingService).should(never()).index(any());
    }

    @Test
    void recommendRejectsMissingOrderId() throws Exception {
        String body = """
                {
                  "customerId": "00000000-0000-0000-0000-000000000077",
                  "itemName": "Item Pedido",
                  "itemCategory": "Categoria Pedido",
                  "itemLocation": "Fortaleza, CE"
                }
                """;

        mockMvc.perform(post("/demo/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("orderId")));

        then(orderIndexingService).should(never()).index(any());
    }
}