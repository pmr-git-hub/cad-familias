package br.gov.pmr.cad_familias.service.familia;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import br.gov.pmr.cad_familias.domain.audit.AcaoAudit;
import br.gov.pmr.cad_familias.domain.usuario.Usuario;
import br.gov.pmr.cad_familias.excecao.UsuarioNaoEncontradoException;
import br.gov.pmr.cad_familias.repository.usuario.UsuarioRepository;
import br.gov.pmr.cad_familias.service.audit.AuditService;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.stereotype.Service;

import br.gov.pmr.cad_familias.dto.familia.FamiliaDTO;
import br.gov.pmr.cad_familias.domain.familia.Endereco;
import br.gov.pmr.cad_familias.domain.familia.Familia;
import br.gov.pmr.cad_familias.domain.familia.Pessoa;
import br.gov.pmr.cad_familias.excecao.FamiliaNaoEncontradaException;
import br.gov.pmr.cad_familias.mapper.familia.FamiliaMapper;
import br.gov.pmr.cad_familias.repository.familia.FamiliaRepository;
import jakarta.transaction.Transactional;

@Service
public class FamiliaService {

	private final FamiliaRepository repositorioFamilia;
	private final AuditService auditService;
	private final UsuarioRepository usuarioRepository;

	public FamiliaService(FamiliaRepository repositorioFamilia,AuditService auditService, UsuarioRepository usuarioRepository) {
		this.repositorioFamilia = repositorioFamilia;
		this.usuarioRepository = usuarioRepository;
		this.auditService = auditService;
	}

	public List<FamiliaDTO> listarFamilias() {
		return FamiliaMapper.listaFamiliasToListaFamiliasVO(repositorioFamilia.findAll());
	}

	public FamiliaDTO buscarPorId(Long id) {
		Familia familia = repositorioFamilia.findById(id)
				.orElseThrow(FamiliaNaoEncontradaException::new);
		return FamiliaMapper.familiaToFamiliaVo(familia);
	}

	@Transactional
	public FamiliaDTO salvar(FamiliaDTO familiaDTO, Long usuarioId) {
		Familia familia = FamiliaMapper.familiaVoToFamilia(familiaDTO);

		// Validação: exatamente uma pessoa de referência
		long countReferencias = familia.getMembrosDaFamilia().stream()
				.filter(Pessoa::isReferencia).count();
		if (countReferencias != 1) {
			throw new IllegalArgumentException("A família deve ter exatamente uma pessoa de referência.");
		}

		// Validação: pessoa de referência deve ter endereço
		Pessoa referencia = familia.getMembrosDaFamilia().stream()
				.filter(Pessoa::isReferencia)
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Pessoa de referência não encontrada."));

		if (referencia.getEndereco() == null || referencia.getEndereco().getLogradouro() == null) {
			throw new IllegalArgumentException("A pessoa de referência deve ter endereço preenchido.");
		}

		validarNomes(familia.getMembrosDaFamilia());

		// CPF opcional para todos; quando informado, valida e guarda só dígitos
		normalizarCpfs(familia.getMembrosDaFamilia());

		// Validação: pessoa de referência não tem parentesco
		referencia.setParentesco(null);

		// Auditoria
		familia.setCriadoPor(usuarioId);
		familia.getMembrosDaFamilia().forEach(membro -> {
			membro.setCriadoPor(usuarioId);
			if (membro.getNis() != null && membro.getNis().isEmpty()) {
				membro.setNis(null);
			}
		});

		// ✅ Salva
		Familia familiaSalva = repositorioFamilia.save(familia);

		// ✅ Converte para DTO
		FamiliaDTO resultado = FamiliaMapper.familiaToFamiliaVo(familiaSalva);

		// ✅ Registra auditoria (INSERT não tem "antes")
		Usuario usuario = usuarioRepository.findById(usuarioId)
				.orElseThrow(() -> new UsuarioNaoEncontradoException());

		auditService.registrar(
				"familia",
				familiaSalva.getId(),
				AcaoAudit.INSERT,
				null,         // ✅ dadosAntes = null (criação)
				resultado,    // ✅ dadosDepois = família criada
				usuario
		);

		return resultado;
	}


	@Transactional
	public FamiliaDTO editarFamilia(Long id, FamiliaDTO familiaEditar, Long usuarioId) {
		Familia familiaAtual = repositorioFamilia.findById(id)
				.orElseThrow(FamiliaNaoEncontradaException::new);

		Usuario usuario = usuarioRepository.findById(usuarioId)
				.orElseThrow(() -> new UsuarioNaoEncontradoException());

		FamiliaDTO estadoAnterior = FamiliaMapper.familiaToFamiliaVo(familiaAtual);

		if (familiaEditar.getCodigoCadunico() != null) {
			familiaAtual.setCodigoCadunico(familiaEditar.getCodigoCadunico());
		}
		if (familiaEditar.getSituacao() != null) {
			familiaAtual.setSituacao(familiaEditar.getSituacao());
		}

		List<Pessoa> inativados = new ArrayList<>();

		if (familiaEditar.getPessoaReferencia() != null) {
			Familia familiaConvertida = FamiliaMapper.familiaVoToFamilia(familiaEditar);
			List<Pessoa> novosMembros = familiaConvertida.getMembrosDaFamilia();

			long countReferencias = novosMembros.stream().filter(Pessoa::isReferencia).count();
			if (countReferencias != 1) {
				throw new IllegalArgumentException("A família deve ter exatamente uma pessoa de referência.");
			}

			Pessoa referenciaEditada = novosMembros.stream()
					.filter(Pessoa::isReferencia)
					.findFirst()
					.orElseThrow(() -> new IllegalArgumentException("Pessoa de referência não encontrada."));

			if (referenciaEditada.getEndereco() == null || referenciaEditada.getEndereco().getLogradouro() == null) {
				throw new IllegalArgumentException("A pessoa de referência deve ter endereço preenchido.");
			}
			validarNomes(novosMembros);

			// CPF opcional para todos; quando informado, valida e guarda só dígitos
			normalizarCpfs(novosMembros);

			referenciaEditada.setParentesco(null);

			Pessoa referenciaAtual = familiaAtual.getMembrosDaFamilia().stream()
					.filter(p -> p.isAtivo() && p.isReferencia())
					.findFirst()
					.orElseThrow(() -> new IllegalStateException("Família sem pessoa de referência."));

			atualizarDadosPessoa(referenciaAtual, referenciaEditada);
			referenciaAtual.setAtualizadoPor(usuarioId);

			// Membros ativos não referência, indexados por id (antes de adicionar novos)
			Map<Long, Pessoa> ativosPorId = familiaAtual.getMembrosDaFamilia().stream()
					.filter(p -> p.isAtivo() && !p.isReferencia())
					.collect(Collectors.toMap(Pessoa::getId, Function.identity()));

			Set<Long> idsRecebidos = new HashSet<>();

			for (Pessoa recebido : novosMembros) {
				if (recebido.isReferencia()) continue;

				if (recebido.getId() == null) {
					recebido.setFamilia(familiaAtual);
					recebido.setAtivo(true);
					recebido.setCriadoPor(usuarioId);
					familiaAtual.getMembrosDaFamilia().add(recebido);
					continue;
				}

				Pessoa existente = ativosPorId.get(recebido.getId());
				if (existente == null) {
					throw new IllegalArgumentException("Membro informado não pertence a esta família ou está inativo.");
				}
				if (!idsRecebidos.add(recebido.getId())) {
					throw new IllegalArgumentException("Membro informado mais de uma vez.");
				}
				atualizarDadosPessoa(existente, recebido);
				existente.setAtualizadoPor(usuarioId);
			}

			// Ausentes do payload: inativa (nunca apaga)
			ativosPorId.forEach((pessoaId, pessoa) -> {
				if (!idsRecebidos.contains(pessoaId)) {
					pessoa.setAtivo(false);
					pessoa.setInativadoEm(LocalDateTime.now());
					pessoa.setInativadoPor(usuarioId);
					pessoa.setAtualizadoPor(usuarioId);
					inativados.add(pessoa);
				}
			});
		}

		familiaAtual.setAtualizadoPor(usuarioId);
		Familia familiaSalva = repositorioFamilia.save(familiaAtual);
		FamiliaDTO estadoNovo = FamiliaMapper.familiaToFamiliaVo(familiaSalva);

		auditService.registrar("familia", familiaSalva.getId(), AcaoAudit.UPDATE,
				estadoAnterior, estadoNovo, usuario);

		// Um registro por pessoa inativada (sem repetir dados pessoais no log)
		inativados.forEach(p -> auditService.registrar(
				"pessoa",
				p.getId(),
				AcaoAudit.UPDATE,
				Map.of("ativo", true),
				Map.of("ativo", false, "inativadoPor", usuarioId),
				usuario));

		return estadoNovo;
	}




	// Nome é obrigatório para todas as pessoas da família: sem nome não há
	// como identificar a pessoa no cadastro, mesmo quando ela não tem CPF.
	private void validarNomes(List<Pessoa> pessoas) {
		for (Pessoa pessoa : pessoas) {
			if (pessoa.getNome() == null || pessoa.getNome().isBlank()) {
				throw new IllegalArgumentException(
						"Informe o nome de todas as pessoas da família.");
			}
			pessoa.setNome(pessoa.getNome().trim());
		}
	}

	// CPF é opcional para todas as pessoas da família, inclusive a referência:
	// cadastro socioassistencial não pode barrar quem está sem documento
	// (ex.: criança sem registro). Vazio vira null, para vários cadastros sem
	// CPF coexistirem com a unique. Quando informado, guarda só os dígitos e
	// precisa estar completo.
	private void normalizarCpfs(List<Pessoa> pessoas) {
		java.util.Set<String> cpfsInformados = new java.util.HashSet<>();
		for (Pessoa pessoa : pessoas) {
			String digitos = pessoa.getCpf() == null ? "" : pessoa.getCpf().replaceAll("\\D", "");
			if (digitos.isEmpty()) {
				pessoa.setCpf(null);
				continue;
			}
			String nome = pessoa.getNome() == null || pessoa.getNome().isBlank()
					? "um dos membros da família" : pessoa.getNome();
			if (digitos.length() != 11) {
				throw new IllegalArgumentException(
						"O CPF de " + nome + " está incompleto. Informe os 11 dígitos ou deixe o campo vazio.");
			}
			if (!cpfsInformados.add(digitos)) {
				throw new IllegalArgumentException("Já existe uma pessoa cadastrada com este CPF.");
			}
			pessoa.setCpf(digitos);
		}
	}

	private void atualizarDadosPessoa(Pessoa existente, Pessoa editada) {
		existente.setNome(editada.getNome());
		existente.setCpf(editada.getCpf());
		// nis null = campo não enviado na edição: preservar o valor gravado
		if (editada.getNis() != null) {
			existente.setNis(editada.getNis().isEmpty() ? null : editada.getNis());
		}
		existente.setTelefone(editada.getTelefone());
		existente.setSexo(editada.getSexo());
		existente.setParentesco(editada.getParentesco());
		existente.setRendaMensal(editada.getRendaMensal());
		existente.setDataNascimento(editada.getDataNascimento());
		existente.setNumeroRg(editada.getNumeroRg());
		existente.setOrgaoExpeditorRg(editada.getOrgaoExpeditorRg());
		existente.setDataExpedicaoRg(editada.getDataExpedicaoRg());

		if (existente.getEndereco() != null && editada.getEndereco() != null) {
			atualizarEndereco(existente.getEndereco(), editada.getEndereco());
		} else if (editada.getEndereco() != null) {
			existente.setEndereco(editada.getEndereco());
		}
	}

	private void atualizarEndereco(Endereco existente, Endereco editado) {
		existente.setLogradouro(editado.getLogradouro());
		existente.setNumero(editado.getNumero());
		existente.setBairro(editado.getBairro());
		existente.setCidade(editado.getCidade());
		existente.setUf(editado.getUf());
		existente.setCep(editado.getCep());
		existente.setPontoReferencia(editado.getPontoReferencia());
		if (editado.getLocalizacaoDomicilio() != null) {
			existente.setLocalizacaoDomicilio(editado.getLocalizacaoDomicilio());
		}
	}
}

