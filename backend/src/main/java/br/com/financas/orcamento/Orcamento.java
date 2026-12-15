package br.com.financas.orcamento;

import br.com.financas.categoria.Categoria;
import br.com.financas.usuario.Usuario;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Entity
public class Orcamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    /** Nula no orçamento geral do mês. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
    /** Sempre o primeiro dia do mês. */
    private LocalDate mes;
    private BigDecimal limite;

    protected Orcamento() {}

    public Orcamento(Usuario usuario, Categoria categoria, YearMonth mes, BigDecimal limite) {
        this.usuario = usuario;
        this.categoria = categoria;
        this.mes = mes.atDay(1);
        this.limite = limite;
    }

    public void setLimite(BigDecimal limite) { this.limite = limite; }

    public Long getId() { return id; }
    public Categoria getCategoria() { return categoria; }
    public Long getCategoriaId() { return categoria == null ? null : categoria.getId(); }
    public BigDecimal getLimite() { return limite; }
}
