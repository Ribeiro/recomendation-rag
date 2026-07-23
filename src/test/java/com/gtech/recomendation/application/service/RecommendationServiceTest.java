package com.gtech.recomendation.application.service;

import com.gtech.recomendation.domain.model.Order;
import com.gtech.recomendation.domain.port.RecommendationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    private static final int TOP_K = 4;

    @Mock
    private ChatClient chatClient;
    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;
    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;
    @Mock
    private RecommendationRepository recommendationRepository;

    private RecommendationService recommendationService;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        recommendationService = new RecommendationService(chatClient, recommendationRepository);
    }

    @Test
    void recommendsUsingRetrievedContextAndReturnsGeneratedContent() {
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID(),
                "Item Teste", "Categoria Teste", "Fortaleza, CE");

        given(recommendationRepository.findSimilarItems(anyString(), eq(TOP_K)))
                .willReturn(List.of("Item A disponivel", "Item B disponivel"));
        given(recommendationRepository.findCustomerHistory(eq(order.customerId()), anyString(), eq(TOP_K)))
                .willReturn(List.of("Item anterior do cliente"));

        given(chatClient.prompt()).willReturn(requestSpec);
        given(requestSpec.user(anyString())).willReturn(requestSpec);
        given(requestSpec.call()).willReturn(callResponseSpec);
        given(callResponseSpec.content()).willReturn("Recomendacao gerada");

        String result = recommendationService.recommendFor(order);

        assertThat(result).isEqualTo("Recomendacao gerada");

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        then(requestSpec).should().user(promptCaptor.capture());
        String prompt = promptCaptor.getValue();

        assertThat(prompt)
                .contains("Item Teste")
                .contains("Categoria Teste")
                .contains("Fortaleza, CE")
                .contains("Item A disponivel")
                .contains("Item B disponivel")
                .contains("Item anterior do cliente");
    }

    @Test
    void reportsNoPreviousPurchasesWhenHistoryIsEmpty() {
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID(), "Item Novo", null, null);

        given(recommendationRepository.findSimilarItems(anyString(), eq(TOP_K))).willReturn(List.of());
        given(recommendationRepository.findCustomerHistory(any(), anyString(), eq(TOP_K))).willReturn(List.of());
        given(chatClient.prompt()).willReturn(requestSpec);
        given(requestSpec.user(anyString())).willReturn(requestSpec);
        given(requestSpec.call()).willReturn(callResponseSpec);
        given(callResponseSpec.content()).willReturn("ok");

        recommendationService.recommendFor(order);

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        then(requestSpec).should().user(promptCaptor.capture());

        assertThat(promptCaptor.getValue()).contains("No previous purchases.");
    }

    @Test
    void ignoresLocationGuidanceWhenOrderHasNoLocation() {
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID(), "Item Sem Local", "Categoria X", null);

        given(recommendationRepository.findSimilarItems(anyString(), eq(TOP_K))).willReturn(List.of());
        given(recommendationRepository.findCustomerHistory(any(), anyString(), eq(TOP_K))).willReturn(List.of());
        given(chatClient.prompt()).willReturn(requestSpec);
        given(requestSpec.user(anyString())).willReturn(requestSpec);
        given(requestSpec.call()).willReturn(callResponseSpec);
        given(callResponseSpec.content()).willReturn("ok");

        recommendationService.recommendFor(order);

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        then(requestSpec).should().user(promptCaptor.capture());

        assertThat(promptCaptor.getValue())
                .contains("Location is not a relevant attribute")
                .doesNotContain("Prefer items located in the same city/region");
    }

    @Test
    void includesLocationGuidanceWhenOrderHasLocation() {
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID(), "Item Com Local", "Categoria X", "Fortaleza, CE");

        given(recommendationRepository.findSimilarItems(anyString(), eq(TOP_K))).willReturn(List.of());
        given(recommendationRepository.findCustomerHistory(any(), anyString(), eq(TOP_K))).willReturn(List.of());
        given(chatClient.prompt()).willReturn(requestSpec);
        given(requestSpec.user(anyString())).willReturn(requestSpec);
        given(requestSpec.call()).willReturn(callResponseSpec);
        given(callResponseSpec.content()).willReturn("ok");

        recommendationService.recommendFor(order);

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        then(requestSpec).should().user(promptCaptor.capture());

        assertThat(promptCaptor.getValue()).contains("Prefer items located in the same city/region as \"Fortaleza, CE\"");
    }
}
