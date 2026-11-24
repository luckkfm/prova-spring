package br.edu.faculdade.vagas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Aula 07 · uma vaga pede várias tecnologias, e uma tecnologia aparece em
 * várias vagas: muitos-para-muitos. O vínculo mora na tabela vaga_tecnologias,
 * declarada pela Vaga (@ManyToMany + @JoinTable).
 */
@Entity
@Table(name = "tecnologias")
public class Tecnologia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String nome;

    protected Tecnologia() {
    }

    public Tecnologia(String nome) {
        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}
