package br.edu.faculdade.vagas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "vagas")
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(length = 1000)
    private String descricao;

    @Column(nullable = false, length = 40)
    private String area;

    @Column(nullable = false, length = 20)
    private String senioridade;

    @Column(name = "localizacao", length = 80)
    private String local;

    @Column(nullable = false)
    private boolean aceitaIniciante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    // Aula 07 · muitas vagas para muitas tecnologias. A Vaga é o lado dono:
    // é ela que declara a tabela do meio. Set, e não List: a mesma tecnologia
    // duas vezes na mesma vaga não faz sentido.
    @ManyToMany
    @JoinTable(name = "vaga_tecnologias",
            joinColumns = @JoinColumn(name = "vaga_id"),
            inverseJoinColumns = @JoinColumn(name = "tecnologia_id"))
    private Set<Tecnologia> tecnologias = new HashSet<>();

    protected Vaga() {
    }

    public Vaga(String titulo, String descricao, String area, String senioridade,
                String local, boolean aceitaIniciante, Empresa empresa) {
        atualizar(titulo, descricao, area, senioridade, local, aceitaIniciante, empresa);
    }

    public void atualizar(String titulo, String descricao, String area, String senioridade,
                          String local, boolean aceitaIniciante, Empresa empresa) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.area = area;
        this.senioridade = senioridade;
        this.local = local;
        this.aceitaIniciante = aceitaIniciante;
        this.empresa = empresa;
    }

    // Troca o conjunto inteiro: o que o PUT manda é o estado final.
    public void trocarTecnologias(Set<Tecnologia> novas) {
        tecnologias.clear();
        tecnologias.addAll(novas);
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getArea() {
        return area;
    }

    public String getSenioridade() {
        return senioridade;
    }

    public String getLocal() {
        return local;
    }

    public boolean isAceitaIniciante() {
        return aceitaIniciante;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public Set<Tecnologia> getTecnologias() {
        return tecnologias;
    }
}
