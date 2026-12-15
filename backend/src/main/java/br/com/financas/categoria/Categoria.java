package br.com.financas.categoria;

import br.com.financas.dominio.TipoMovimentacao;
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

@Entity
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    private String nome;
    @Enumerated(EnumType.STRING)
    private TipoMovimentacao tipo;
    private String cor;
    private boolean arquivada;

    protected Categoria() {}

    public Categoria(Usuario usuario, String nome, TipoMovimentacao tipo, String cor) {
        this.usuario = usuario;
        this.nome = nome;
        this.tipo = tipo;
        this.cor = cor;
    }

    public void alterar(String nome, String cor) {
        this.nome = nome;
        this.cor = cor;
    }

    public void arquivar() { arquivada = true; }
    public void restaurar() { arquivada = false; }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public TipoMovimentacao getTipo() { return tipo; }
    public String getCor() { return cor; }
    public boolean isArquivada() { return arquivada; }
}
