package br.com.adbrascosmopolis.saac_secretaria.exception.consolidacao_reuniao_ministerial;

import br.com.adbrascosmopolis.saac_secretaria.exception.core.ResourceNotFoundException;

public class PessoaSolicitacaoNaoEncontradaException extends ResourceNotFoundException {

    public PessoaSolicitacaoNaoEncontradaException(Long solicitacaoId) {
        super("Pessoa da solicitação " + solicitacaoId + " não encontrada.");
    }
}
