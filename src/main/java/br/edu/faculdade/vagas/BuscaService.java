package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Frente 4 · a única sem recurso próprio: consulta o que a frente 1 guarda.
 * Desde a aula 08 o filtro é do banco: os cinco filtros opcionais estão no
 * where do @Query do VagaRepository. Volta do banco só o que sai na resposta.
 */
@Service
@Transactional(readOnly = true)
public class BuscaService {

    private final VagaRepository repositorio;

    public BuscaService(VagaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<VagaResposta> buscar(String area, String senioridade, Boolean aceitaIniciante,
                                     String empresa, String tecnologia) {
        return repositorio.buscar(area, senioridade, aceitaIniciante, empresa, tecnologia).stream()
                .map(VagaResposta::de)
                .toList();
    }
}
