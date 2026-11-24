package br.edu.faculdade.vagas;

import java.util.List;

public record VagaResposta(
        Long id,
        String titulo,
        String descricao,
        String area,
        String senioridade,
        String local,
        boolean aceitaIniciante,
        String empresaSlug,
        String empresaNome,
        List<String> tecnologias
) {

    public static VagaResposta de(Vaga v) {
        // Em ordem alfabética: o Set não tem ordem, e a resposta não deve mudar
        // de forma a cada chamada.
        List<String> tecnologias = v.getTecnologias().stream()
                .map(Tecnologia::getNome)
                .sorted()
                .toList();
        return new VagaResposta(v.getId(), v.getTitulo(), v.getDescricao(), v.getArea(),
                v.getSenioridade(), v.getLocal(), v.isAceitaIniciante(),
                v.getEmpresa().getSlug(), v.getEmpresa().getNome(), tecnologias);
    }
}
