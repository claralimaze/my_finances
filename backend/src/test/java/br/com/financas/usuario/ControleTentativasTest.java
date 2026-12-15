package br.com.financas.usuario;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class ControleTentativasTest {
    private Instant agora = Instant.parse("2026-12-15T12:00:00Z");
    private final ControleTentativas controle = new ControleTentativas(new Clock() {
        @Override public Instant instant() { return agora; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zona) { return this; }
    });

    private void errar(int vezes) {
        for (int i = 0; i < vezes; i++) controle.registrarFalha("ana@teste.com");
    }

    @Test
    void bloqueiaNaQuintaFalhaSoOEmailAtingido() {
        errar(4);
        assertFalse(controle.bloqueado("ana@teste.com"));
        errar(1);
        assertTrue(controle.bloqueado("ana@teste.com"));
        assertFalse(controle.bloqueado("bia@teste.com"));
    }

    @Test
    void liberaDepoisDe15MinutosEContaDoZero() {
        errar(5);
        agora = agora.plus(Duration.ofMinutes(10));
        errar(1); // não estende o bloqueio
        agora = agora.plus(Duration.ofMinutes(5));
        assertFalse(controle.bloqueado("ana@teste.com"));
        errar(1);
        assertFalse(controle.bloqueado("ana@teste.com"));
    }

    @Test
    void acertarASenhaZeraAContagem() {
        errar(4);
        controle.limpar("ana@teste.com");
        errar(4);
        assertFalse(controle.bloqueado("ana@teste.com"));
    }
}
