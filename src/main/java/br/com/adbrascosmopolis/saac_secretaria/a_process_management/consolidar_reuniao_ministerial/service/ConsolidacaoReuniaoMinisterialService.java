package br.com.adbrascosmopolis.saac_secretaria.a_process_management.consolidar_reuniao_ministerial.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.adbrascosmopolis.saac_secretaria.exception.consolidacao_reuniao_ministerial.HistoricoPendenteException;
import br.com.adbrascosmopolis.saac_secretaria.exception.consolidacao_reuniao_ministerial.TransferenciaInvalidaException;
import br.com.adbrascosmopolis.saac_secretaria.exception.cargo_ministerial.CargoMinisterialNaoEncontradoException;
import br.com.adbrascosmopolis.saac_secretaria.exception.pessoa.PessoaNaoEncontradaException;
import br.com.adbrascosmopolis.saac_secretaria.exception.reuniao_ministerial.ReuniaoNaoConcluidaException;
import br.com.adbrascosmopolis.saac_secretaria.exception.reuniao_ministerial.ReuniaoNaoEncontradaException;
import br.com.adbrascosmopolis.saac_secretaria.models.CargoMinisterial;
import br.com.adbrascosmopolis.saac_secretaria.models.Historico;
import br.com.adbrascosmopolis.saac_secretaria.models.ItemHistorico;
import br.com.adbrascosmopolis.saac_secretaria.models.Pessoa;
import br.com.adbrascosmopolis.saac_secretaria.models.ReuniaoMinisterial;
import br.com.adbrascosmopolis.saac_secretaria.models.Solicitacao;
import br.com.adbrascosmopolis.saac_secretaria.models.SolicitacaoDesligamento;
import br.com.adbrascosmopolis.saac_secretaria.models.SolicitacaoMudanca;
import br.com.adbrascosmopolis.saac_secretaria.models.SolicitacaoTransferencia;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.situacoes.SituacaoPessoa;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.situacoes.SituacaoReuniaoMinisterial;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.situacoes.SituacaoSolicitacao;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.TipoHistorico;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.TipoSolicitacao;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.TipoVinculo;
import br.com.adbrascosmopolis.saac_secretaria.repository.CargoMinisterialRepository;
import br.com.adbrascosmopolis.saac_secretaria.repository.HistoricoRepository;
import br.com.adbrascosmopolis.saac_secretaria.repository.ItemHistoricoRepository;
import br.com.adbrascosmopolis.saac_secretaria.repository.PessoaRepository;
import br.com.adbrascosmopolis.saac_secretaria.repository.ReuniaoMinisterialRepository;
import br.com.adbrascosmopolis.saac_secretaria.repository.SolicitacaoRepository;

@Service
public class ConsolidacaoReuniaoMinisterialService {

    private static final ZoneId ZONA_SP = ZoneId.of("America/Sao_Paulo");

    private final ReuniaoMinisterialRepository reuniaoMinisterialRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final PessoaRepository pessoaRepository;
    private final HistoricoRepository historicoRepository;
    private final ItemHistoricoRepository itemHistoricoRepository;
    private final CargoMinisterialRepository cargoMinisterialRepository;

    public ConsolidacaoReuniaoMinisterialService(
            ReuniaoMinisterialRepository reuniaoMinisterialRepository,
            SolicitacaoRepository solicitacaoRepository,
            PessoaRepository pessoaRepository,
            HistoricoRepository historicoRepository,
            ItemHistoricoRepository itemHistoricoRepository,
            CargoMinisterialRepository cargoMinisterialRepository
    ) {
        this.reuniaoMinisterialRepository = reuniaoMinisterialRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.pessoaRepository = pessoaRepository;
        this.historicoRepository = historicoRepository;
        this.itemHistoricoRepository = itemHistoricoRepository;
        this.cargoMinisterialRepository = cargoMinisterialRepository;
    }

    @Transactional
    public void consolidar(Long reuniaoId) {
        ReuniaoMinisterial reuniao = reuniaoMinisterialRepository.findById(reuniaoId)
                .orElseThrow(() -> new ReuniaoNaoEncontradaException(reuniaoId));

        if (reuniao.getSituacao() != SituacaoReuniaoMinisterial.CONCLUIDA) {
            throw new ReuniaoNaoConcluidaException(reuniaoId);
        }

        List<Solicitacao> solicitacoes = solicitacaoRepository
                .searchRequestsForReuniaoAndSituacao(reuniaoId, SituacaoSolicitacao.APROVADA);

        for (Solicitacao solicitacao : solicitacoes) {
            processarSolicitacao(solicitacao, reuniao);
        }

        reuniao.setSituacao(SituacaoReuniaoMinisterial.CONSOLIDADA);
        reuniaoMinisterialRepository.save(reuniao);
    }

    private void processarSolicitacao(Solicitacao solicitacao, ReuniaoMinisterial reuniao) {
        Pessoa pessoa = pessoaRepository.findById(solicitacao.getPessoa().getPessoaId())
                .orElseThrow(() -> new PessoaNaoEncontradaException(
                        solicitacao.getPessoa().getPessoaId(),
                        "Pessoa da solicitação " + solicitacao.getSolicitacaoId() + " não encontrada."));

        String descricao = switch (solicitacao.getTipoSolicitacao()) {
            case DESLIGAMENTO -> procedimentoDesligamento(
                    (SolicitacaoDesligamento) solicitacao, pessoa, reuniao);
            case TRANSFERENCIA -> procedimentoTransferencia(
                    (SolicitacaoTransferencia) solicitacao, pessoa);
            case MUDANCA -> procedimentoMudanca(
                    (SolicitacaoMudanca) solicitacao, pessoa);
            case UNIAO -> procedimentoUniao(solicitacao, pessoa);
            case RECONCILIACAO -> procedimentoReconciliacao(solicitacao, pessoa);
        };

        registrarHistorico(solicitacao, pessoa, descricao);
    }

    private String procedimentoDesligamento(SolicitacaoDesligamento solicitacao,
                                            Pessoa pessoa,
                                            ReuniaoMinisterial reuniao) {
        pessoa.setSituacao(SituacaoPessoa.INATIVO);
        pessoa.setTipoVinculo(TipoVinculo.MEMBRO);

        String motivo = solicitacao.getMotivoDesligamento().getDescricao();

        return String.format("Desligamento aprovado por %s, na %s - %s",
                motivo, reuniao.getTipoReuniao(), reuniao.getDataReuniao());
    }

    private String procedimentoTransferencia(SolicitacaoTransferencia solicitacao,
                                             Pessoa pessoa) {
        if (solicitacao.getCongregacaoOrigem().getCongregacaoId()
                .equals(solicitacao.getCongregacaoDestino().getCongregacaoId())) {
            throw new TransferenciaInvalidaException(
                    solicitacao.getCongregacaoOrigem().getCongregacaoId());
        }

        pessoa.setCongregacao(solicitacao.getCongregacaoDestino());
        pessoa.setTipoVinculo(TipoVinculo.MEMBRO);

        return descricaoPendente(TipoSolicitacao.TRANSFERENCIA);
    }

    private String procedimentoMudanca(SolicitacaoMudanca solicitacao, Pessoa pessoa) {
        validarCargo(solicitacao.getCargoRecebido().getCargoMinisterialId());

        pessoa.setCargoMinisterial(solicitacao.getCargoRecebido());
        pessoa.setCongregacao(solicitacao.getCongregacaoSolicitante());
        pessoa.setTipoVinculo(TipoVinculo.MEMBRO);

        return descricaoPendente(TipoSolicitacao.MUDANCA);
    }

    private String procedimentoUniao(Solicitacao solicitacao, Pessoa pessoa) {
        CargoMinisterial cargo = cargoMinisterialRepository.findByDescricao("Membro");
        validarCargo(cargo.getCargoMinisterialId());

        pessoa.setSituacao(SituacaoPessoa.ATIVO);
        pessoa.setTipoVinculo(TipoVinculo.MEMBRO);
        pessoa.setCargoMinisterial(cargo);

        return descricaoPendente(TipoSolicitacao.UNIAO);
    }

    private String procedimentoReconciliacao(Solicitacao solicitacao, Pessoa pessoa) {
        CargoMinisterial cargo = cargoMinisterialRepository.findByDescricao("Membro");
        validarCargo(cargo.getCargoMinisterialId());

        pessoa.setSituacao(SituacaoPessoa.ATIVO);
        pessoa.setTipoVinculo(TipoVinculo.MEMBRO);
        pessoa.setCargoMinisterial(cargo);

        return descricaoPendente(TipoSolicitacao.RECONCILIACAO);
    }

    private void registrarHistorico(Solicitacao solicitacao, Pessoa pessoa, String descricao) {
        Historico historico = historicoRepository.findByPessoaPessoaId(pessoa.getPessoaId());

        if (historico == null) {
            historico = new Historico();
            historico.setPessoa(pessoa);
            historico = historicoRepository.save(historico);
        }

        ItemHistorico item = new ItemHistorico();
        item.setSolicitacao(solicitacao);
        item.setHistorico(historico);
        item.setTipoHistorico(TipoHistorico.INFORMATIVO);
        item.setDescricao(descricao);
        item.setDataHistorico(LocalDate.now(ZONA_SP));

        itemHistoricoRepository.save(item);
    }

    private void validarCargo(Integer cargoId) {
        if (cargoId == null || !cargoMinisterialRepository.existsById(cargoId)) {
            throw new CargoMinisterialNaoEncontradoException(cargoId);
        }
    }

    private String descricaoPendente(TipoSolicitacao tipo) {
        throw new HistoricoPendenteException(tipo);
    }
}
