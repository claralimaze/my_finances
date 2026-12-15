package br.com.financas.categoria;

import static br.com.financas.dominio.TipoMovimentacao.DESPESA;
import static br.com.financas.dominio.TipoMovimentacao.RECEITA;

import br.com.financas.categoria.CategoriaController.CategoriaRequest;
import br.com.financas.categoria.CategoriaController.CategoriaResponse;
import br.com.financas.config.UsuarioLogado;
import br.com.financas.dominio.TipoMovimentacao;
import br.com.financas.erro.RegraNegocioException;
import br.com.financas.usuario.Usuario;
import br.com.financas.usuario.UsuarioRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {
    private final CategoriaRepository categorias;
    private final UsuarioRepository usuarios;
    private final UsuarioLogado logado;

    public CategoriaService(CategoriaRepository categorias, UsuarioRepository usuarios, UsuarioLogado logado) {
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.logado = logado;
    }

    @Transactional
    public void criarPadroes(Usuario usuario) {
        categorias.saveAll(List.of(
                new Categoria(usuario, "Moradia", DESPESA, "#257de0"),
                new Categoria(usuario, "Alimentação", DESPESA, "#f47230"),
                new Categoria(usuario, "Transporte", DESPESA, "#00b894"),
                new Categoria(usuario, "Saúde", DESPESA, "#f2a600"),
                new Categoria(usuario, "Lazer", DESPESA, "#ee7fac"),
                new Categoria(usuario, "Educação", DESPESA, "#008a17"),
                new Categoria(usuario, "Salário", RECEITA, "#257de0"),
                new Categoria(usuario, "Outras receitas", RECEITA, "#00b894")));
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categorias.findByUsuarioIdOrderByTipoAscNomeAsc(logado.id()).stream()
                .map(CategoriaResponse::de).toList();
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest dados) {
        String nome = dados.nome().strip();
        exigirNomeLivre(dados.tipo(), nome, null);
        Usuario usuario = usuarios.getReferenceById(logado.id());
        return CategoriaResponse.de(categorias.save(new Categoria(usuario, nome, dados.tipo(), dados.cor())));
    }

    @Transactional
    public CategoriaResponse alterar(Long id, CategoriaRequest dados) {
        Categoria categoria = buscar(id);
        if (categoria.getTipo() != dados.tipo()) {
            throw RegraNegocioException.invalido("O tipo da categoria não pode mudar. Crie outra categoria.");
        }
        String nome = dados.nome().strip();
        exigirNomeLivre(dados.tipo(), nome, id);
        categoria.alterar(nome, dados.cor());
        return CategoriaResponse.de(categoria);
    }

    /** Categoria em uso é arquivada, para os relatórios antigos continuarem corretos. */
    @Transactional
    public void remover(Long id) {
        Categoria categoria = buscar(id);
        if (categorias.estaEmUso(id)) categoria.arquivar();
        else categorias.delete(categoria);
    }

    @Transactional
    public CategoriaResponse restaurar(Long id) {
        Categoria categoria = buscar(id);
        categoria.restaurar();
        return CategoriaResponse.de(categoria);
    }

    public Categoria buscar(Long id) {
        return categorias.findByIdAndUsuarioId(id, logado.id())
                .orElseThrow(() -> RegraNegocioException.naoEncontrado("Categoria não encontrada."));
    }

    /** Valida o uso em um lançamento. Manter a categoria que já estava lá vale mesmo se ela foi arquivada. */
    public Categoria buscarParaUso(Long id, TipoMovimentacao tipo, Long categoriaAtualId) {
        Categoria categoria = buscar(id);
        if (categoria.getTipo() != tipo) {
            throw RegraNegocioException.invalido("A categoria \"" + categoria.getNome() + "\" é de outro tipo.");
        }
        if (categoria.isArquivada() && !Objects.equals(id, categoriaAtualId)) {
            throw RegraNegocioException.invalido("A categoria \"" + categoria.getNome() + "\" está arquivada.");
        }
        return categoria;
    }

    private void exigirNomeLivre(TipoMovimentacao tipo, String nome, Long idIgnorado) {
        categorias.findByUsuarioIdAndTipoAndNomeIgnoreCase(logado.id(), tipo, nome)
                .filter(c -> !c.getId().equals(idIgnorado))
                .ifPresent(c -> {
                    throw RegraNegocioException.conflito(c.isArquivada()
                            ? "Já existe uma categoria arquivada com este nome. Restaure-a para usar de novo."
                            : "Já existe uma categoria com este nome.");
                });
    }
}
