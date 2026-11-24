package br.edu.faculdade.vagas;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    // A resposta mostra o título da vaga e o slug da empresa: os dois vêm no
    // mesmo select. Sem o grafo, seria 1 + 1 por vaga + 1 por empresa.
    @EntityGraph(attributePaths = {"vaga", "vaga.empresa"})
    List<Candidatura> findByPessoaIdOrderByCriadaEm(Long pessoaId);

    Optional<Candidatura> findByIdAndPessoaId(Long id, Long pessoaId);

    long countByVagaId(Long vagaId);

    // Aula 08 · frente 3. Um delete só, direto no banco, para todas as
    // candidaturas da pessoa. O deleteByPessoaId derivado do nome também
    // funciona, mas carrega cada candidatura e apaga uma por uma.
    // @Modifying: avisa o Spring Data que esta consulta muda dados.
    @Modifying
    @Query("delete from Candidatura c where c.pessoa.id = :pessoaId")
    int apagarTodasDaPessoa(@Param("pessoaId") Long pessoaId);
}
