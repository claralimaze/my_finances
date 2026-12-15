package br.com.financas.usuario;

import br.com.financas.categoria.CategoriaService;
import br.com.financas.config.JwtProperties;
import br.com.financas.erro.RegraNegocioException;
import br.com.financas.usuario.AuthController.CadastroRequest;
import br.com.financas.usuario.AuthController.LoginRequest;
import br.com.financas.usuario.AuthController.SessaoResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final CategoriaService categorias;
    private final PasswordEncoder senhas;
    private final JwtEncoder jwt;
    private final JwtProperties propriedades;
    private final Clock relogio;
    private final ControleTentativas tentativas;
    private final boolean cadastroAberto;
    private final String hashFicticio;

    public AuthService(UsuarioRepository usuarios, CategoriaService categorias, PasswordEncoder senhas,
                       JwtEncoder jwt, JwtProperties propriedades, Clock relogio,
                       ControleTentativas tentativas, @Value("${app.cadastro-aberto}") boolean cadastroAberto) {
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.senhas = senhas;
        this.jwt = jwt;
        this.propriedades = propriedades;
        this.relogio = relogio;
        this.tentativas = tentativas;
        this.cadastroAberto = cadastroAberto;
        this.hashFicticio = senhas.encode("senha-que-ninguem-usa");
    }

    @Transactional
    public SessaoResponse cadastrar(CadastroRequest dados) {
        if (!cadastroAberto) {
            throw RegraNegocioException.proibido("Este site não está aceitando novas contas.");
        }
        String email = normalizar(dados.email());
        if (dados.senha().getBytes(StandardCharsets.UTF_8).length > 72) { // limite do BCrypt
            throw RegraNegocioException.invalido("A senha é longa demais. Use até 72 caracteres sem acentos.");
        }
        if (usuarios.existsByEmail(email)) {
            throw RegraNegocioException.conflito("Já existe uma conta com este e-mail.");
        }
        Usuario usuario = usuarios.save(
                new Usuario(dados.nome().strip(), email, senhas.encode(dados.senha()), relogio.instant()));
        categorias.criarPadroes(usuario);
        return abrirSessao(usuario);
    }

    @Transactional(readOnly = true)
    public SessaoResponse entrar(LoginRequest dados) {
        String email = normalizar(dados.email());
        if (tentativas.bloqueado(email)) {
            throw RegraNegocioException.muitasTentativas("Muitas tentativas com a senha errada. Espere 15 minutos e tente de novo.");
        }
        Usuario usuario = usuarios.findByEmail(email).orElse(null);
        // Compara mesmo sem usuário, para o tempo de resposta não revelar quais e-mails existem.
        boolean confere = senhas.matches(dados.senha(), usuario == null ? hashFicticio : usuario.getSenhaHash());
        if (usuario == null || !confere) {
            tentativas.registrarFalha(email);
            throw RegraNegocioException.naoAutenticado("E-mail ou senha incorretos.");
        }
        tentativas.limpar(email);
        return abrirSessao(usuario);
    }

    private SessaoResponse abrirSessao(Usuario usuario) {
        Instant agora = relogio.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.getId().toString())
                .issuedAt(agora)
                .expiresAt(agora.plus(propriedades.validade()))
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwt.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
        return new SessaoResponse(token, usuario.getNome(), usuario.getEmail());
    }

    private static String normalizar(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
