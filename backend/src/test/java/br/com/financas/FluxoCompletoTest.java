package br.com.financas;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * API inteira contra um PostgreSQL de verdade. Só roda com DATABASE_URL definida (o GitHub Actions define),
 * para `mvn test` continuar funcionando sem banco.
 */
@SpringBootTest(properties = "app.jwt.segredo=segredo-usado-somente-nos-testes-123456")
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "DATABASE_URL", matches = ".+")
class FluxoCompletoTest {
    @Autowired MockMvc mvc;
    @Autowired Clock relogio;

    private String token;
    private LocalDate hoje;
    private YearMonth mes;

    @BeforeEach
    void novaConta() throws Exception {
        token = cadastrar();
        hoje = LocalDate.now(relogio);
        mes = YearMonth.from(hoje);
    }

    @Test
    void semTokenNaoEntra() throws Exception {
        mvc.perform(get("/api/categorias")).andExpect(status().isUnauthorized());
    }

    @Test
    void senhaErradaNaoEntra() throws Exception {
        String email = UUID.randomUUID() + "@teste.com";
        mvc.perform(json(post("/api/auth/cadastro"), """
                {"nome":"Ana","email":"%s","senha":"senha-forte"}""".formatted(email))).andExpect(status().isCreated());
        mvc.perform(json(post("/api/auth/login"), """
                {"email":"%s","senha":"outra-senha"}""".formatted(email))).andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/auth/login"), """
                {"email":"%s","senha":"senha-forte"}""".formatted(email.toUpperCase()))).andExpect(status().isOk());
    }

    @Test
    void cincoSenhasErradasBloqueiamOLogin() throws Exception {
        String login = """
                {"email":"%s@teste.com","senha":"senha-errada"}""".formatted(UUID.randomUUID());
        for (int i = 0; i < 5; i++) {
            mvc.perform(json(post("/api/auth/login"), login)).andExpect(status().isUnauthorized());
        }
        mvc.perform(json(post("/api/auth/login"), login)).andExpect(status().isTooManyRequests());
    }

    @Test
    void telasSaoPublicasMasAApiNao() throws Exception {
        mvc.perform(get("/movimentacoes")).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
        mvc.perform(get("/api/movimentacoes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
    }

    @Test
    void movimentacoesOrcamentoERelatorioBatem() throws Exception {
        int salario = categoria("RECEITA", "Salário");
        int lazer = categoria("DESPESA", "Lazer");
        movimentar("RECEITA", salario, "Salário", "2000.00", 201);
        movimentar("DESPESA", lazer, "Show 100%", "450.50", 201);
        chamar(put("/api/orcamentos"), """
                {"mes":"%s","categoriaId":%d,"limite":500}""".formatted(mes, lazer)).andExpect(status().isNoContent());

        chamar(get("/api/relatorios/mensal").param("mes", mes.toString()), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mes").value(mes.toString()))
                .andExpect(jsonPath("$.resumo.saldo").value(1549.5))
                .andExpect(jsonPath("$.evolucao", hasSize(6)))
                .andExpect(jsonPath("$.orcamentos[0].situacao.status").value("ATENCAO"));

        chamar(get("/api/movimentacoes").param("busca", "100%").param("inicio", hoje.toString()), null)
                .andExpect(jsonPath("$.totalItens").value(1))
                .andExpect(jsonPath("$.despesas").value(450.5));

        chamar(get("/api/relatorios/mensal/csv").param("mes", mes.toString()), null).andExpect(status().isOk());
        chamar(get("/api/relatorios/mensal/pdf").param("mes", mes.toString()), null)
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void recorrenciaLancaVencidosEHistoricoSobreviveAExclusao() throws Exception {
        String resposta = chamar(post("/api/recorrencias"), """
                {"tipo":"DESPESA","categoriaId":%d,"descricao":"Aluguel","valor":900,"frequencia":"SEMANAL","inicio":"%s"}"""
                .formatted(categoria("DESPESA", "Moradia"), hoje.minusWeeks(2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.proximoVencimento").value(hoje.plusWeeks(1).toString()))
                .andReturn().getResponse().getContentAsString();
        chamar(get("/api/movimentacoes"), null).andExpect(jsonPath("$.totalItens").value(3));
        int id = JsonPath.read(resposta, "$.id");
        chamar(delete("/api/recorrencias/" + id), null).andExpect(status().isNoContent());
        chamar(get("/api/movimentacoes"), null).andExpect(jsonPath("$.totalItens").value(3));
    }

    @Test
    void categoriaEmUsoEhArquivadaESemUsoEhApagada() throws Exception {
        int lazer = categoria("DESPESA", "Lazer");
        movimentar("DESPESA", lazer, "Cinema", "30.00", 201);
        chamar(delete("/api/categorias/" + lazer), null).andExpect(status().isNoContent());
        chamar(delete("/api/categorias/" + categoria("DESPESA", "Saúde")), null).andExpect(status().isNoContent());
        chamar(get("/api/categorias"), null)
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[?(@.nome == 'Lazer')].arquivada").value(true));
        movimentar("DESPESA", lazer, "Teatro", "30.00", 422);
    }

    @Test
    void dadosDeOutraPessoaNaoSaoVisiveis() throws Exception {
        int categoriaDaAna = categoria("DESPESA", "Lazer");
        token = cadastrar();
        chamar(delete("/api/categorias/" + categoriaDaAna), null).andExpect(status().isNotFound());
        movimentar("DESPESA", categoriaDaAna, "Invasão", "1.00", 404);
    }

    @Test
    void valorInvalidoDevolveErroPorCampo() throws Exception {
        chamar(post("/api/movimentacoes"), """
                {"tipo":"DESPESA","categoriaId":1,"descricao":"","valor":-1,"data":"%s"}""".formatted(hoje))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.valor").exists())
                .andExpect(jsonPath("$.campos.descricao").exists());
    }

    private String cadastrar() throws Exception {
        return JsonPath.read(mvc.perform(json(post("/api/auth/cadastro"), """
                {"nome":"Ana","email":"%s@teste.com","senha":"senha-forte"}""".formatted(UUID.randomUUID())))
                .andReturn().getResponse().getContentAsString(), "$.token");
    }

    private int categoria(String tipo, String nome) throws Exception {
        String lista = chamar(get("/api/categorias"), null).andReturn().getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        java.util.List<Integer> ids = JsonPath.read(lista, "$[?(@.tipo == '%s' && @.nome == '%s')].id".formatted(tipo, nome));
        return ids.getFirst();
    }

    private void movimentar(String tipo, int categoria, String descricao, String valor, int statusEsperado) throws Exception {
        chamar(post("/api/movimentacoes"), """
                {"tipo":"%s","categoriaId":%d,"descricao":"%s","valor":%s,"data":"%s"}"""
                .formatted(tipo, categoria, descricao, valor, hoje)).andExpect(status().is(statusEsperado));
    }

    private ResultActions chamar(MockHttpServletRequestBuilder requisicao, String corpo) throws Exception {
        requisicao.header("Authorization", "Bearer " + token);
        return mvc.perform(corpo == null ? requisicao : json(requisicao, corpo));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder requisicao, String corpo) {
        return requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo);
    }
}
