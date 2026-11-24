package br.edu.faculdade.vagas;

/**
 * Aula 08 · uma linha de "group by": a chave (área, senioridade, empresa) e
 * quantas vagas têm aquela chave. Não é entidade: é o formato de uma resposta
 * do banco (projeção). O "select new" precisa do nome completo da classe.
 */
public record Contagem(String chave, Long total) { }
