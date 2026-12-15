package br.com.financas.dominio;

import java.math.BigDecimal;
import java.time.YearMonth;

public record PontoMensal(YearMonth mes, BigDecimal receitas, BigDecimal despesas, BigDecimal saldo) {}
