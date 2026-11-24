package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Frente 4 · os números do catálogo, contados pelo banco (aula 08). Cinco
 * consultas pequenas, e nenhuma vaga atravessa a rede.
 */
@Service
@Transactional(readOnly = true)
public class EstatisticasService {

    private final VagaRepository vagas;

    public EstatisticasService(VagaRepository vagas) {
        this.vagas = vagas;
    }

    public EstatisticasResposta resumo() {
        return new EstatisticasResposta(
                vagas.count(),
                vagas.countByAceitaInicianteTrue(),
                comoMapa(vagas.contarPorArea()),
                comoMapa(vagas.contarPorSenioridade()),
                comoMapa(vagas.contarPorEmpresa()));
    }

    // LinkedHashMap: as chaves saem na ordem do "order by" da consulta.
    private Map<String, Long> comoMapa(List<Contagem> contagens) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        contagens.forEach(c -> mapa.put(c.chave(), c.total()));
        return mapa;
    }
}
