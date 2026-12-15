package br.com.financas.recorrencia;

import br.com.financas.categoria.Categoria;
import br.com.financas.dominio.Frequencia;
import br.com.financas.dominio.GeradorOcorrencias;
import br.com.financas.dominio.TipoMovimentacao;
import br.com.financas.usuario.Usuario;
import jakarta.persistence.Column;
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
import java.util.List;

@Entity
public class Recorrencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
    @Enumerated(EnumType.STRING)
    private TipoMovimentacao tipo;
    private String descricao;
    private BigDecimal valor;
    @Enumerated(EnumType.STRING)
    private Frequencia frequencia;
    private LocalDate inicio;
    private LocalDate fim;
    private boolean ativa;
    @Column(name = "gerada_ate")
    private LocalDate geradaAte;

    protected Recorrencia() {}

    public Recorrencia(Usuario usuario, Categoria categoria, String descricao, BigDecimal valor,
                       Frequencia frequencia, LocalDate inicio, LocalDate fim) {
        this.usuario = usuario;
        this.tipo = categoria.getTipo();
        this.frequencia = frequencia;
        this.inicio = inicio;
        this.ativa = true;
        this.geradaAte = inicio.minusDays(1);
        alterar(categoria, descricao, valor, fim);
    }

    /** Vale daqui para frente: os lançamentos já criados não mudam. */
    public final void alterar(Categoria categoria, String descricao, BigDecimal valor, LocalDate fim) {
        this.categoria = categoria;
        this.descricao = descricao;
        this.valor = valor;
        this.fim = fim;
    }

    public void pausar() { ativa = false; }

    /** Retomar não cria os lançamentos do tempo em que ficou pausada. */
    public void retomar(LocalDate hoje) {
        if (ativa) return;
        ativa = true;
        if (geradaAte.isBefore(hoje.minusDays(1))) geradaAte = hoje.minusDays(1);
    }

    /**
     * Devolve os vencimentos ainda não lançados até hoje e avança o marcador. O marcador é o que torna a
     * rotina repetível: rodar duas vezes não duplica, e um lançamento apagado pela pessoa não volta.
     */
    public List<LocalDate> consumirVencimentos(LocalDate hoje) {
        if (!ativa || !hoje.isAfter(geradaAte)) return List.of();
        List<LocalDate> datas = previstas(geradaAte.plusDays(1), hoje);
        geradaAte = hoje;
        return datas;
    }

    /** Vencimentos em [de, ate] que ainda não viraram movimentação. */
    public List<LocalDate> previstas(LocalDate de, LocalDate ate) {
        if (!ativa) return List.of();
        LocalDate aPartirDe = de.isAfter(geradaAte) ? de : geradaAte.plusDays(1);
        return GeradorOcorrencias.entre(inicio, fim, frequencia, aPartirDe, ate);
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Categoria getCategoria() { return categoria; }
    public TipoMovimentacao getTipo() { return tipo; }
    public String getDescricao() { return descricao; }
    public BigDecimal getValor() { return valor; }
    public Frequencia getFrequencia() { return frequencia; }
    public LocalDate getInicio() { return inicio; }
    public LocalDate getFim() { return fim; }
    public boolean isAtiva() { return ativa; }
}
