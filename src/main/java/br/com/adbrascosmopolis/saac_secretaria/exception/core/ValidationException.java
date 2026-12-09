package br.com.adbrascosmopolis.saac_secretaria.exception.core;

/**
 * Dados inválidos ou inconsistentes.
 *
 * Exemplos:
 * - Campo obrigatório não preenchido.
 * - Valor fora do intervalo permitido.
 * - Formato de e-mail inválido.
 */
public class ValidationException extends SaacSecretariaException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
