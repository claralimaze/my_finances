package br.com.financas.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Na versão online, o próprio Spring entrega as telas (pasta static). Recarregar a página em uma rota do
 * React precisa devolver o index.html. Rota nova no App.tsx entra aqui também.
 */
@Configuration
public class TelasConfig implements WebMvcConfigurer {
    @Override
    public void addViewControllers(ViewControllerRegistry registro) {
        for (String rota : new String[] {"/movimentacoes", "/recorrencias", "/orcamento", "/categorias"}) {
            registro.addViewController(rota).setViewName("forward:/index.html");
        }
    }
}
