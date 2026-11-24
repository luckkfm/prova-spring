package br.edu.faculdade.vagas;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    // Aula 07 · quem vai ler a empresa e as tecnologias busca junto: um select
    // com join no lugar de 1 + N.
    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Optional<Vaga> findById(Long id);

    // Aula 08 · frente 1. Uma página por vez, com o grafo.
    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Page<Vaga> findAll(Pageable pageable);

    // Aula 08 · frente 2. As vagas de uma empresa, pelo lado da vaga, com o
    // grafo: um select só. "EmpresaSlug" atravessa a relação.
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findByEmpresaSlugOrderById(String slug);

    // Aula 08 · frente 2. Contar sem carregar: o banco devolve um número.
    long countByEmpresaSlug(String slug);

    // Aula 08 · frente 4. A busca dentro do banco. Cada filtro opcional vira um
    // "(:x is null or ...)": filtro que não veio não restringe nada.
    // O cast: no PostgreSQL, um parâmetro null chega sem tipo (bytea), e
    // lower(bytea) não existe. O cast diz que é texto.
    // Tecnologia usa exists, e não join: o join sumiria com as vagas sem
    // nenhuma tecnologia mesmo quando o filtro não vem, e repetiria vagas.
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    @Query("""
            select v from Vaga v
            where (:area is null or lower(v.area) = lower(cast(:area as String)))
              and (:senioridade is null or lower(v.senioridade) = lower(cast(:senioridade as String)))
              and (:aceitaIniciante is null or v.aceitaIniciante = :aceitaIniciante)
              and (:empresa is null or v.empresa.slug = :empresa)
              and (:tecnologia is null or exists (
                    select t from v.tecnologias t
                    where lower(t.nome) = lower(cast(:tecnologia as String))))
            order by v.id
            """)
    List<Vaga> buscar(@Param("area") String area,
                      @Param("senioridade") String senioridade,
                      @Param("aceitaIniciante") Boolean aceitaIniciante,
                      @Param("empresa") String empresa,
                      @Param("tecnologia") String tecnologia);

    // Aula 08 · frente 4. Todas as contagens no banco: nenhuma vaga atravessa
    // a rede para ser contada.
    long countByAceitaInicianteTrue();

    @Query("""
            select new br.edu.faculdade.vagas.Contagem(v.area, count(v))
            from Vaga v
            group by v.area
            order by v.area
            """)
    List<Contagem> contarPorArea();

    @Query("""
            select new br.edu.faculdade.vagas.Contagem(v.senioridade, count(v))
            from Vaga v
            group by v.senioridade
            order by v.senioridade
            """)
    List<Contagem> contarPorSenioridade();

    @Query("""
            select new br.edu.faculdade.vagas.Contagem(v.empresa.slug, count(v))
            from Vaga v
            group by v.empresa.slug
            order by v.empresa.slug
            """)
    List<Contagem> contarPorEmpresa();
}
