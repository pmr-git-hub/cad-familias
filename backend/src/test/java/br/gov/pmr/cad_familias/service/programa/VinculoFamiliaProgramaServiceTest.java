package br.gov.pmr.cad_familias.service.programa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.gov.pmr.cad_familias.domain.familia.Familia;
import br.gov.pmr.cad_familias.domain.programa.ProgramaSocial;
import br.gov.pmr.cad_familias.domain.programa.StatusVinculo;
import br.gov.pmr.cad_familias.domain.programa.VinculoFamiliaPrograma;
import br.gov.pmr.cad_familias.domain.usuario.Usuario;
import br.gov.pmr.cad_familias.dto.programa.VinculoDesligamentoRequest;
import br.gov.pmr.cad_familias.dto.programa.VinculoFamiliaProgramaRequest;
import br.gov.pmr.cad_familias.dto.programa.VinculoFamiliaProgramaResponse;
import br.gov.pmr.cad_familias.mapper.programa.VinculoFamiliaProgramaMapper;
import br.gov.pmr.cad_familias.repository.familia.FamiliaRepository;
import br.gov.pmr.cad_familias.repository.programa.ProgramaSocialRepository;
import br.gov.pmr.cad_familias.repository.programa.VinculoFamiliaProgramaRepository;
import br.gov.pmr.cad_familias.repository.usuario.UsuarioRepository;
import br.gov.pmr.cad_familias.service.audit.AuditService;

class VinculoFamiliaProgramaServiceTest {

	private VinculoFamiliaProgramaRepository vinculoRepository;
	private FamiliaRepository familiaRepository;
	private ProgramaSocialRepository programaRepository;
	private UsuarioRepository usuarioRepository;
	private VinculoFamiliaProgramaService service;
	private VinculoFamiliaPrograma vinculoSuspenso;

	@BeforeEach
	void setUp() {
		vinculoRepository = mock(VinculoFamiliaProgramaRepository.class);
		familiaRepository = mock(FamiliaRepository.class);
		programaRepository = mock(ProgramaSocialRepository.class);
		usuarioRepository = mock(UsuarioRepository.class);
		service = new VinculoFamiliaProgramaService(
				vinculoRepository,
				familiaRepository,
				programaRepository,
				new VinculoFamiliaProgramaMapper(),
				mock(AuditService.class),
				usuarioRepository);

		Familia familia = new Familia();
		familia.setId(10L);

		ProgramaSocial programa = new ProgramaSocial();
		programa.setId(20L);
		programa.setNome("Bolsa Família");
		programa.setAtivo(true);

		vinculoSuspenso = new VinculoFamiliaPrograma();
		vinculoSuspenso.setId(30L);
		vinculoSuspenso.setFamilia(familia);
		vinculoSuspenso.setPrograma(programa);
		vinculoSuspenso.setDataEntrada(LocalDate.of(2026, 1, 10));
		vinculoSuspenso.setStatus(StatusVinculo.SUSPENSO);

		when(familiaRepository.findById(10L)).thenReturn(Optional.of(familia));
		when(programaRepository.findById(20L)).thenReturn(Optional.of(programa));
		when(vinculoRepository.findById(30L)).thenReturn(Optional.of(vinculoSuspenso));
		when(vinculoRepository.save(any(VinculoFamiliaPrograma.class)))
				.thenAnswer(inv -> inv.getArgument(0));
		when(usuarioRepository.findById(99L)).thenReturn(Optional.of(new Usuario()));
	}

	@Test
	void criarComVinculoSuspensoExistenteRecusaOrientandoReativar() {
		when(vinculoRepository.existsByFamiliaIdAndProgramaIdAndStatus(10L, 20L, StatusVinculo.ATIVO))
				.thenReturn(false);
		when(vinculoRepository.existsByFamiliaIdAndProgramaIdAndStatus(10L, 20L, StatusVinculo.SUSPENSO))
				.thenReturn(true);

		VinculoFamiliaProgramaRequest request = new VinculoFamiliaProgramaRequest();
		request.setFamiliaId(10L);
		request.setProgramaId(20L);

		assertThatThrownBy(() -> service.vincular(request, 99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("vínculo suspenso")
				.hasMessageContaining("Reative o vínculo suspenso");
	}

	@Test
	void reativarVinculoSuspensoVoltaParaAtivo() {
		VinculoFamiliaProgramaResponse resultado = service.reativar(30L, 99L);

		assertThat(vinculoSuspenso.getStatus()).isEqualTo(StatusVinculo.ATIVO);
		assertThat(resultado.getStatus()).isEqualTo(StatusVinculo.ATIVO);
	}

	@Test
	void encerrarVinculoSuspensoDiretoCancelaComDataEMotivo() {
		VinculoDesligamentoRequest request = new VinculoDesligamentoRequest();
		request.setDataSaida(LocalDate.of(2026, 2, 1));
		request.setMotivoSaida("Família saiu do programa");

		VinculoFamiliaProgramaResponse resultado = service.desligar(30L, request, 99L);

		assertThat(vinculoSuspenso.getStatus()).isEqualTo(StatusVinculo.CANCELADO);
		assertThat(resultado.getStatus()).isEqualTo(StatusVinculo.CANCELADO);
		assertThat(resultado.getDataSaida()).isEqualTo(LocalDate.of(2026, 2, 1));
		assertThat(resultado.getMotivoSaida()).isEqualTo("Família saiu do programa");
	}
}
