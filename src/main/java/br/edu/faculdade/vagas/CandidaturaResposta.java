package br.edu.faculdade.vagas;

import java.time.LocalDateTime;

/**
 * A candidatura achatada, sem objeto dentro de objeto: uma Vaga inteira aqui
 * traria a empresa, que traria as vagas... O DTO impede o JSON circular.
 */
public record CandidaturaResposta(
        Long id,
        Long vagaId,
        String vagaTitulo,
        String empresaSlug,
        LocalDateTime criadaEm
) {

    public static CandidaturaResposta de(Candidatura c) {
        return new CandidaturaResposta(c.getId(), c.getVaga().getId(), c.getVaga().getTitulo(),
                c.getVaga().getEmpresa().getSlug(), c.getCriadaEm());
    }
}
