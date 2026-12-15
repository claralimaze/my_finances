package br.com.financas.recorrencia;

import br.com.financas.movimentacao.Movimentacao;
import br.com.financas.movimentacao.MovimentacaoRepository;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Transforma vencimentos em movimentações. */
@Service
public class LancadorRecorrencias {
    private final RecorrenciaRepository recorrencias;
    private final MovimentacaoRepository movimentacoes;
    private final Clock relogio;

    public LancadorRecorrencias(RecorrenciaRepository recorrencias, MovimentacaoRepository movimentacoes, Clock relogio) {
        this.recorrencias = recorrencias;
        this.movimentacoes = movimentacoes;
        this.relogio = relogio;
    }

    @Transactional
    public void lancar(Long id) {
        recorrencias.buscarTravando(id).ifPresent(this::lancar);
    }

    @Transactional
    public void lancar(Recorrencia r) {
        movimentacoes.saveAll(r.consumirVencimentos(LocalDate.now(relogio)).stream()
                .map(data -> new Movimentacao(r.getUsuario(), r.getCategoria(), r, r.getDescricao(), r.getValor(), data))
                .toList());
    }
}
