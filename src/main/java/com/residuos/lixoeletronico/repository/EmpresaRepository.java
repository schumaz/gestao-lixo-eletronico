package com.residuos.lixoeletronico.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.residuos.lixoeletronico.model.Empresa;

@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findByEmail(String email);
    Optional<Empresa> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCnpj(String cnpj);

    @Override
    @EntityGraph(attributePaths = {"horarios", "materiaisAceitos"})
    List<Empresa> findAll();

    @EntityGraph(attributePaths = {"horarios", "materiaisAceitos"})
    Optional<Empresa> findPerfilById(Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Empresa e SET e.totalKgDescartado = e.totalKgDescartado + :kg WHERE e.id = :id")
    int adicionarKgDescartado(@Param("id") Long id, @Param("kg") BigDecimal kg);
}