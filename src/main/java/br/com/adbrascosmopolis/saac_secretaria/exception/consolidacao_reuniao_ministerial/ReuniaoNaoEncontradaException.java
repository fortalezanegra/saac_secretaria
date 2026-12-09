package br.com.adbrascosmopolis.saac_secretaria.exception.consolidacao_reuniao_ministerial;

import br.com.adbrascosmopolis.saac_secretaria.exception.core.ResourceNotFoundException;

public class ReuniaoNaoEncontradaException extends ResourceNotFoundException {

    public ReuniaoNaoEncontradaException(Long reuniaoId) {
        super("Reunião ministerial não encontrada. ID: " + reuniaoId);
    }
}
