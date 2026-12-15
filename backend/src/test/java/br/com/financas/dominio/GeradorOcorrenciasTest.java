package br.com.financas.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class GeradorOcorrenciasTest {

    private static LocalDate d(String data) { return LocalDate.parse(data); }

    @Test
    void dia31SeAjustaAoMesCurtoEVoltaAoDia31() {
        assertEquals(List.of(d("2027-01-31"), d("2027-02-28"), d("2027-03-31"), d("2027-04-30")),
                GeradorOcorrencias.entre(d("2027-01-31"), null, Frequencia.MENSAL, d("2027-01-01"), d("2027-04-30")));
    }

    @Test
    void semanalRespeitaAJanela() {
        assertEquals(List.of(d("2026-12-08"), d("2026-12-15")),
                GeradorOcorrencias.entre(d("2026-12-01"), null, Frequencia.SEMANAL, d("2026-12-02"), d("2026-12-15")));
    }

    @Test
    void anualEm29DeFevereiro() {
        assertEquals(List.of(d("2028-02-29"), d("2029-02-28")),
                GeradorOcorrencias.entre(d("2028-02-29"), null, Frequencia.ANUAL, d("2028-01-01"), d("2029-12-31")));
    }

    @Test
    void dataFinalEhInclusiva() {
        assertEquals(List.of(d("2026-11-10"), d("2026-12-10")),
                GeradorOcorrencias.entre(d("2026-11-10"), d("2026-12-10"), Frequencia.MENSAL, d("2026-11-01"), d("2027-06-30")));
    }

    @Test
    void nadaAntesDoInicio() {
        assertEquals(List.of(), GeradorOcorrencias.entre(d("2027-01-10"), null, Frequencia.MENSAL, d("2026-01-01"), d("2026-12-31")));
    }
}
