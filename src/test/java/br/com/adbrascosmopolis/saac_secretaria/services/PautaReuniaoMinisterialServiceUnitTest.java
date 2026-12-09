package br.com.adbrascosmopolis.saac_secretaria.services;

import br.com.adbrascosmopolis.saac_secretaria.dto.solicitacao.SolicitacaoResponseDTO;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.situacoes.SituacaoReuniaoMinisterial;
import br.com.adbrascosmopolis.saac_secretaria.enumeration.situacoes.SituacaoSolicitacao;
import br.com.adbrascosmopolis.saac_secretaria.models.ReuniaoMinisterial;
import br.com.adbrascosmopolis.saac_secretaria.models.Solicitacao;
import br.com.adbrascosmopolis.saac_secretaria.repository.ReuniaoMinisterialRepository;
import br.com.adbrascosmopolis.saac_secretaria.repository.SolicitacaoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PautaReuniaoMinisterialServiceUnitTest {

    @Mock
    private ReuniaoMinisterialRepository reuniaoRepository;

    @Mock
    private SolicitacaoRepository solicitacaoRepository;

    @InjectMocks
    private PautaReuniaoMinisterialService service;

    @Test
    @DisplayName("gerarPauta: Vincula solicitações com situação = 'AGUARDANDO_REUNIAO' a uma 'ReuniaoMinisterial' com situação = 'PENDENTE', " +
            "marca-as como PAUTADA, marca a reunião como PAUTADA e retorna a Pauta(Lista de Solicitações Vinculas)")
    void gerarPauta_reuniaoPendente_vinculaSolicitacoesEMarcaComoPautada() {

        /* Arrange(Preparar) - Cria os objetos e define o cenario */
        Long reuniaoId = 1L;
        ReuniaoMinisterial reuniao = mock(ReuniaoMinisterial.class);
        Solicitacao s1 = mock(Solicitacao.class);
        Solicitacao s2 = mock(Solicitacao.class);
        List<Solicitacao> elegiveis = List.of(s1, s2);

        when(reuniaoRepository.buscarReuniaoPendente(reuniaoId, SituacaoReuniaoMinisterial.PENDENTE))
                .thenReturn(Optional.of(reuniao));
        when(solicitacaoRepository.searchRequestsForBuildingAgenda()).thenReturn(elegiveis);
        when(reuniao.getReuniaoMinisterialId()).thenReturn(reuniaoId);
        when(solicitacaoRepository.listRequestFromAgendaByReuniaoMinisterialId(
                reuniaoId, SituacaoReuniaoMinisterial.PAUTADA)).thenReturn(elegiveis);

        List<SolicitacaoResponseDTO> resultado = service.gerarPauta(reuniaoId);

        verify(s1).setReuniaoMinisterial(reuniao);
        verify(s1).setSituacao(SituacaoSolicitacao.PAUTADA);
        verify(s2).setReuniaoMinisterial(reuniao);
        verify(s2).setSituacao(SituacaoSolicitacao.PAUTADA);
        verify(reuniao).setSituacao(SituacaoReuniaoMinisterial.PAUTADA);
        verify(solicitacaoRepository).saveAll(elegiveis);
        assertThat(resultado).hasSize(2);
    }


    @Test
    @DisplayName("gerarPauta: lança EntityNotFoundException quando a reunião não existe ou não está pendente")
    void gerarPauta_reuniaoInexistenteOuNaoPendente_lancaExcecao() {
        Long reuniaoId = 99L;
        when(reuniaoRepository.buscarReuniaoPendente(reuniaoId, SituacaoReuniaoMinisterial.PENDENTE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.gerarPauta(reuniaoId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");

        verifyNoInteractions(solicitacaoRepository);
    }

    @Test
    @DisplayName("gerarPauta: sem solicitações elegíveis, lança IllegalStateException e não altera a reunião")
    void gerarPauta_semSolicitacoesElegiveis_lancaExcecaoSemAlterarReuniao() {
        Long reuniaoId = 2L;
        ReuniaoMinisterial reuniao = mock(ReuniaoMinisterial.class);

        when(reuniaoRepository.buscarReuniaoPendente(reuniaoId, SituacaoReuniaoMinisterial.PENDENTE))
                .thenReturn(Optional.of(reuniao));
        when(solicitacaoRepository.searchRequestsForBuildingAgenda()).thenReturn(List.of());

        assertThatThrownBy(() -> service.gerarPauta(reuniaoId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Pauta da Reunião Ministerial vazia!");

        verify(reuniao, never()).setSituacao(any());
        verify(solicitacaoRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("listarSolicitacoesDaPauta: retorna lista vazia quando a reunião não tem solicitações")
    void listarSolicitacoesDaPauta_semSolicitacoes_retornaListaVazia() {
        when(solicitacaoRepository.listRequestFromAgendaByReuniaoMinisterialId(
                3L, SituacaoReuniaoMinisterial.PAUTADA)).thenReturn(List.of());

        List<SolicitacaoResponseDTO> resultado = service.listarSolicitacoesDaPauta(3L);

        assertThat(resultado).isEmpty();
    }
}
