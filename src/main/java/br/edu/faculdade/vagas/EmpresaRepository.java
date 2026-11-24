package br.edu.faculdade.vagas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findBySlug(String slug);

    boolean existsBySlug(String slug);

    // Aula 08 · ?nome=aur acha a Aurora. Containing vira like '%aur%', e
    // IgnoreCase põe upper() dos dois lados.
    List<Empresa> findByNomeContainingIgnoreCaseOrderByNome(String nome);
}
