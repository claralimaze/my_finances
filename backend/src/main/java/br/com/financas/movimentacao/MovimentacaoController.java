package br.com.financas.movimentacao;

import br.com.financas.categoria.CategoriaController.CategoriaResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {
    public record MovimentacaoRequest(
            @NotNull(message = "Escolha o tipo") TipoMovimentacao tipo,
            @NotNull(message = "Escolha uma categoria") Long categoriaId,
            @NotBlank(message = "Descreva a movimentação") @Size(max = 120, message = "Use até 120 caracteres") String descricao,
            @NotNull(message = "Informe o valor") @Positive(message = "O valor deve ser maior que zero")
            @Digits(integer = 12, fraction = 2, message = "Use no máximo 2 casas decimais") BigDecimal valor,
            @NotNull(message = "Informe a data") LocalDate data) {}

    public record MovimentacaoResponse(Long id, TipoMovimentacao tipo, CategoriaResponse categoria, String descricao,
                                       BigDecimal valor, LocalDate data, boolean recorrente) {
        static MovimentacaoResponse de(Movimentacao m) {
            return new MovimentacaoResponse(m.getId(), m.getTipo(), CategoriaResponse.de(m.getCategoria()),
                    m.getDescricao(), m.getValor(), m.getData(), m.getRecorrencia() != null);
        }
    }

    /** Os totais consideram todo o filtro, não só a página. */
    public record ExtratoResponse(List<MovimentacaoResponse> itens, int pagina, int totalPaginas, long totalItens,
                                  BigDecimal receitas, BigDecimal despesas, BigDecimal saldo) {}

    private final MovimentacaoService service;

    public MovimentacaoController(MovimentacaoService service) { this.service = service; }

    @GetMapping
    public ExtratoResponse listar(@RequestParam(required = false) LocalDate inicio,
                                  @RequestParam(required = false) LocalDate fim,
                                  @RequestParam(required = false) Long categoriaId,
                                  @RequestParam(required = false) TipoMovimentacao tipo,
                                  @RequestParam(required = false) String busca,
                                  @RequestParam(defaultValue = "0") int pagina,
                                  @RequestParam(defaultValue = "20") int tamanho) {
        return service.listar(new FiltroMovimentacao(inicio, fim, categoriaId, tipo, busca), pagina, tamanho);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentacaoResponse criar(@Valid @RequestBody MovimentacaoRequest dados) { return service.criar(dados); }

    @PutMapping("/{id}")
    public MovimentacaoResponse alterar(@PathVariable Long id, @Valid @RequestBody MovimentacaoRequest dados) {
        return service.alterar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) { service.remover(id); }
}
