package br.com.financas.config;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** O id vem do token assinado, nunca do corpo ou da URL. */
@Component
public class UsuarioLogado {
    public Long id() {
        return Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getName());
    }
}
