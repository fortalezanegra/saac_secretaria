package br.com.adbrascosmopolis.saac_secretaria.repository;

import br.com.adbrascosmopolis.saac_secretaria.models.CargoMinisterial;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CargoMinisterialRepository extends JpaRepository<CargoMinisterial, Integer> {

    CargoMinisterial findByDescricao(String descricao);
}
