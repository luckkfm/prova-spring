package br.edu.faculdade.vagas;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record VagaEntrada(
        @NotBlank(message = "o título é obrigatório")
        @Size(max = 120, message = "o título tem no máximo 120 caracteres")
        String titulo,

        @Size(max = 1000, message = "a descrição tem no máximo 1000 caracteres")
        String descricao,

        @NotBlank(message = "a área é obrigatória")
        @Size(max = 40, message = "a área tem no máximo 40 caracteres")
        String area,

        @NotBlank(message = "a senioridade é obrigatória")
        @Size(max = 20, message = "a senioridade tem no máximo 20 caracteres")
        String senioridade,

        @Size(max = 80, message = "o local tem no máximo 80 caracteres")
        String local,

        Boolean aceitaIniciante,

        @NotBlank(message = "o slug da empresa é obrigatório")
        String empresaSlug,

        // Aula 07 · os NOMES das tecnologias, como o cliente os conhece. Quem
        // os troca pelas entidades é o service. Ausente ou [] = nenhuma.
        @Size(max = 10, message = "no máximo 10 tecnologias por vaga")
        List<@NotBlank(message = "nome de tecnologia em branco") String> tecnologias
) { }
