package br.com.financas.relatorio;

import java.time.YearMonth;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios/mensal")
public class RelatorioController {
    private final RelatorioService service;

    public RelatorioController(RelatorioService service) { this.service = service; }

    @GetMapping
    public RelatorioMensal mensal(@RequestParam YearMonth mes) { return service.gerar(mes); }

    @GetMapping("/csv")
    public ResponseEntity<byte[]> csv(@RequestParam YearMonth mes) {
        return arquivo(ExportadorCsv.exportar(service.extrato(mes)), "text/csv;charset=UTF-8", mes + ".csv");
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> pdf(@RequestParam YearMonth mes) {
        return arquivo(ExportadorPdf.exportar(service.gerar(mes), service.extrato(mes)), "application/pdf", mes + ".pdf");
    }

    private static ResponseEntity<byte[]> arquivo(byte[] conteudo, String tipo, String sufixo) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(tipo))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("relatorio-" + sufixo).build().toString())
                .body(conteudo);
    }
}
