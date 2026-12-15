package br.com.financas.recorrencia;

import br.com.financas.categoria.CategoriaController.CategoriaResponse;
import br.com.financas.dominio.Frequencia;
import br.com.financas.dominio.TipoMovimentacao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recorrencias")
public class RecorrenciaController {
    public record RecorrenciaRequest(
            @NotNull(message = "Escolha o tipo") TipoMovimentacao tipo,
            @NotNull(message = "Escolha uma categoria") Long categoriaId,
            @NotBlank(message = "Descreva a recorrência") @Size(max = 120, message = "Use até 120 caracteres") String descricao,
            @NotNull(message = "Informe o valor") @Positive(message = "O valor deve ser maior que zero")
            @Digits(integer = 12, fraction = 2, message = "Use no máximo 2 casas decimais") BigDecimal valor,
            @NotNull(message = "Escolha a frequência") Frequencia frequencia,
            @NotNull(message = "Informe o primeiro vencimento") LocalDate inicio,
            LocalDate fim) {}

    /** Frequência e início não mudam depois de criados: o histórico já foi gerado a partir deles. */
    public record AlteracaoRequest(
            @NotNull(message = "Escolha uma categoria") Long categoriaId,
            @NotBlank(message = "Descreva a recorrência") @Size(max = 120, message = "Use até 120 caracteres") String descricao,
            @NotNull(message = "Informe o valor") @Positive(message = "O valor deve ser maior que zero")
            @Digits(integer = 12, fraction = 2, message = "Use no máximo 2 casas decimais") BigDecimal valor,
            LocalDate fim,
            @NotNull Boolean ativa) {}

    public record RecorrenciaResponse(Long id, TipoMovimentacao tipo, CategoriaResponse categoria, String descricao,
                                      BigDecimal valor, Frequencia frequencia, LocalDate inicio, LocalDate fim,
                                      boolean ativa, LocalDate proximoVencimento) {
        static RecorrenciaResponse de(Recorrencia r, LocalDate proximo) {
            return new RecorrenciaResponse(r.getId(), r.getTipo(), CategoriaResponse.de(r.getCategoria()),
                    r.getDescricao(), r.getValor(), r.getFrequencia(), r.getInicio(), r.getFim(), r.isAtiva(), proximo);
        }
    }

    private final RecorrenciaService service;

    public RecorrenciaController(RecorrenciaService service) { this.service = service; }

    @GetMapping
    public List<RecorrenciaResponse> listar() { return service.listar(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecorrenciaResponse criar(@Valid @RequestBody RecorrenciaRequest dados) { return service.criar(dados); }

    @PutMapping("/{id}")
    public RecorrenciaResponse alterar(@PathVariable Long id, @Valid @RequestBody AlteracaoRequest dados) {
        return service.alterar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) { service.remover(id); }
}
