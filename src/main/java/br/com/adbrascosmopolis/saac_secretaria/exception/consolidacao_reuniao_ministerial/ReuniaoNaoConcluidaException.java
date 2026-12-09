package br.com.adbrascosmopolis.saac_secretaria.exception.consolidacao_reuniao_ministerial;

import br.com.adbrascosmopolis.saac_secretaria.exception.core.BusinessException;

public class ReuniaoNaoConcluidaException extends BusinessException {

    public ReuniaoNaoConcluidaException(Long reuniaoId) {
        super("Só é possível consolidar reunião CONCLUIDA. ID: " + reuniaoId);
    }
}
