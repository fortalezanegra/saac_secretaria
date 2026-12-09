package br.com.adbrascosmopolis.saac_secretaria.exception.pessoa;

import br.com.adbrascosmopolis.saac_secretaria.exception.core.ResourceNotFoundException;

public class PessoaNaoEncontradaException extends ResourceNotFoundException {

    public PessoaNaoEncontradaException(Long pessoaId) {
        super("Pessoa não encontrada. ID: " + pessoaId);
    }

    public PessoaNaoEncontradaException(Long pessoaId, String contexto) {
        super(contexto + " Pessoa ID: " + pessoaId);
    }
}
