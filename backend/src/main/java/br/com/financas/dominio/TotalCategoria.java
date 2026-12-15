package br.com.financas.dominio;

import java.math.BigDecimal;

public record TotalCategoria(Long categoriaId, String categoria, String cor, BigDecimal total, BigDecimal percentual) {}
