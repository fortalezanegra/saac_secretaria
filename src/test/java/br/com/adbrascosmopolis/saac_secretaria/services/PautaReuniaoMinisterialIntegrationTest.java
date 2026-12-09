package br.com.adbrascosmopolis.saac_secretaria.services;

import br.com.adbrascosmopolis.saac_secretaria.dto.solicitacao.reconciliacao.SolicitacaoReconciliacaoRequestDTO;
import br.com.adbrascosmopolis.saac_secretaria.dto.solicitacao.transferencia.SolicitacaoTransferenciaRequestDTO;
import br.com.adbrascosmopolis.saac_secretaria.dto.solicitacao.uniao.SolicitacaoUniaoRequestDTO;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.TipoReuniao;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.TipoSolicitacao;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.situacoes.SituacaoReuniaoMinisterial;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.situacoes.SituacaoSolicitacao;
import br.com.adbrascosmopolis.saac_secretaria.factory.solicitacao.SolicitacaoManagerService;
import br.com.adbrascosmopolis.saac_secretaria.models.Congregacao;
import br.com.adbrascosmopolis.saac_secretaria.models.Pessoa;
import br.com.adbrascosmopolis.saac_secretaria.models.ReuniaoMinisterial;
import br.com.adbrascosmopolis.saac_secretaria.models.Solicitacao;
import br.com.adbrascosmopolis.saac_secretaria.repository.CongregacaoRepository;
import br.com.adbrascosmopolis.saac_secretaria.repository.PessoaRepository;
import br.com.adbrascosmopolis.saac_secretaria.repository.ReuniaoMinisterialRepository;
import br.com.adbrascosmopolis.saac_secretaria.repository.SolicitacaoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional // desfaz as gravações de cada teste
class PautaReuniaoMinisterialServiceIntegrationTest {

    // Dados de referência já existentes no banco de teste
    private static final Integer CONGREGACAO_REUNIAO_ID = 1;
    private static final Integer CONGREGACAO_ORIGEM_ID = 7;   // ? confirmar o ID
    private static final Integer CONGREGACAO_DESTINO_ID = 1;  // ? confirmar o ID
    private static final Long PESSOA_ID = 1L;

    @Autowired
    private PautaReuniaoMinisterialService pautaService;

    @Autowired
    private SolicitacaoManagerService solicitacaoManager;

    @Autowired
    private CongregacaoRepository congregacaoRepository;

    @Autowired
    private PessoaRepository pessoaRepository;

    @Autowired
    private ReuniaoMinisterialRepository reuniaoRepository;

    @Autowired
    private SolicitacaoRepository solicitacaoRepository;

    @Autowired
    private EntityManager em;

    @Test
    @DisplayName("gerarPauta: ...")
    void gerarPauta_vinculaSolicitacoesElegiveisEIgnoraExcluidas() {

        // Arrange: congregações independentes
        Congregacao congregacaoReuniao = congregacaoRepository.findById(CONGREGACAO_REUNIAO_ID).orElseThrow();
        Congregacao congregacaoOrigem = congregacaoRepository.findById(CONGREGACAO_ORIGEM_ID).orElseThrow();
        Congregacao congregacaoDestino = congregacaoRepository.findById(CONGREGACAO_DESTINO_ID).orElseThrow();
        Pessoa pessoa = pessoaRepository.findById(PESSOA_ID).orElseThrow();

        // Arrange: reunião pendente
        ReuniaoMinisterial reuniao = new ReuniaoMinisterial();
        reuniao.setTipoReuniao(TipoReuniao.DIRIGENTES);
        reuniao.setCongregacao(congregacaoReuniao);
        reuniao.setDataReuniao(LocalDate.of(2026, 12, 5));
        reuniao.setSituacao(SituacaoReuniaoMinisterial.PENDENTE);
        reuniao.setCreatedAt(LocalDateTime.now());
        reuniao = reuniaoRepository.save(reuniao);

        // Arrange: solicitações criadas pela factory
        // A congregação solicitante das solicitações é a da reunião
        Solicitacao uniao = solicitacaoManager.criar(
                novaUniao(congregacaoReuniao.getCongregacaoId(), pessoa.getPessoaId()));

        Solicitacao reconciliacao = solicitacaoManager.criar(
                novaReconciliacao(congregacaoReuniao.getCongregacaoId(), pessoa.getPessoaId()));

        Solicitacao transferencia = solicitacaoManager.criar(
                novaTransferencia(congregacaoReuniao.getCongregacaoId(), pessoa.getPessoaId(),
                        congregacaoOrigem.getCongregacaoId(), congregacaoDestino.getCongregacaoId()));

        // Solicitação NÃO elegível: excluída logicamente
        Solicitacao excluida = solicitacaoManager.criar(
                novaUniao(congregacaoReuniao.getCongregacaoId(), pessoa.getPessoaId()));
        excluida.setDeletedAt(LocalDateTime.now());
        em.flush();

        // Act
        pautaService.gerarPauta(reuniao.getReuniaoMinisterialId());

        // Assert: limpa o contexto para reler do banco
        em.flush();
        em.clear();

        ReuniaoMinisterial reuniaoBanco = reuniaoRepository
                .findById(reuniao.getReuniaoMinisterialId())
                .orElseThrow();
        assertThat(reuniaoBanco.getSituacao()).isEqualTo(SituacaoReuniaoMinisterial.PAUTADA);

        for (Solicitacao s : new Solicitacao[]{uniao, reconciliacao, transferencia}) {
            Solicitacao banco = solicitacaoRepository.findById(s.getSolicitacaoId()).orElseThrow();
            assertThat(banco.getSituacao()).isEqualTo(SituacaoSolicitacao.PAUTADA);
            assertThat(banco.getReuniaoMinisterial().getReuniaoMinisterialId())
                    .isEqualTo(reuniao.getReuniaoMinisterialId());
        }

        Solicitacao excluidaBanco = solicitacaoRepository.findById(excluida.getSolicitacaoId()).orElseThrow();
        assertThat(excluidaBanco.getReuniaoMinisterial()).isNull();
        assertThat(excluidaBanco.getSituacao()).isEqualTo(SituacaoSolicitacao.AGUARDANDO_REUNIAO);
    }

    // ---------- Helpers ----------

    private SolicitacaoUniaoRequestDTO novaUniao(Integer congregacaoId, Long pessoaId) {
        SolicitacaoUniaoRequestDTO dto = new SolicitacaoUniaoRequestDTO();
        dto.setCongregacaoSolicitanteId(congregacaoId);
        dto.setPessoaId(pessoaId);
        dto.setTipoSolicitacao(TipoSolicitacao.UNIAO);
        dto.setSituacao(SituacaoSolicitacao.AGUARDANDO_REUNIAO);
        dto.setHistorico("Teste união");
        return dto;
    }

    private SolicitacaoReconciliacaoRequestDTO novaReconciliacao(Integer congregacaoId, Long pessoaId) {
        SolicitacaoReconciliacaoRequestDTO dto = new SolicitacaoReconciliacaoRequestDTO();
        dto.setCongregacaoSolicitanteId(congregacaoId);
        dto.setPessoaId(pessoaId);
        dto.setTipoSolicitacao(TipoSolicitacao.RECONCILIACAO);
        dto.setSituacao(SituacaoSolicitacao.AGUARDANDO_REUNIAO);
        dto.setHistorico("Teste reconciliação");
        return dto;
    }

    private SolicitacaoTransferenciaRequestDTO novaTransferencia(
            Integer congregacaoSolicitanteId, Long pessoaId, Integer origemId, Integer destinoId) {
        SolicitacaoTransferenciaRequestDTO dto = new SolicitacaoTransferenciaRequestDTO();
        dto.setCongregacaoSolicitanteId(congregacaoSolicitanteId);
        dto.setPessoaId(pessoaId);
        dto.setSituacao(SituacaoSolicitacao.AGUARDANDO_REUNIAO);
        dto.setHistorico("Teste transferência");
        dto.setCongregacaoOrigemId(origemId);
        dto.setCongregacaoDestinoId(destinoId);
        return dto;
    }
}
