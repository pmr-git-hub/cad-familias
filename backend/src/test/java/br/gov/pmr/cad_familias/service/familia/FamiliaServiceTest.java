package br.gov.pmr.cad_familias.service.familia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.gov.pmr.cad_familias.domain.familia.Endereco;
import br.gov.pmr.cad_familias.domain.familia.Familia;
import br.gov.pmr.cad_familias.domain.familia.LocalizacaoDomicilio;
import br.gov.pmr.cad_familias.domain.familia.Pessoa;
import br.gov.pmr.cad_familias.domain.familia.Sexo;
import br.gov.pmr.cad_familias.domain.familia.SituacaoFamilia;
import br.gov.pmr.cad_familias.domain.usuario.Usuario;
import br.gov.pmr.cad_familias.dto.familia.EnderecoDTO;
import br.gov.pmr.cad_familias.dto.familia.FamiliaDTO;
import br.gov.pmr.cad_familias.dto.familia.PessoaDTO;
import br.gov.pmr.cad_familias.repository.familia.FamiliaRepository;
import br.gov.pmr.cad_familias.repository.usuario.UsuarioRepository;
import br.gov.pmr.cad_familias.service.audit.AuditService;

class FamiliaServiceTest {

	private FamiliaRepository repositorioFamilia;
	private UsuarioRepository usuarioRepository;
	private FamiliaService service;
	private Familia familiaAtual;
	private Pessoa referenciaAtual;

	@BeforeEach
	void setUp() {
		repositorioFamilia = mock(FamiliaRepository.class);
		usuarioRepository = mock(UsuarioRepository.class);
		service = new FamiliaService(repositorioFamilia, mock(AuditService.class), usuarioRepository);

		Endereco endereco = new Endereco();
		endereco.setLogradouro("Rua A");
		endereco.setLocalizacaoDomicilio(LocalizacaoDomicilio.ZONA_RURAL);

		referenciaAtual = new Pessoa();
		referenciaAtual.setId(10L);
		referenciaAtual.setNome("Maria");
		referenciaAtual.setCpf("12345678901");
		referenciaAtual.setNis("12345678901");
		referenciaAtual.setDataNascimento(LocalDate.of(1990, 1, 1));
		referenciaAtual.setReferencia(true);
		referenciaAtual.setAtivo(true);
		referenciaAtual.setEndereco(endereco);

		familiaAtual = new Familia();
		familiaAtual.setId(1L);
		familiaAtual.setSituacao(SituacaoFamilia.ATIVA);
		familiaAtual.setMembrosDaFamilia(new ArrayList<>(List.of(referenciaAtual)));
		referenciaAtual.setFamilia(familiaAtual);

		when(repositorioFamilia.findById(1L)).thenReturn(Optional.of(familiaAtual));
		when(repositorioFamilia.save(any(Familia.class))).thenAnswer(inv -> inv.getArgument(0));
		when(usuarioRepository.findById(99L)).thenReturn(Optional.of(new Usuario()));
	}

	private FamiliaDTO payloadEdicao(String nis, LocalizacaoDomicilio localizacao) {
		EnderecoDTO endereco = new EnderecoDTO();
		endereco.setLogradouro("Rua A");
		endereco.setLocalizacaoDomicilio(localizacao);

		PessoaDTO referencia = new PessoaDTO();
		referencia.setId(10L);
		referencia.setNome("Maria Silva");
		referencia.setCpf("12345678901");
		referencia.setNis(nis);
		referencia.setSexo(Sexo.FEMININO);
		referencia.setDataNascimento(LocalDate.of(1990, 1, 1));
		referencia.setReferencia(true);
		referencia.setEndereco(endereco);

		FamiliaDTO dto = new FamiliaDTO();
		dto.setPessoaReferencia(referencia);
		dto.setMembrosDaFamilia(List.of());
		dto.setSituacao(SituacaoFamilia.ATIVA);
		return dto;
	}

	@Test
	void criarComNisERelerPreservaValor() {
		Familia[] salva = new Familia[1];
		when(repositorioFamilia.save(any(Familia.class))).thenAnswer(inv -> {
			salva[0] = inv.getArgument(0);
			salva[0].setId(2L);
			return salva[0];
		});
		when(repositorioFamilia.findById(2L)).thenAnswer(inv -> Optional.of(salva[0]));

		FamiliaDTO payload = payloadEdicao("12345678901", LocalizacaoDomicilio.ZONA_URBANA);
		payload.getPessoaReferencia().setId(null);

		FamiliaDTO criada = service.salvar(payload, 99L);
		FamiliaDTO relida = service.buscarPorId(2L);

		assertThat(criada.getPessoaReferencia().getNis()).isEqualTo("12345678901");
		assertThat(relida.getPessoaReferencia().getNis()).isEqualTo("12345678901");
	}

	@Test
	void criarSemCpfDaReferenciaEDoMembroAceita() {
		FamiliaDTO payload = payloadEdicao("12345678901", LocalizacaoDomicilio.ZONA_URBANA);
		payload.getPessoaReferencia().setId(null);
		payload.getPessoaReferencia().setCpf("");

		PessoaDTO membro = new PessoaDTO();
		membro.setNome("Ana Silva");
		membro.setDataNascimento(LocalDate.of(2018, 9, 20));
		payload.setMembrosDaFamilia(List.of(membro));

		FamiliaDTO criada = service.salvar(payload, 99L);

		assertThat(criada.getPessoaReferencia().getCpf()).isNull();
		assertThat(criada.getMembrosDaFamilia()).hasSize(1);
		assertThat(criada.getMembrosDaFamilia().get(0).getCpf()).isNull();
	}

	@Test
	void editarApagandoCpfGravaNull() {
		FamiliaDTO payload = payloadEdicao("12345678901", LocalizacaoDomicilio.ZONA_URBANA);
		payload.getPessoaReferencia().setCpf(null);

		service.editarFamilia(1L, payload, 99L);

		assertThat(referenciaAtual.getCpf()).isNull();
	}

	@Test
	void criarComCpfIncompletoRecusa() {
		FamiliaDTO payload = payloadEdicao("12345678901", LocalizacaoDomicilio.ZONA_URBANA);
		payload.getPessoaReferencia().setId(null);
		payload.getPessoaReferencia().setCpf("123.456");

		assertThatThrownBy(() -> service.salvar(payload, 99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("O CPF de Maria Silva está incompleto");
	}

	@Test
	void criarComCpfDuplicadoNaFamiliaRecusa() {
		FamiliaDTO payload = payloadEdicao("12345678901", LocalizacaoDomicilio.ZONA_URBANA);
		payload.getPessoaReferencia().setId(null);

		PessoaDTO membro = new PessoaDTO();
		membro.setNome("Ana Silva");
		membro.setCpf("123.456.789-01");
		membro.setDataNascimento(LocalDate.of(2018, 9, 20));
		payload.setMembrosDaFamilia(List.of(membro));

		assertThatThrownBy(() -> service.salvar(payload, 99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Já existe uma pessoa cadastrada com este CPF.");
	}

	@Test
	void editarSemNisNoPayloadPreservaNisGravado() {
		FamiliaDTO resultado = service.editarFamilia(1L, payloadEdicao(null, LocalizacaoDomicilio.ZONA_URBANA), 99L);

		assertThat(referenciaAtual.getNis()).isEqualTo("12345678901");
		assertThat(resultado.getPessoaReferencia().getNis()).isEqualTo("12345678901");
	}

	@Test
	void editarComNisAtualizaValor() {
		service.editarFamilia(1L, payloadEdicao("10987654321", LocalizacaoDomicilio.ZONA_URBANA), 99L);

		assertThat(referenciaAtual.getNis()).isEqualTo("10987654321");
	}

	@Test
	void editarGravaLocalizacaoEnviada() {
		FamiliaDTO resultado = service.editarFamilia(1L, payloadEdicao("12345678901", LocalizacaoDomicilio.ZONA_URBANA), 99L);

		assertThat(referenciaAtual.getEndereco().getLocalizacaoDomicilio())
				.isEqualTo(LocalizacaoDomicilio.ZONA_URBANA);
		assertThat(resultado.getPessoaReferencia().getEndereco().getLocalizacaoDomicilio())
				.isEqualTo(LocalizacaoDomicilio.ZONA_URBANA);
	}

	@Test
	void editarSemLocalizacaoPreservaValorGravado() {
		service.editarFamilia(1L, payloadEdicao("12345678901", null), 99L);

		assertThat(referenciaAtual.getEndereco().getLocalizacaoDomicilio())
				.isEqualTo(LocalizacaoDomicilio.ZONA_RURAL);
	}

	@Test
	void criarComMembroSemNomeRecusa() {
		FamiliaDTO payload = payloadEdicao("12345678901", LocalizacaoDomicilio.ZONA_URBANA);
		payload.getPessoaReferencia().setId(null);

		PessoaDTO membro = new PessoaDTO();
		membro.setNome("  ");
		membro.setDataNascimento(LocalDate.of(2018, 9, 20));
		payload.setMembrosDaFamilia(List.of(membro));

		assertThatThrownBy(() -> service.salvar(payload, 99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Informe o nome de todas as pessoas da família.");
	}

	@Test
	void editarComReferenciaSemNomeRecusa() {
		FamiliaDTO payload = payloadEdicao("12345678901", LocalizacaoDomicilio.ZONA_URBANA);
		payload.getPessoaReferencia().setNome("");

		assertThatThrownBy(() -> service.editarFamilia(1L, payload, 99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Informe o nome de todas as pessoas da família.");
	}
}
