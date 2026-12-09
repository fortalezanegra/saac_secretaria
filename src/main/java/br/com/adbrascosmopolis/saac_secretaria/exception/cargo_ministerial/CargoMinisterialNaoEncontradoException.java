package br.com.adbrascosmopolis.saac_secretaria.exception.cargo_ministerial;

import br.com.adbrascosmopolis.saac_secretaria.exception.core.ResourceNotFoundException;

public class CargoMinisterialNaoEncontradoException extends ResourceNotFoundException {

    public CargoMinisterialNaoEncontradoException(Integer cargoId) {
        super("Cargo ministerial " + cargoId + " não existe.");
    }
}
