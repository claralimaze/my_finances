package br.com.financas.categoria;

import br.com.financas.dominio.TipoMovimentacao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
@RequestMapping("/api/categorias")
public class CategoriaController {
    public record CategoriaRequest(
            @NotBlank(message = "Informe o nome") @Size(max = 60, message = "Use até 60 caracteres") String nome,
            @NotNull(message = "Escolha o tipo") TipoMovimentacao tipo,
            @NotNull(message = "Escolha uma cor")
            @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Cor inválida") String cor) {}

    public record CategoriaResponse(Long id, String nome, TipoMovimentacao tipo, String cor, boolean arquivada) {
        public static CategoriaResponse de(Categoria c) {
            return new CategoriaResponse(c.getId(), c.getNome(), c.getTipo(), c.getCor(), c.isArquivada());
        }
    }

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) { this.service = service; }

    @GetMapping
    public List<CategoriaResponse> listar() { return service.listar(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse criar(@Valid @RequestBody CategoriaRequest dados) { return service.criar(dados); }

    @PutMapping("/{id}")
    public CategoriaResponse alterar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest dados) {
        return service.alterar(id, dados);
    }

    @PostMapping("/{id}/restaurar")
    public CategoriaResponse restaurar(@PathVariable Long id) { return service.restaurar(id); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) { service.remover(id); }
}
