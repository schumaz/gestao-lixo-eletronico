package com.residuos.lixoeletronico.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
<<<<<<< Updated upstream
import jakarta.persistence.UniqueConstraint;
=======
import java.time.Instant;
import java.util.Objects;
>>>>>>> Stashed changes
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
        name = "tb_avaliacao",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_avaliacao_empresa_usuario",
                columnNames = {"empresa_id", "usuario_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class Avaliacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "nome_usuario", nullable = false, length = 150)
    private String nomeUsuario;

    @Column(nullable = false)
    private Integer nota;

    @Column(columnDefinition = "TEXT")
    private String comentario;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private Instant atualizadoEm;

<<<<<<< Updated upstream
    public Avaliacao(Empresa empresa, String nomeUsuario, Integer nota, String comentario) {
        validarNota(nota);
=======
    public Avaliacao(
        Empresa empresa,
        String nomeUsuario,
        Integer nota,
        String comentario
    ) {
        this(empresa, null, nomeUsuario, nota, comentario);
    }

    public Avaliacao(
        Empresa empresa,
        Usuario usuario,
        String nomeUsuario,
        Integer nota,
        String comentario
    ) {
        if (nota == null || nota < 1 || nota > 5) {
            throw new IllegalArgumentException(
                "A nota deve estar entre 1 e 5."
            );
        }
>>>>>>> Stashed changes
        this.empresa = empresa;
        this.usuario = usuario;
        this.nomeUsuario = nomeUsuario;
        this.nota = nota;
        this.comentario = comentario;
    }

    public Avaliacao(Empresa empresa, Usuario usuario, Integer nota, String comentario) {
        atualizar(usuario, nota, comentario);
        this.empresa = empresa;
    }

    public void atualizar(Usuario usuario, Integer nota, String comentario) {
        validarNota(nota);
        this.usuario = usuario;
        this.nomeUsuario = usuario.getNome();
        this.nota = nota;
        this.comentario = comentario;
    }

    private static void validarNota(Integer nota) {
        if (nota == null || nota < 1 || nota > 5) {
            throw new IllegalArgumentException("A nota deve estar entre 1 e 5.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Avaliacao avaliacao = (Avaliacao) o;
        return Objects.equals(id, avaliacao.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
