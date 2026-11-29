package com.residuos.lixoeletronico.service;

import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoMapper;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.CentroAvaliavelResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.model.Avaliacao;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.repository.AvaliacaoRepository;
import com.residuos.lixoeletronico.repository.EmpresaRepository;
<<<<<<< Updated upstream
import com.residuos.lixoeletronico.repository.UsuarioRepository;
=======
import com.residuos.lixoeletronico.repository.LoteResiduoRepository;
import com.residuos.lixoeletronico.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
>>>>>>> Stashed changes
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

<<<<<<< Updated upstream
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

=======
>>>>>>> Stashed changes
@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
<<<<<<< Updated upstream

    public AvaliacaoService(
            AvaliacaoRepository avaliacaoRepository,
            EmpresaRepository empresaRepository,
            UsuarioRepository usuarioRepository
=======
    private final LoteResiduoRepository loteResiduoRepository;

    public AvaliacaoService(
        AvaliacaoRepository avaliacaoRepository,
        EmpresaRepository empresaRepository,
        UsuarioRepository usuarioRepository,
        LoteResiduoRepository loteResiduoRepository
>>>>>>> Stashed changes
    ) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
<<<<<<< Updated upstream
    }

    @Transactional
    public AvaliacaoResponse registrarAvaliacao(Long empresaId, AvaliacaoCreateRequest request) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa não encontrada com o ID: " + empresaId));
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado com o ID: " + request.usuarioId()
                ));

        Optional<Avaliacao> existente = avaliacaoRepository.findByEmpresaIdAndUsuarioId(empresaId, usuario.getId());
        Avaliacao avaliacao;
        if (existente.isPresent()) {
            avaliacao = existente.get();
            String comentario = request.comentario() != null && !request.comentario().isBlank()
                    ? request.comentario().trim()
                    : null;
            avaliacao.atualizar(usuario, request.nota(), comentario);
        } else {
            avaliacao = AvaliacaoMapper.toEntity(request, empresa, usuario);
        }
=======
        this.loteResiduoRepository = loteResiduoRepository;
    }

    @Transactional
    public AvaliacaoResponse registrarAvaliacao(
        Long empresaId,
        AvaliacaoCreateRequest request
    ) {
        if (request == null || request.usuarioId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Usuário é obrigatório para registrar a avaliação."
            );
        }

        Empresa empresa = empresaRepository
            .findById(empresaId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Empresa não encontrada com o ID: " + empresaId
                )
            );

        Usuario usuario = usuarioRepository
            .findById(request.usuarioId())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuário não encontrado com o ID: " + request.usuarioId()
                )
            );

        boolean recepcionadoPeloCentro =
            loteResiduoRepository.existsByEmpresaIdAndUsuarioId(
                empresaId,
                usuario.getId()
            );
        if (!recepcionadoPeloCentro) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuário só pode avaliar centros de coleta que já recepcionaram seus resíduos."
            );
        }

        if (
            avaliacaoRepository.existsByEmpresaIdAndUsuarioId(
                empresaId,
                usuario.getId()
            )
        ) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Usuário já avaliou este centro de coleta."
            );
        }

        Avaliacao avaliacao = AvaliacaoMapper.toEntity(
            request,
            empresa,
            usuario
        );
>>>>>>> Stashed changes
        Avaliacao salva = avaliacaoRepository.save(avaliacao);

        return AvaliacaoMapper.toResponse(salva);
    }

    @Transactional(readOnly = true)
    public ResumoAvaliacaoResponse obterResumoAvaliacoes(Long empresaId) {
        if (!empresaRepository.existsById(empresaId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Empresa não encontrada com o ID: " + empresaId
            );
        }

        long total = avaliacaoRepository.countByEmpresaId(empresaId);
        double mediaArredondada = 0.0;
        if (total > 0) {
            Double mediaBruta =
                avaliacaoRepository.calcularMediaNotasPorEmpresa(empresaId);
            if (mediaBruta != null) {
                mediaArredondada = BigDecimal.valueOf(mediaBruta)
                    .setScale(1, RoundingMode.HALF_UP)
                    .doubleValue();
            }
        }

        List<AvaliacaoResponse> avaliacoes = avaliacaoRepository
            .findByEmpresaIdOrderByCriadoEmDescIdDesc(empresaId)
            .stream()
            .map(AvaliacaoMapper::toResponse)
            .toList();

        return new ResumoAvaliacaoResponse(
            empresaId,
            mediaArredondada,
            total,
            avaliacoes
        );
    }

    @Transactional(readOnly = true)
    public List<CentroAvaliavelResponse> listarCentrosAvaliaveisPorUsuario(
        Long usuarioId
    ) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuário não encontrado com o ID: " + usuarioId
            );
        }

        Map<Long, Integer> notasPorEmpresa = avaliacaoRepository
            .findByUsuarioId(usuarioId)
            .stream()
            .filter(a -> a.getEmpresa() != null)
            .collect(
                Collectors.toMap(
                    a -> a.getEmpresa().getId(),
                    Avaliacao::getNota,
                    (existing, replacement) -> existing
                )
            );

        return loteResiduoRepository
            .listarResumoCentrosRecepcionadosPorUsuario(usuarioId)
            .stream()
            .map(row -> {
                Long empresaId = (Long) row[0];
                String nomeEmpresa = (String) row[1];
                long totalRecepcoes = ((Number) row[2]).longValue();
                Integer nota = notasPorEmpresa.get(empresaId);
                return new CentroAvaliavelResponse(
                    empresaId,
                    nomeEmpresa,
                    totalRecepcoes,
                    nota != null,
                    nota
                );
            })
            .toList();
    }
}
