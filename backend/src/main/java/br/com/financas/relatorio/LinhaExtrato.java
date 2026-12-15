package br.com.financas.relatorio;

import br.com.financas.dominio.TipoMovimentacao;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LinhaExtrato(LocalDate data, TipoMovimentacao tipo, String categoria, String descricao, BigDecimal valor) {}
