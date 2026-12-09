package br.com.adbrascosmopolis.saac_secretaria.exception.core;

/**
 * Exceção raiz de todas as exceções do sistema SAAC Secretaria.
 *
 * É uma RuntimeException para não obrigar tratamento em todas as assinaturas
 * de método, mas ainda permite capturar qualquer erro do domínio facilmente.
 */
public class SaacSecretariaException extends RuntimeException {

    public SaacSecretariaException(String message) {
        super(message);
    }

    public SaacSecretariaException(String message, Throwable cause) {
        super(message, cause);
    }
}
