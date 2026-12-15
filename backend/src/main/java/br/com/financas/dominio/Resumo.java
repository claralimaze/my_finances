package br.com.financas.dominio;

import java.math.BigDecimal;

/** taxaPoupanca: quanto da receita sobrou, em %. Nula quando não houve receita. */
public record Resumo(BigDecimal receitas, BigDecimal despesas, BigDecimal saldo, BigDecimal taxaPoupanca) {}
