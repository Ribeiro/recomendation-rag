# recomendation-rag

Motor de recomendacao (RAG) **generico** para produtos ou servicos, baseado em
Spring AI + pgvector. Generalizado a partir de um PoC que so recomendava
passeios turisticos (tours): agora qualquer catalogo — produtos fisicos,
assinaturas digitais ou servicos presenciais — pode ser indexado e usado
como base de recomendacao.

## Arquitetura

Organizado em Onion Architecture:

```
domain/          -> Item, Order, ItemType (records puros, zero dependencia de framework)
domain/port/      -> RecommendationRepository (porta usada pela camada de aplicacao)
application/      -> RecommendationService, ItemIndexingService, OrderIndexingService (casos de uso)
infrastructure/    -> ChatClientConfig, PgVectorRecommendationRepository, controller REST, DTOs de entrada, dados de exemplo
```

A camada de dominio e de aplicacao nao conhecem `Document` nem nenhum tipo do
Spring AI especifico de vector store — apenas a classe
`PgVectorRecommendationRepository` (infraestrutura) faz essa ponte.

## Fluxo RAG

1. **Retrieval**: dado um pedido (`Order`), busca no pgvector os itens do
   catalogo mais similares e o historico de compras do cliente.
2. **Augmentation**: monta um prompt com esse contexto recuperado.
3. **Generation**: o `ChatClient` (Spring AI) gera a recomendacao, restrita
   apenas aos itens recuperados.

O campo `location` em `Item`/`Order` e **opcional**: quando presente, o
prompt orienta o modelo a priorizar itens da mesma regiao; quando ausente,
essa restricao e ignorada — permitindo que produtos de e-commerce comuns e
servicos presenciais convivam no mesmo catalogo.

## Trocando de provedor de LLM/embeddings

O codigo depende apenas das abstracoes do Spring AI (`ChatClient`,
`EmbeddingModel`, `VectorStore`) — nenhuma classe referencia tipos
especificos do Google GenAI. Para trocar de provedor:

1. Troque a dependencia no `pom.xml` (ex: `spring-ai-starter-model-google-genai`
   por `spring-ai-starter-model-openai`).
2. Troque o bloco `spring.ai.<provider>` no `application.yml` pelas
   propriedades do novo provedor.

Nenhuma classe Java precisa ser alterada.

## Subindo com Docker Compose

```bash
cp .env.example .env
# edite o .env e preencha GOOGLE_GENAI_API_KEY (e troque a senha do Postgres)

docker compose up --build
```

Isso sobe:
- `postgres`: imagem `pgvector/pgvector:pg16` com a extensao pgvector pronta, dados persistidos em volume.
- `app`: a aplicacao Spring Boot, na porta `8080`, conectando ao Postgres do compose.

## Testando o fluxo de demonstracao

Com a stack no ar:

```bash
# 1. Indexa o catalogo de exemplo (produtos, assinaturas e servicos)
curl -X POST http://localhost:8080/demo/index-catalog

# 2. Gera uma recomendacao a partir de um pedido de exemplo
curl -X POST http://localhost:8080/demo/orders/sample
```

Endpoints de uso geral (fora do fluxo de demo):

- `POST /demo/items` — indexa um item customizado (`ItemRequest`)
- `POST /demo/orders` — indexa um pedido e retorna a recomendacao (`OrderRequest`)

## Documentacao de API (Swagger)

Com a aplicacao no ar:

- Swagger UI: http://localhost:8080/swagger-ui.html
- Spec OpenAPI (JSON): http://localhost:8080/v3/api-docs

## Validacao de entrada

`ItemRequest` e `OrderRequest` tem constraints de Bean Validation (`@NotBlank`, `@Size`, `@Positive`)
para impedir que um item com texto desproporcional (ex: uma `description` gigante) seja indexado -
isso viraria embedding e entraria no prompt do LLM junto com os demais itens recuperados, inflando
memoria e podendo estourar o contexto do modelo. Uma requisicao invalida retorna `422 Unprocessable Content`
com um mapa `campo -> mensagem` (via `GlobalExceptionHandler`), em vez do `500` generico.

## Testes

```bash
./mvnw test      # so unitarios (surefire) - nao precisa de Docker
./mvnw verify    # unitarios + integracao (failsafe) - precisa de Docker
```

- **Unitarios** (`*Test`, rodam com `./mvnw test`): `RecommendationServiceTest`, `ItemIndexingServiceTest`,
  `OrderIndexingServiceTest`, `PgVectorRecommendationRepositoryTest` (com `ChatClient`/`VectorStore`
  mockados via Mockito) e `RecommendationControllerTest` (`@WebMvcTest`, camada web isolada).
- **Integracao** (`*IT`, rodam com `./mvnw verify` via maven-failsafe-plugin):
  - `PgVectorRecommendationRepositoryIT` sobe um Postgres real com pgvector via Testcontainers
    (`pgvector/pgvector:pg16`) e valida persistencia + filtragem por tipo/`customerId` contra o banco
    de verdade.
  - `RecomendationApplicationIT` valida que o contexto Spring completo sobe corretamente.
  - Ambas usam o `EmbeddingModel` do Google GenAI substituido por um dublê local
    (`FixedDimensionEmbeddingModel`, em `src/test/java/.../support`), evitando chamadas de rede/API
    key real - por isso cobrem retrieval/indexacao/bootstrap do contexto, nao a etapa de geracao (LLM).
- Requer Docker disponivel na maquina/CI para rodar as ITs (Testcontainers sobe o container
  automaticamente). Como o surefire (fase `test`) so pega `*Test`/`*Tests`/`*TestCase` e o failsafe
  (fase `verify`) so pega `*IT`/`*ITCase`, `./mvnw test` nunca precisa de Docker.

## Rodando localmente sem Docker

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/recomendation
export SPRING_DATASOURCE_USERNAME=recomendation
export SPRING_DATASOURCE_PASSWORD=recomendation
export GOOGLE_GENAI_API_KEY=sua-api-key

./mvnw spring-boot:run
```

(requer um Postgres com a extensao `pgvector` instalada e acessivel na URL acima)