package br.gov.pmr.cad_familias.service.servico;

import br.gov.pmr.cad_familias.domain.audit.AcaoAudit;
import br.gov.pmr.cad_familias.domain.familia.Pessoa;
import br.gov.pmr.cad_familias.domain.gestacao.Gestacao;
import br.gov.pmr.cad_familias.domain.programa.StatusVinculo;
import br.gov.pmr.cad_familias.domain.servico.Servico;
import br.gov.pmr.cad_familias.domain.servico.TipoAcompanhamento;
import br.gov.pmr.cad_familias.domain.servico.VinculoPessoaServico;
import br.gov.pmr.cad_familias.domain.usuario.Usuario;
import br.gov.pmr.cad_familias.dto.gestacao.GestacaoRespostaDTO;
import br.gov.pmr.cad_familias.dto.gestacao.VinculoComGestacaoRespostaDTO;
import br.gov.pmr.cad_familias.dto.programa.VinculoDesligamentoRequest;
import br.gov.pmr.cad_familias.dto.servico.*;
import br.gov.pmr.cad_familias.excecao.UsuarioNaoEncontradoException;
import br.gov.pmr.cad_familias.mapper.servico.VinculoPessoaServicoMapper;
import br.gov.pmr.cad_familias.repository.familia.PessoaRepository;
import br.gov.pmr.cad_familias.repository.servico.ServicoRepository;
import br.gov.pmr.cad_familias.repository.servico.VinculoPessoaServicoRepository;
import br.gov.pmr.cad_familias.repository.usuario.UsuarioRepository;
import br.gov.pmr.cad_familias.service.audit.AuditService;
import br.gov.pmr.cad_familias.service.gestacao.GestacaoService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VinculoPessoaServicoService {

    private final VinculoPessoaServicoRepository vinculoRepository;
    private final PessoaRepository pessoaRepository;
    private final ServicoRepository servicoRepository;
    private final VinculoPessoaServicoMapper mapper;
    private final AuditService auditService;
    private final UsuarioRepository usuarioRepository;
    private final GestacaoService gestacaoService;

    public VinculoPessoaServicoService(
            VinculoPessoaServicoRepository vinculoRepository,
            PessoaRepository pessoaRepository,
            ServicoRepository servicoRepository,
            VinculoPessoaServicoMapper mapper,
            AuditService auditService,
            UsuarioRepository usuarioRepository,
            GestacaoService gestacaoService
    ) {
        this.vinculoRepository = vinculoRepository;
        this.pessoaRepository = pessoaRepository;
        this.servicoRepository = servicoRepository;
        this.mapper = mapper;
        this.auditService = auditService;
        this.usuarioRepository = usuarioRepository;
        this.gestacaoService = gestacaoService;
    }

    @Transactional
    public VinculoComGestacaoRespostaDTO vincular(VinculoPessoaServicoRequest request, Long usuarioId) {
        Pessoa pessoa = pessoaRepository.findById(request.getPessoaId())
                .orElseThrow(() -> new EntityNotFoundException("Pessoa não encontrada: " + request.getPessoaId()));

        Servico servico = servicoRepository.findById(request.getServicoId())
                .orElseThrow(() -> new EntityNotFoundException("Serviço não encontrado: " + request.getServicoId()));

        if (!servico.isAtivo()) {
            throw new IllegalArgumentException("Não é possível vincular a um serviço inativo: " + servico.getNome());
        }

        if (vinculoRepository.existsByPessoaIdAndServicoIdAndStatus(
                request.getPessoaId(), request.getServicoId(), StatusVinculo.ATIVO)) {
            throw new IllegalArgumentException(
                    "Pessoa já possui vínculo ativo com o serviço: " + servico.getNome()
            );
        }

        if (vinculoRepository.existsByPessoaIdAndServicoIdAndStatus(
                request.getPessoaId(), request.getServicoId(), StatusVinculo.SUSPENSO)) {
            throw new IllegalArgumentException(
                    "Pessoa já possui vínculo suspenso com o serviço: " + servico.getNome()
                            + ". Reative o vínculo suspenso em vez de criar um novo."
            );
        }

        if (servico.getFaixaEtariaMin() != null || servico.getFaixaEtariaMax() != null) {
            int idade = pessoa.getIdade();
            if (servico.getFaixaEtariaMin() != null && idade < servico.getFaixaEtariaMin()) {
                throw new IllegalArgumentException(
                        "Pessoa não atende à idade mínima (" + servico.getFaixaEtariaMin() + " anos) do serviço"
                );
            }
            if (servico.getFaixaEtariaMax() != null && idade > servico.getFaixaEtariaMax()) {
                throw new IllegalArgumentException(
                        "Pessoa excede a idade máxima (" + servico.getFaixaEtariaMax() + " anos) do serviço"
                );
            }
        }

        VinculoPessoaServico entity = mapper.toEntity(request, pessoa, servico);
        entity.setCriadoPor(usuarioId);

        VinculoPessoaServico entitySalva = vinculoRepository.save(entity);
        VinculoPessoaServicoResponse resultado = mapper.toResponse(entitySalva);

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(UsuarioNaoEncontradoException::new);

        auditService.registrar(
                "vinculo_pessoa_servico",
                entitySalva.getId(),
                AcaoAudit.INSERT,
                null,
                resultado,
                usuario
        );

        // ─── Fluxo especial por tipo de serviço ──────────────────────────────────
        GestacaoRespostaDTO gestacaoDTO = null;
        List<String> alertas = new ArrayList<>();

        if (servico.getTipoAcompanhamento() == TipoAcompanhamento.GESTACAO) {
            Gestacao gestacao = gestacaoService.criarAutomaticamente(entitySalva, usuarioId);
            gestacaoDTO = GestacaoRespostaDTO.fromEntity(gestacao);
            alertas.add("Acompanhamento de gestação iniciado automaticamente.");

            if (pessoa.getIdade() < 18) {
                alertas.add("ATENÇÃO: gestante menor de idade — verificar medidas de proteção.");
            }
        }

        return new VinculoComGestacaoRespostaDTO(resultado, gestacaoDTO, alertas);
    }


    @Transactional
    public VinculoLoteRespostaDTO vincularEmLote(VinculoPessoaServicoLoteRequest request, Long usuarioId) {
        List<VinculoComGestacaoRespostaDTO> sucesso = new ArrayList<>();
        List<VinculoLoteFalhaDTO> falhas = new ArrayList<>();

        for (Long pessoaId : request.getPessoaIds()) {
            try {
                VinculoPessoaServicoRequest individual = new VinculoPessoaServicoRequest();
                individual.setPessoaId(pessoaId);
                individual.setServicoId(request.getServicoId());
                individual.setDataEntrada(request.getDataEntrada());

                // executa em transação independente para não derrubar o lote todo
                VinculoComGestacaoRespostaDTO resultado = vincularIndividualIsolado(individual, usuarioId);
                sucesso.add(resultado);
            } catch (Exception e) {
                String nomePessoa = pessoaRepository.findById(pessoaId)
                        .map(Pessoa::getNome)
                        .orElse("Pessoa #" + pessoaId);
                falhas.add(new VinculoLoteFalhaDTO(pessoaId, nomePessoa, e.getMessage()));
            }
        }

        return new VinculoLoteRespostaDTO(sucesso, falhas);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public VinculoComGestacaoRespostaDTO vincularIndividualIsolado(VinculoPessoaServicoRequest request, Long usuarioId) {
        return vincular(request, usuarioId);
    }


    @Transactional
    public VinculoPessoaServicoResponse desligar(Long vinculoId, VinculoDesligamentoRequest request, Long usuarioId) {
        VinculoPessoaServico entity = vinculoRepository.findById(vinculoId)
                .orElseThrow(() -> new EntityNotFoundException("Vínculo não encontrado: " + vinculoId));

        VinculoPessoaServicoResponse estadoAnterior = mapper.toResponse(entity);

        if (entity.getStatus() == StatusVinculo.CANCELADO) {
            throw new IllegalArgumentException("Somente vínculos ativos ou suspensos podem ser desligados. Status atual: " + entity.getStatus());
        }

        if (request.getDataSaida().isBefore(entity.getDataEntrada())) {
            throw new IllegalArgumentException("Data de saída não pode ser anterior à data de entrada");
        }

        entity.setDataSaida(request.getDataSaida());
        entity.setMotivoSaida(request.getMotivoSaida());
        entity.setStatus(request.getStatus() != null ? request.getStatus() : StatusVinculo.CANCELADO);
        entity.setAtualizadoPor(usuarioId);

        // ✅ Salva
        VinculoPessoaServico entitySalva = vinculoRepository.save(entity);

        // ✅ Estado DEPOIS
        VinculoPessoaServicoResponse estadoNovo = mapper.toResponse(entitySalva);

        // ✅ Auditoria
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException());

        auditService.registrar(
                "vinculo_pessoa_servico",
                entitySalva.getId(),
                AcaoAudit.UPDATE,
                estadoAnterior,
                estadoNovo,
                usuario
        );

        return estadoNovo;
    }

    @Transactional
    public VinculoPessoaServicoResponse suspender(Long vinculoId, Long usuarioId) {
        VinculoPessoaServico entity = vinculoRepository.findById(vinculoId)
                .orElseThrow(() -> new EntityNotFoundException("Vínculo não encontrado: " + vinculoId));

        // ✅ Estado ANTES
        VinculoPessoaServicoResponse estadoAnterior = mapper.toResponse(entity);

        if (entity.getStatus() != StatusVinculo.ATIVO) {
            throw new IllegalArgumentException("Somente vínculos ativos podem ser suspensos. Status atual: " + entity.getStatus());
        }

        entity.setStatus(StatusVinculo.SUSPENSO);
        entity.setAtualizadoPor(usuarioId);

        // ✅ Salva
        VinculoPessoaServico entitySalva = vinculoRepository.save(entity);

        // ✅ Estado DEPOIS
        VinculoPessoaServicoResponse estadoNovo = mapper.toResponse(entitySalva);

        // ✅ Auditoria
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException());

        auditService.registrar(
                "vinculo_pessoa_servico",
                entitySalva.getId(),
                AcaoAudit.UPDATE,
                estadoAnterior,
                estadoNovo,
                usuario
        );

        return estadoNovo;
    }

    @Transactional
    public VinculoPessoaServicoResponse reativar(Long vinculoId, Long usuarioId) {
        VinculoPessoaServico entity = vinculoRepository.findById(vinculoId)
                .orElseThrow(() -> new EntityNotFoundException("Vínculo não encontrado: " + vinculoId));

        // ✅ Estado ANTES
        VinculoPessoaServicoResponse estadoAnterior = mapper.toResponse(entity);

        if (entity.getStatus() != StatusVinculo.SUSPENSO) {
            throw new IllegalArgumentException("Somente vínculos suspensos podem ser reativados. Status atual: " + entity.getStatus());
        }

        entity.setStatus(StatusVinculo.ATIVO);
        entity.setDataSaida(null);
        entity.setMotivoSaida(null);
        entity.setAtualizadoPor(usuarioId);

        // ✅ Salva
        VinculoPessoaServico entitySalva = vinculoRepository.save(entity);

        // ✅ Estado DEPOIS
        VinculoPessoaServicoResponse estadoNovo = mapper.toResponse(entitySalva);

        // ✅ Auditoria
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException());

        auditService.registrar(
                "vinculo_pessoa_servico",
                entitySalva.getId(),
                AcaoAudit.UPDATE,
                estadoAnterior,
                estadoNovo,
                usuario
        );

        return estadoNovo;
    }

    @Transactional(readOnly = true)
    public VinculoPessoaServicoResponse buscarPorId(Long id) {
        VinculoPessoaServico entity = vinculoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vínculo não encontrado: " + id));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<VinculoPessoaServicoResponse> listarPorPessoa(Long pessoaId) {
        return vinculoRepository.findByPessoaId(pessoaId)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VinculoPessoaServicoResponse> listarAtivosPorPessoa(Long pessoaId) {
        return vinculoRepository.findByPessoaIdAndStatus(pessoaId, StatusVinculo.ATIVO)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VinculoPessoaServicoResponse> listarPorServico(Long servicoId) {
        return vinculoRepository.findByServicoId(servicoId)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VinculoPessoaServicoResponse> listarAtivosPorServico(Long servicoId) {
        return vinculoRepository.findByServicoIdAndStatus(servicoId, StatusVinculo.ATIVO)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }
}
