package com.gtech.recomendation.domain.model;

/**
 * Natureza do item ofertado no catalogo. Permite ao motor de recomendacao
 * (e ao prompt enviado ao LLM) tratar produtos fisicos/digitais e servicos
 * de forma diferenciada quando necessario, sem exigir campos especificos
 * de um dominio so (ex: turismo).
 */
public enum ItemType {
    PRODUCT,
    SERVICE
}
