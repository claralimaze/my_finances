package br.com.financas.recorrencia;

import java.time.Clock;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Roda de madrugada e ao iniciar, para recuperar os dias em que o servidor ficou desligado. */
@Component
public class RotinaRecorrencias {
    private static final Logger log = LoggerFactory.getLogger(RotinaRecorrencias.class);

    private final RecorrenciaRepository recorrencias;
    private final LancadorRecorrencias lancador;
    private final Clock relogio;

    public RotinaRecorrencias(RecorrenciaRepository recorrencias, LancadorRecorrencias lancador, Clock relogio) {
        this.recorrencias = recorrencias;
        this.lancador = lancador;
        this.relogio = relogio;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "${app.recorrencias.cron}", zone = "${app.fuso-horario}")
    public void executar() {
        for (Long id : recorrencias.idsPendentes(LocalDate.now(relogio))) {
            try {
                lancador.lancar(id); // uma transação por recorrência: a falha de uma não derruba as outras
            } catch (RuntimeException e) {
                log.error("Falha ao lançar a recorrência {}", id, e);
            }
        }
    }
}
