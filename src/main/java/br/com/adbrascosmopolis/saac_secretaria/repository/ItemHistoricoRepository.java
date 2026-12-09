package br.com.adbrascosmopolis.saac_secretaria.repository;

import br.com.adbrascosmopolis.saac_secretaria.models.ItemHistorico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemHistoricoRepository extends JpaRepository<ItemHistorico, Long> {


    Boolean existsBySolicitacaoSolicitacaoId(Long id);




}
