package br.com.financas.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RelogioConfig {
    /** "Hoje" é o dia no Brasil, não em UTC: às 22h do dia 31 o servidor já estaria no mês seguinte. */
    @Bean
    Clock relogio(@Value("${app.fuso-horario}") ZoneId fuso) {
        return Clock.system(fuso);
    }
}
