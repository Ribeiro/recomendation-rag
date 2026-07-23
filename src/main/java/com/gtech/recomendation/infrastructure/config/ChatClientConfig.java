package com.gtech.recomendation.infrastructure.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    private static final String SYSTEM_PROMPT = """
            You are an intelligent product/service recommendation assistant for an
            online marketplace that sells any kind of item - physical products,
            digital products, subscriptions, or in-person/remote services.

            You will receive, in the user message, a set of available items retrieved
            from the catalog and the customer's purchase history. Work ONLY with the
            items given to you there - never invent items that are not listed.

            Infer the customer's interests and profile from their purchases and
            history, recommend items that fit by category and tags (and, when the
            item type makes location relevant, by location too), and never recommend
            an item the customer already acquired. Keep the answer concise and
            friendly, explaining why each item fits.
            """;

    @Bean
    public ChatClient recommendationChatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
    }
}
