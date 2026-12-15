package br.com.financas.usuario;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Bloqueia o login de um e-mail por 15 minutos depois de 5 senhas erradas. Fica na memória: basta para um
 * servidor só, e reiniciar zera a contagem. Com vários servidores, isto iria para o banco ou para o Redis.
 */
@Component
public class ControleTentativas {
    static final int LIMITE = 5;
    static final Duration JANELA = Duration.ofMinutes(15);
    private static final int MAXIMO_DE_EMAILS = 10_000;

    private record Falhas(int quantidade, Instant ultima) {}

    private final Clock relogio;
    /** Descarta o registro mais antigo ao encher, para um ataque com muitos e-mails não esgotar a memória. */
    private final Map<String, Falhas> falhas = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Falhas> maisAntiga) {
            return size() > MAXIMO_DE_EMAILS;
        }
    };

    public ControleTentativas(Clock relogio) { this.relogio = relogio; }

    public synchronized boolean bloqueado(String email) {
        Falhas f = falhas.get(email);
        if (f == null) return false;
        if (!relogio.instant().isBefore(f.ultima().plus(JANELA))) {
            falhas.remove(email);
            return false;
        }
        return f.quantidade() >= LIMITE;
    }

    public synchronized void registrarFalha(String email) {
        Falhas f = bloqueado(email) ? null : falhas.remove(email);
        if (f == null && falhas.containsKey(email)) return; // já bloqueado: não estende o castigo
        falhas.put(email, new Falhas(f == null ? 1 : f.quantidade() + 1, relogio.instant()));
    }

    public synchronized void limpar(String email) { falhas.remove(email); }
}
