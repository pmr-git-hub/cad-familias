package br.gov.pmr.cad_familias.service.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.gov.pmr.cad_familias.domain.familia.Pessoa;
import br.gov.pmr.cad_familias.domain.programa.StatusVinculo;
import br.gov.pmr.cad_familias.domain.servico.Servico;
import br.gov.pmr.cad_familias.domain.servico.VinculoPessoaServico;
import br.gov.pmr.cad_familias.domain.usuario.Usuario;
import br.gov.pmr.cad_familias.dto.programa.VinculoDesligamentoRequest;
import br.gov.pmr.cad_familias.dto.servico.VinculoPessoaServicoRequest;
import br.gov.pmr.cad_familias.dto.servico.VinculoPessoaServicoResponse;
import br.gov.pmr.cad_familias.mapper.servico.VinculoPessoaServicoMapper;
import br.gov.pmr.cad_familias.repository.familia.PessoaRepository;
import br.gov.pmr.cad_familias.repository.servico.ServicoRepository;
import br.gov.pmr.cad_familias.repository.servico.VinculoPessoaServicoRepository;
import br.gov.pmr.cad_familias.repository.usuario.UsuarioRepository;
import br.gov.pmr.cad_familias.service.audit.AuditService;
import br.gov.pmr.cad_familias.service.gestacao.GestacaoService;

class VinculoPessoaServicoServiceTest {

	private VinculoPessoaServicoRepository vinculoRepository;
	private PessoaRepository pessoaRepository;
	private ServicoRepository servicoRepository;
	private UsuarioRepository usuarioRepository;
	private VinculoPessoaServicoService service;
	private VinculoPessoaServico vinculoSuspenso;

	@BeforeEach
	void setUp() {
		vinculoRepository = mock(VinculoPessoaServicoRepository.class);
		pessoaRepository = mock(PessoaRepository.class);
		servicoRepository = mock(ServicoRepository.class);
		usuarioRepository = mock(UsuarioRepository.class);
		service = new VinculoPessoaServicoService(
				vinculoRepository,
				pessoaRepository,
				servicoRepository,
				new VinculoPessoaServicoMapper(),
				mock(AuditService.class),
				usuarioRepository,
				mock(GestacaoService.class));

		Pessoa pessoa = new Pessoa();
		pessoa.setId(10L);
		pessoa.setNome("Maria");
		pessoa.setDataNascimento(LocalDate.of(1990, 1, 1));

		Servico servico = new Servico();
		servico.setId(20L);
		servico.setNome("SCFV");
		servico.setAtivo(true);

		vinculoSuspenso = new VinculoPessoaServico();
		vinculoSuspenso.setId(30L);
		vinculoSuspenso.setPessoa(pessoa);
		vinculoSuspenso.setServico(servico);
		vinculoSuspenso.setDataEntrada(LocalDate.of(2026, 1, 10));
		vinculoSuspenso.setStatus(StatusVinculo.SUSPENSO);

		when(pessoaRepository.findById(10L)).thenReturn(Optional.of(pessoa));
		when(servicoRepository.findById(20L)).thenReturn(Optional.of(servico));
		when(vinculoRepository.findById(30L)).thenReturn(Optional.of(vinculoSuspenso));
		when(vinculoRepository.save(any(VinculoPessoaServico.class)))
				.thenAnswer(inv -> inv.getArgument(0));
		when(usuarioRepository.findById(99L)).thenReturn(Optional.of(new Usuario()));
	}

	@Test
	void criarComVinculoSuspensoExistenteRecusaOrientandoReativar() {
		when(vinculoRepository.existsByPessoaIdAndServicoIdAndStatus(10L, 20L, StatusVinculo.ATIVO))
				.thenReturn(false);
		when(vinculoRepository.existsByPessoaIdAndServicoIdAndStatus(10L, 20L, StatusVinculo.SUSPENSO))
				.thenReturn(true);

		VinculoPessoaServicoRequest request = new VinculoPessoaServicoRequest();
		request.setPessoaId(10L);
		request.setServicoId(20L);

		assertThatThrownBy(() -> service.vincular(request, 99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("vínculo suspenso")
				.hasMessageContaining("Reative o vínculo suspenso");
	}

	@Test
	void reativarVinculoSuspensoVoltaParaAtivo() {
		VinculoPessoaServicoResponse resultado = service.reativar(30L, 99L);

		assertThat(vinculoSuspenso.getStatus()).isEqualTo(StatusVinculo.ATIVO);
		assertThat(resultado.getStatus()).isEqualTo(StatusVinculo.ATIVO);
	}

	@Test
	void encerrarVinculoSuspensoDiretoCancelaComDataEMotivo() {
		VinculoDesligamentoRequest request = new VinculoDesligamentoRequest();
		request.setDataSaida(LocalDate.of(2026, 2, 1));
		request.setMotivoSaida("Mudou de município");

		VinculoPessoaServicoResponse resultado = service.desligar(30L, request, 99L);

		assertThat(vinculoSuspenso.getStatus()).isEqualTo(StatusVinculo.CANCELADO);
		assertThat(resultado.getStatus()).isEqualTo(StatusVinculo.CANCELADO);
		assertThat(resultado.getDataSaida()).isEqualTo(LocalDate.of(2026, 2, 1));
		assertThat(resultado.getMotivoSaida()).isEqualTo("Mudou de município");
	}
}
