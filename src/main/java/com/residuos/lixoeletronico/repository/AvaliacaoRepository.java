package com.residuos.lixoeletronico.repository;

import com.residuos.lixoeletronico.model.Avaliacao;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

<<<<<<< Updated upstream
import java.util.List;
import java.util.Optional;

=======
>>>>>>> Stashed changes
@Repository
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {
    List<Avaliacao> findByEmpresaIdOrderByCriadoEmDescIdDesc(Long empresaId);

<<<<<<< Updated upstream
    Optional<Avaliacao> findByEmpresaIdAndUsuarioId(Long empresaId, Long usuarioId);

    @Query("SELECT COALESCE(AVG(a.nota), 0.0) FROM Avaliacao a WHERE a.empresa.id = :empresaId")
=======
    @Query(
        "SELECT COALESCE(AVG(a.nota), 0.0) FROM Avaliacao a WHERE a.empresa.id = :empresaId"
    )
>>>>>>> Stashed changes
    Double calcularMediaNotasPorEmpresa(@Param("empresaId") Long empresaId);

    long countByEmpresaId(Long empresaId);

    boolean existsByEmpresaIdAndUsuarioId(Long empresaId, Long usuarioId);

    Optional<Avaliacao> findByEmpresaIdAndUsuarioId(
        Long empresaId,
        Long usuarioId
    );

    List<Avaliacao> findByUsuarioId(Long usuarioId);
}
