package br.edu.faculdade.vagas;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Frente 3 · as candidaturas de uma pessoa. A pessoa da URL não existir é 404;
 * a vaga do corpo não existir é 400, no campo.
 */
@Service
@Transactional(readOnly = true)
public class CandidaturaService {

    private final CandidaturaRepository repositorio;
    private final PessoaRepository pessoas;
    private final VagaRepository vagas;

    public CandidaturaService(CandidaturaRepository repositorio, PessoaRepository pessoas,
                              VagaRepository vagas) {
        this.repositorio = repositorio;
        this.pessoas = pessoas;
        this.vagas = vagas;
    }

    public List<CandidaturaResposta> listarDa(Long pessoaId) {
        if (!pessoas.existsById(pessoaId)) {
            throw pessoaNaoEncontrada(pessoaId);
        }
        return repositorio.findByPessoaIdOrderByCriadaEm(pessoaId).stream()
                .map(CandidaturaResposta::de)
                .toList();
    }

    // Candidatar-se duas vezes à mesma vaga: o unique do par recusa, e o
    // TratadorDeErros transforma a recusa em 409.
    @Transactional
    public CandidaturaResposta candidatar(Long pessoaId, CandidaturaEntrada entrada) {
        Pessoa pessoa = pessoas.findById(pessoaId).orElseThrow(() -> pessoaNaoEncontrada(pessoaId));
        Vaga vaga = vagaDe(entrada.vagaId(), "vagaId");
        return CandidaturaResposta.de(repositorio.saveAndFlush(new Candidatura(pessoa, vaga)));
    }

    // Aula 08 · várias candidaturas num pedido só. Ou entram todas, ou nenhuma.
    // Sem @Transactional, cada save é uma transação própria: a vaga 999 falha
    // DEPOIS de as primeiras já estarem gravadas, e a API responde 400 com dado
    // pela metade no banco. Com ele, a exceção desfaz tudo (rollback).
    @Transactional
    public List<CandidaturaResposta> candidatarEmLote(Long pessoaId, LoteDeCandidaturas lote) {
        Pessoa pessoa = pessoas.findById(pessoaId).orElseThrow(() -> pessoaNaoEncontrada(pessoaId));
        List<CandidaturaResposta> criadas = lote.vagaIds().stream()
                .map(vagaId -> repositorio.save(new Candidatura(pessoa, vagaDe(vagaId, "vagaIds"))))
                .map(CandidaturaResposta::de)
                .toList();
        // flush aqui dentro: uma vaga repetida estoura o unique AGORA, ainda na
        // transação, e vira 409 com rollback de todas.
        repositorio.flush();
        return criadas;
    }

    // Desistir: só a candidatura DESTA pessoa. A de outra pessoa dá 404.
    @Transactional
    public void desistir(Long pessoaId, Long candidaturaId) {
        Candidatura candidatura = repositorio.findByIdAndPessoaId(candidaturaId, pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Candidatura " + candidaturaId + " não encontrada para a pessoa " + pessoaId + "."));
        repositorio.delete(candidatura);
    }

    private Vaga vagaDe(Long vagaId, String campo) {
        return vagas.findById(vagaId)
                .orElseThrow(() -> new CampoInvalidoException(campo, "não existe a vaga " + vagaId));
    }

    private RecursoNaoEncontradoException pessoaNaoEncontrada(Long id) {
        return new RecursoNaoEncontradoException("Pessoa " + id + " não encontrada.");
    }
}
