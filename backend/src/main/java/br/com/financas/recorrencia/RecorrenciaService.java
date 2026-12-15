package br.com.financas.recorrencia;

import br.com.financas.categoria.Categoria;
import br.com.financas.categoria.CategoriaService;
import br.com.financas.config.UsuarioLogado;
import br.com.financas.erro.RegraNegocioException;
import br.com.financas.recorrencia.RecorrenciaController.AlteracaoRequest;
import br.com.financas.recorrencia.RecorrenciaController.RecorrenciaRequest;
import br.com.financas.recorrencia.RecorrenciaController.RecorrenciaResponse;
import br.com.financas.usuario.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecorrenciaService {
    private static final int MESES_RETROATIVOS = 24;

    private final RecorrenciaRepository recorrencias;
    private final LancadorRecorrencias lancador;
    private final CategoriaService categorias;
    private final UsuarioRepository usuarios;
    private final UsuarioLogado logado;
    private final Clock relogio;

    public RecorrenciaService(RecorrenciaRepository recorrencias, LancadorRecorrencias lancador,
                              CategoriaService categorias, UsuarioRepository usuarios,
                              UsuarioLogado logado, Clock relogio) {
        this.recorrencias = recorrencias;
        this.lancador = lancador;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.logado = logado;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public List<RecorrenciaResponse> listar() {
        return recorrencias.doUsuario(logado.id()).stream().map(this::responder).toList();
    }

    @Transactional
    public RecorrenciaResponse criar(RecorrenciaRequest dados) {
        if (dados.inicio().isBefore(hoje().minusMonths(MESES_RETROATIVOS))) {
            throw RegraNegocioException.invalido("O início pode ser de até " + MESES_RETROATIVOS + " meses atrás.");
        }
        exigirFimValido(dados.inicio(), dados.fim());
        Categoria categoria = categorias.buscarParaUso(dados.categoriaId(), dados.tipo(), null);
        Recorrencia r = recorrencias.save(new Recorrencia(usuarios.getReferenceById(logado.id()), categoria,
                dados.descricao().strip(), dados.valor(), dados.frequencia(), dados.inicio(), dados.fim()));
        lancador.lancar(r); // já cria o que venceu até hoje
        return responder(r);
    }

    @Transactional
    public RecorrenciaResponse alterar(Long id, AlteracaoRequest dados) {
        Recorrencia r = buscar(id);
        exigirFimValido(r.getInicio(), dados.fim());
        Categoria categoria = categorias.buscarParaUso(dados.categoriaId(), r.getTipo(), r.getCategoria().getId());
        r.alterar(categoria, dados.descricao().strip(), dados.valor(), dados.fim());
        if (dados.ativa()) r.retomar(hoje());
        else r.pausar();
        lancador.lancar(r);
        return responder(r);
    }

    /** As movimentações já lançadas ficam no histórico; o banco só desfaz o vínculo. */
    @Transactional
    public void remover(Long id) {
        recorrencias.delete(buscar(id));
    }

    private Recorrencia buscar(Long id) {
        return recorrencias.findByIdAndUsuarioId(id, logado.id())
                .orElseThrow(() -> RegraNegocioException.naoEncontrado("Recorrência não encontrada."));
    }

    private static void exigirFimValido(LocalDate inicio, LocalDate fim) {
        if (fim != null && fim.isBefore(inicio)) {
            throw RegraNegocioException.invalido("A data final é anterior ao início.");
        }
    }

    private RecorrenciaResponse responder(Recorrencia r) {
        LocalDate hoje = hoje();
        LocalDate de = r.getInicio().isAfter(hoje) ? r.getInicio() : hoje;
        LocalDate proxima = r.previstas(de, de.plusYears(1).plusDays(1)).stream().findFirst().orElse(null);
        return RecorrenciaResponse.de(r, proxima);
    }

    private LocalDate hoje() { return LocalDate.now(relogio); }
}
