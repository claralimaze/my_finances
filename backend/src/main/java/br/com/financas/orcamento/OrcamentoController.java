package br.com.financas.orcamento;

import br.com.financas.categoria.CategoriaController.CategoriaResponse;
import br.com.financas.dominio.SituacaoOrcamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orcamentos")
public class OrcamentoController {
    /** categoriaId nulo = limite geral do mês. */
    public record OrcamentoRequest(
            @NotNull(message = "Informe o mês") YearMonth mes,
            Long categoriaId,
            @NotNull(message = "Informe o limite") @Positive(message = "O limite deve ser maior que zero")
            @Digits(integer = 12, fraction = 2, message = "Use no máximo 2 casas decimais") BigDecimal limite) {}

    public record OrcamentoResponse(Long id, CategoriaResponse categoria, SituacaoOrcamento situacao) {
        static OrcamentoResponse de(Orcamento o, SituacaoOrcamento situacao) {
            return new OrcamentoResponse(o.getId(),
                    o.getCategoria() == null ? null : CategoriaResponse.de(o.getCategoria()), situacao);
        }
    }

    public record CopiaResponse(int copiados) {}

    private final OrcamentoService service;

    public OrcamentoController(OrcamentoService service) { this.service = service; }

    @GetMapping
    public List<OrcamentoResponse> listar(@RequestParam YearMonth mes) { return service.listar(mes); }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void definir(@Valid @RequestBody OrcamentoRequest dados) { service.definir(dados); }

    @PostMapping("/copiar-anterior")
    public CopiaResponse copiar(@RequestParam YearMonth mes) {
        return new CopiaResponse(service.copiarDoMesAnterior(mes));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) { service.remover(id); }
}
