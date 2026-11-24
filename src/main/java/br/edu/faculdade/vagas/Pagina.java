package br.edu.faculdade.vagas;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Aula 08 · uma página de resultados, no formato que a API escolheu.
 *
 * Por que não devolver o Page do Spring direto: o JSON dele é detalhe interno
 * do Spring Data e muda de uma versão para outra. O contrato da API é nosso; o
 * Page é ferramenta.
 */
public record Pagina<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalDeElementos,
        int totalDePaginas
) {

    public static <T> Pagina<T> de(Page<T> page) {
        return new Pagina<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
