package br.com.adbrascosmopolis.saac_secretaria.exception.core;

/**
 * Recurso não encontrado no banco de dados.
 *
 * Exemplos:
 * - Reunião ministerial não encontrada por ID.
 * - Pessoa não encontrada.
 * - Cargo ministerial não encontrado.
 */
public class ResourceNotFoundException extends SaacSecretariaException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
