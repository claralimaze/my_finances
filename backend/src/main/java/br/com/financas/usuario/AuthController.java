package br.com.financas.usuario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record CadastroRequest(
            @NotBlank(message = "Informe seu nome") @Size(max = 100) String nome,
            @NotBlank(message = "Informe seu e-mail") @Email(message = "E-mail inválido") @Size(max = 254) String email,
            @NotNull(message = "Crie uma senha")
            @Size(min = 8, max = 72, message = "Use de 8 a 72 caracteres") String senha) {}
    public record LoginRequest(@NotBlank String email, @NotBlank String senha) {}
    public record SessaoResponse(String token, String nome, String email) {}

    private final AuthService service;

    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public SessaoResponse cadastrar(@Valid @RequestBody CadastroRequest dados) { return service.cadastrar(dados); }

    @PostMapping("/login")
    public SessaoResponse entrar(@Valid @RequestBody LoginRequest dados) { return service.entrar(dados); }
}
