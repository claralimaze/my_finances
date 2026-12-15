package br.com.financas.dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class GeradorOcorrencias {

    private GeradorOcorrencias() {}

    /** Datas de vencimento dentro de [de, ate], respeitando início e fim (fim nulo = sem término). */
    public static List<LocalDate> entre(LocalDate inicio, LocalDate fim, Frequencia frequencia,
                                        LocalDate de, LocalDate ate) {
        LocalDate limite = fim != null && fim.isBefore(ate) ? fim : ate;
        List<LocalDate> datas = new ArrayList<>();
        for (long n = 0; ; n++) {
            LocalDate data = frequencia.ocorrencia(inicio, n);
            if (data.isAfter(limite)) return datas;
            if (!data.isBefore(de)) datas.add(data);
        }
    }
}
