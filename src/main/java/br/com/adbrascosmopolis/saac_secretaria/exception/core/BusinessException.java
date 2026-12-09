package br.com.adbrascosmopolis.saac_secretaria.exception.core;

/**
 * Erro de regra de negócio. Use quando uma operação não pode ser realizada
 * porque viola alguma regra do domínio.
 *
 * Exemplos:
 * - Reunião não está CONCLUIDA e não pode ser consolidada.
 * - Transferência com origem e destino iguais.
 */
public class BusinessException extends SaacSecretariaException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
