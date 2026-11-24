package br.edu.faculdade.vagas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * Aula 07 · a pessoa que se candidatou a uma vaga.
 *
 * Parece um @ManyToMany entre Pessoa e Vaga, mas a candidatura tem dado
 * próprio (quando aconteceu), e a tabela do meio de um @ManyToMany só guarda
 * as duas chaves. Então o vínculo vira entidade, com dois @ManyToOne.
 *
 * O unique no par é a regra "uma candidatura por pessoa por vaga", escrita no
 * banco: vale para o POST, para o SQL Editor e para dois cliques ao mesmo tempo.
 */
@Entity
@Table(name = "candidaturas", uniqueConstraints = @UniqueConstraint(
        name = "uk_candidatura_pessoa_vaga", columnNames = {"pessoa_id", "vaga_id"}))
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vaga_id", nullable = false)
    private Vaga vaga;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    protected Candidatura() {
    }

    public Candidatura(Pessoa pessoa, Vaga vaga) {
        this.pessoa = pessoa;
        this.vaga = vaga;
        this.criadaEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public Vaga getVaga() {
        return vaga;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
