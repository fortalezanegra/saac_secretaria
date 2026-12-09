package br.com.adbrascosmopolis.saac_secretaria.exception.consolidacao_reuniao_ministerial;

import br.com.adbrascosmopolis.saac_secretaria.exception.core.BusinessException;

public class TransferenciaInvalidaException extends BusinessException {

    public TransferenciaInvalidaException(Integer congregacaoId) {
        super("Transferência com congregação de origem igual à de destino. ID: " + congregacaoId);
    }
}
