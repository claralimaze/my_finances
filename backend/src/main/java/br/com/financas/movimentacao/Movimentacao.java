package br.com.financas.movimentacao;

import br.com.financas.categoria.Categoria;
import br.com.financas.dominio.TipoMovimentacao;
import br.com.financas.recorrencia.Recorrencia;
import br.com.financas.usuario.Usuario;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Movimentacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
    /** Preenchida quando o lançamento nasceu de uma recorrência. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorrencia_id")
    private Recorrencia recorrencia;
    @Enumerated(EnumType.STRING)
    private TipoMovimentacao tipo;
    private String descricao;
    private BigDecimal valor;
    private LocalDate data;

    protected Movimentacao() {}

    public Movimentacao(Usuario usuario, Categoria categoria, Recorrencia recorrencia, String descricao,
                        BigDecimal valor, LocalDate data) {
        this.usuario = usuario;
        this.recorrencia = recorrencia;
        alterar(categoria, descricao, valor, data);
    }

    /** O tipo vem da categoria, então os dois nunca divergem. */
    public final void alterar(Categoria categoria, String descricao, BigDecimal valor, LocalDate data) {
        this.categoria = categoria;
        this.tipo = categoria.getTipo();
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
    }

    public Long getId() { return id; }
    public Categoria getCategoria() { return categoria; }
    public Recorrencia getRecorrencia() { return recorrencia; }
    public TipoMovimentacao getTipo() { return tipo; }
    public String getDescricao() { return descricao; }
    public BigDecimal getValor() { return valor; }
    public LocalDate getData() { return data; }
}
