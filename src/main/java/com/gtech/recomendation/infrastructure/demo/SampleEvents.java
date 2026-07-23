package com.gtech.recomendation.infrastructure.demo;

import com.gtech.recomendation.domain.model.Item;
import com.gtech.recomendation.domain.model.ItemType;
import com.gtech.recomendation.domain.model.Order;

import java.util.List;
import java.util.UUID;

/**
 * Dados de exemplo para demonstrar que o motor de recomendacao funciona
 * para qualquer tipo de item: produtos fisicos, assinaturas digitais (sem
 * localizacao) e servicos presenciais (com localizacao) - misturados no
 * mesmo catalogo.
 */
public final class SampleEvents {

    private static final UUID SAMPLE_CUSTOMER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID SAMPLE_ORDER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private SampleEvents() {
    }

    public static List<Item> catalog() {
        return List.of(
                // ===== PRODUTOS FISICOS (sem localizacao) =====
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000001"),
                        "Fone de Ouvido Bluetooth com Cancelamento de Ruido",
                        "Fone over-ear com cancelamento ativo de ruido, 30h de bateria e microfone para chamadas.",
                        ItemType.PRODUCT,
                        "Eletronicos",
                        499.90, "BRL",
                        List.of("audio", "bluetooth", "cancelamento-ruido"),
                        null),
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000002"),
                        "Smartwatch com Monitor de Frequencia Cardiaca",
                        "Relogio inteligente com GPS, monitor de sono e resistencia a agua para treinos.",
                        ItemType.PRODUCT,
                        "Eletronicos",
                        899.00, "BRL",
                        List.of("wearable", "fitness", "gps"),
                        null),
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000003"),
                        "Teclado Mecanico Compacto 65%",
                        "Teclado mecanico hot-swap com switches lineares, ideal para produtividade e programacao.",
                        ItemType.PRODUCT,
                        "Eletronicos",
                        650.00, "BRL",
                        List.of("teclado", "mecanico", "produtividade"),
                        null),

                // ===== ASSINATURAS DIGITAIS (sem localizacao) =====
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000004"),
                        "Assinatura Anual de Curso Online de Arquitetura de Software",
                        "Acesso ilimitado a trilhas de arquitetura, microsservicos e mensageria com certificado.",
                        ItemType.SERVICE,
                        "Educacao Online",
                        720.00, "BRL",
                        List.of("curso", "arquitetura", "assinatura"),
                        null),
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000005"),
                        "Plano de Armazenamento em Nuvem 2TB",
                        "Backup automatico e sincronizacao de arquivos entre dispositivos com criptografia.",
                        ItemType.SERVICE,
                        "Software",
                        29.90, "BRL",
                        List.of("nuvem", "backup", "assinatura"),
                        null),

                // ===== SERVICOS PRESENCIAIS (com localizacao) =====
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000006"),
                        "Manutencao Preventiva de Ar-Condicionado",
                        "Limpeza completa, verificacao de gas e checagem eletrica por tecnico certificado.",
                        ItemType.SERVICE,
                        "Servicos Domesticos",
                        220.00, "BRL",
                        List.of("manutencao", "ar-condicionado", "domiciliar"),
                        "Fortaleza, CE"),
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000007"),
                        "Instalacao de Rede Wi-Fi Mesh Residencial",
                        "Configuracao de rede mesh para eliminar pontos cegos de sinal em toda a residencia.",
                        ItemType.SERVICE,
                        "Servicos Domesticos",
                        350.00, "BRL",
                        List.of("wifi", "rede", "domiciliar"),
                        "Fortaleza, CE"),
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000008"),
                        "Consultoria Presencial de Organizacao de Home Office",
                        "Visita tecnica para otimizar ergonomia, cabeamento e iluminacao do espaco de trabalho.",
                        ItemType.SERVICE,
                        "Servicos Domesticos",
                        180.00, "BRL",
                        List.of("home-office", "ergonomia", "consultoria"),
                        "Fortaleza, CE"),
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000009"),
                        "Limpeza Tecnica de Notebooks e Desktops",
                        "Remocao de poeira, troca de pasta termica e diagnostico de performance no local.",
                        ItemType.SERVICE,
                        "Servicos Domesticos",
                        150.00, "BRL",
                        List.of("limpeza", "hardware", "domiciliar"),
                        "Fortaleza, CE"),

                // ===== OUTRA REGIAO (para validar filtragem por localizacao) =====
                new Item(
                        UUID.fromString("00000000-0000-0000-0000-000000000010"),
                        "Instalacao de Cameras de Seguranca Residencial",
                        "Projeto e instalacao de sistema de cameras IP com acesso remoto via aplicativo.",
                        ItemType.SERVICE,
                        "Servicos Domesticos",
                        980.00, "BRL",
                        List.of("seguranca", "cameras", "domiciliar"),
                        "Sao Paulo, SP"));
    }

    /**
     * Evento de exemplo: o cliente contratou um servico de manutencao de
     * ar-condicionado em Fortaleza. O motor deve inferir o perfil (servicos
     * domesticos na mesma regiao) e ignorar os produtos/assinaturas sem
     * localizacao, alem do item de Sao Paulo.
     */
    public static Order sampleOrder() {
        return new Order(
                SAMPLE_ORDER_ID,
                SAMPLE_CUSTOMER_ID,
                "Manutencao Preventiva de Ar-Condicionado",
                "Servicos Domesticos",
                "Fortaleza, CE");
    }
}
