package br.edu.faculdade.vagas;

import jakarta.validation.constraints.NotNull;

/** O corpo do POST. A pessoa vem da URL, e a data quem põe é a API. */
public record CandidaturaEntrada(
        @NotNull(message = "a vaga é obrigatória")
        Long vagaId
) { }
