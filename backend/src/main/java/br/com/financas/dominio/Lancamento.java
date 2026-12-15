package br.com.financas.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Visão mínima de uma movimentação, só com o que os cálculos precisam. */
public record Lancamento(LocalDate data, TipoMovimentacao tipo, Long categoriaId, String categoria,
                         String cor, BigDecimal valor) {}
