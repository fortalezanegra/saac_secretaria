package br.com.adbrascosmopolis.saac_secretaria.exception.consolidacao_reuniao_ministerial;

import br.com.adbrascosmopolis.saac_secretaria.exception.core.BusinessException;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.TipoSolicitacao;

public class HistoricoPendenteException extends BusinessException {

    public HistoricoPendenteException(TipoSolicitacao tipo) {
        super("Texto de histórico para " + tipo + " ainda não foi definido.");
    }
}
