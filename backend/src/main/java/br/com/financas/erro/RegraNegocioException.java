package br.com.financas.erro;

import org.springframework.http.HttpStatus;

/** Erro esperado, com mensagem pronta para mostrar à pessoa. */
public class RegraNegocioException extends RuntimeException {
    private final HttpStatus status;

    private RegraNegocioException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public static RegraNegocioException invalido(String mensagem) {
        return new RegraNegocioException(HttpStatus.UNPROCESSABLE_CONTENT, mensagem);
    }

    public static RegraNegocioException conflito(String mensagem) {
        return new RegraNegocioException(HttpStatus.CONFLICT, mensagem);
    }

    public static RegraNegocioException naoEncontrado(String mensagem) {
        return new RegraNegocioException(HttpStatus.NOT_FOUND, mensagem);
    }

    public static RegraNegocioException naoAutenticado(String mensagem) {
        return new RegraNegocioException(HttpStatus.UNAUTHORIZED, mensagem);
    }

    public static RegraNegocioException proibido(String mensagem) {
        return new RegraNegocioException(HttpStatus.FORBIDDEN, mensagem);
    }

    public static RegraNegocioException muitasTentativas(String mensagem) {
        return new RegraNegocioException(HttpStatus.TOO_MANY_REQUESTS, mensagem);
    }

    public HttpStatus getStatus() { return status; }
}
