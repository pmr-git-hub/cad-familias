package br.gov.pmr.cad_familias.service.programa;

import br.gov.pmr.cad_familias.domain.audit.AcaoAudit;
import br.gov.pmr.cad_familias.domain.familia.Familia;
import br.gov.pmr.cad_familias.domain.programa.ProgramaSocial;
import br.gov.pmr.cad_familias.domain.programa.StatusVinculo;
import br.gov.pmr.cad_familias.domain.programa.VinculoFamiliaPrograma;
import br.gov.pmr.cad_familias.domain.usuario.Usuario;
import br.gov.pmr.cad_familias.dto.programa.VinculoDesligamentoRequest;
import br.gov.pmr.cad_familias.dto.programa.VinculoFamiliaProgramaRequest;
import br.gov.pmr.cad_familias.dto.programa.VinculoFamiliaProgramaResponse;
import br.gov.pmr.cad_familias.excecao.UsuarioNaoEncontradoException;
import br.gov.pmr.cad_familias.mapper.programa.VinculoFamiliaProgramaMapper;
import br.gov.pmr.cad_familias.repository.familia.FamiliaRepository;
import br.gov.pmr.cad_familias.repository.programa.ProgramaSocialRepository;
import br.gov.pmr.cad_familias.repository.programa.VinculoFamiliaProgramaRepository;
import br.gov.pmr.cad_familias.repository.usuario.UsuarioRepository;
import br.gov.pmr.cad_familias.service.audit.AuditService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VinculoFamiliaProgramaService {

    private final VinculoFamiliaProgramaRepository vinculoRepository;
    private final FamiliaRepository familiaRepository;
    private final ProgramaSocialRepository programaRepository;
    private final VinculoFamiliaProgramaMapper mapper;
    private final AuditService auditService;
    private final UsuarioRepository usuarioRepository;

    public VinculoFamiliaProgramaService(
            VinculoFamiliaProgramaRepository vinculoRepository,
            FamiliaRepository familiaRepository,
            ProgramaSocialRepository programaRepository,
            VinculoFamiliaProgramaMapper mapper,
            AuditService auditService,
            UsuarioRepository usuarioRepository
    ) {
        this.vinculoRepository = vinculoRepository;
        this.familiaRepository = familiaRepository;
        this.programaRepository = programaRepository;
        this.mapper = mapper;
        this.auditService = auditService;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public VinculoFamiliaProgramaResponse vincular(VinculoFamiliaProgramaRequest request, Long usuarioId) {
        Familia familia = familiaRepository.findById(request.getFamiliaId())
                .orElseThrow(() -> new EntityNotFoundException("Família não encontrada: " + request.getFamiliaId()));

        ProgramaSocial programa = programaRepository.findById(request.getProgramaId())
                .orElseThrow(() -> new EntityNotFoundException("Programa social não encontrado: " + request.getProgramaId()));

        if (!programa.isAtivo()) {
            throw new IllegalArgumentException("Não é possível vincular a um programa inativo: " + programa.getNome());
        }

        if (vinculoRepository.existsByFamiliaIdAndProgramaIdAndStatus(
                request.getFamiliaId(), request.getProgramaId(), StatusVinculo.ATIVO)) {
            throw new IllegalArgumentException(
                    "Família já possui vínculo ativo com o programa: " + programa.getNome()
            );
        }

        if (vinculoRepository.existsByFamiliaIdAndProgramaIdAndStatus(
                request.getFamiliaId(), request.getProgramaId(), StatusVinculo.SUSPENSO)) {
            throw new IllegalArgumentException(
                    "Família já possui vínculo suspenso com o programa: " + programa.getNome()
                            + ". Reative o vínculo suspenso em vez de criar um novo."
            );
        }

        VinculoFamiliaPrograma entity = mapper.toEntity(request, familia, programa);
        entity.setCriadoPor(usuarioId);

        // ✅ Salva
        VinculoFamiliaPrograma entitySalva = vinculoRepository.save(entity);

        // ✅ Converte
        VinculoFamiliaProgramaResponse resultado = mapper.toResponse(entitySalva);

        // ✅ Auditoria (INSERT)
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException());

        auditService.registrar(
                "vinculo_familia_programa",
                entitySalva.getId(),
                AcaoAudit.INSERT,
                null,
                resultado,
                usuario
        );

        return resultado;
    }

    @Transactional
    public VinculoFamiliaProgramaResponse desligar(Long vinculoId, VinculoDesligamentoRequest request, Long usuarioId) {
        VinculoFamiliaPrograma entity = vinculoRepository.findById(vinculoId)
                .orElseThrow(() -> new EntityNotFoundException("Vínculo não encontrado: " + vinculoId));

        // ✅ Estado ANTES
        VinculoFamiliaProgramaResponse estadoAnterior = mapper.toResponse(entity);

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
        VinculoFamiliaPrograma entitySalva = vinculoRepository.save(entity);

        // ✅ Estado DEPOIS
        VinculoFamiliaProgramaResponse estadoNovo = mapper.toResponse(entitySalva);

        // ✅ Auditoria
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException());

        auditService.registrar(
                "vinculo_familia_programa",
                entitySalva.getId(),
                AcaoAudit.UPDATE,
                estadoAnterior,
                estadoNovo,
                usuario
        );

        return estadoNovo;
    }

    @Transactional
    public VinculoFamiliaProgramaResponse suspender(Long vinculoId, Long usuarioId) {
        VinculoFamiliaPrograma entity = vinculoRepository.findById(vinculoId)
                .orElseThrow(() -> new EntityNotFoundException("Vínculo não encontrado: " + vinculoId));

        // ✅ Estado ANTES
        VinculoFamiliaProgramaResponse estadoAnterior = mapper.toResponse(entity);

        if (entity.getStatus() != StatusVinculo.ATIVO) {
            throw new IllegalArgumentException("Somente vínculos ativos podem ser suspensos. Status atual: " + entity.getStatus());
        }

        entity.setStatus(StatusVinculo.SUSPENSO);
        entity.setAtualizadoPor(usuarioId);

        // ✅ Salva
        VinculoFamiliaPrograma entitySalva = vinculoRepository.save(entity);

        // ✅ Estado DEPOIS
        VinculoFamiliaProgramaResponse estadoNovo = mapper.toResponse(entitySalva);

        // ✅ Auditoria
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException());

        auditService.registrar(
                "vinculo_familia_programa",
                entitySalva.getId(),
                AcaoAudit.UPDATE,
                estadoAnterior,
                estadoNovo,
                usuario
        );

        return estadoNovo;
    }

    @Transactional
    public VinculoFamiliaProgramaResponse reativar(Long vinculoId, Long usuarioId) {
        VinculoFamiliaPrograma entity = vinculoRepository.findById(vinculoId)
                .orElseThrow(() -> new EntityNotFoundException("Vínculo não encontrado: " + vinculoId));

        // ✅ Estado ANTES
        VinculoFamiliaProgramaResponse estadoAnterior = mapper.toResponse(entity);

        if (entity.getStatus() != StatusVinculo.SUSPENSO) {
            throw new IllegalArgumentException("Somente vínculos suspensos podem ser reativados. Status atual: " + entity.getStatus());
        }

        entity.setStatus(StatusVinculo.ATIVO);
        entity.setDataSaida(null);
        entity.setMotivoSaida(null);
        entity.setAtualizadoPor(usuarioId);

        // ✅ Salva
        VinculoFamiliaPrograma entitySalva = vinculoRepository.save(entity);

        // ✅ Estado DEPOIS
        VinculoFamiliaProgramaResponse estadoNovo = mapper.toResponse(entitySalva);

        // ✅ Auditoria
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException());

        auditService.registrar(
                "vinculo_familia_programa",
                entitySalva.getId(),
                AcaoAudit.UPDATE,
                estadoAnterior,
                estadoNovo,
                usuario
        );

        return estadoNovo;
    }

    @Transactional(readOnly = true)
    public VinculoFamiliaProgramaResponse buscarPorId(Long id) {
        VinculoFamiliaPrograma entity = vinculoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vínculo não encontrado: " + id));
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<VinculoFamiliaProgramaResponse> listarPorFamilia(Long familiaId) {
        return vinculoRepository.findByFamiliaId(familiaId)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VinculoFamiliaProgramaResponse> listarAtivosPorFamilia(Long familiaId) {
        return vinculoRepository.findByFamiliaIdAndStatus(familiaId, StatusVinculo.ATIVO)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VinculoFamiliaProgramaResponse> listarPorPrograma(Long programaId) {
        return vinculoRepository.findByProgramaId(programaId)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VinculoFamiliaProgramaResponse> listarAtivosPorPrograma(Long programaId) {
        return vinculoRepository.findByProgramaIdAndStatus(programaId, StatusVinculo.ATIVO)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }
}
