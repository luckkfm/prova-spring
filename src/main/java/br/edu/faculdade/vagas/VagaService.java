package br.edu.faculdade.vagas;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Frente 1 · a vaga.
 *
 * readOnly na classe: toda leitura é só leitura (o Hibernate não vigia o que
 * leu, e o banco pode otimizar). Quem grava sobrescreve com @Transactional.
 */
@Service
@Transactional(readOnly = true)
public class VagaService {

    private final VagaRepository repositorio;
    private final EmpresaRepository empresas;
    private final TecnologiaRepository tecnologias;
    private final CandidaturaRepository candidaturas;

    public VagaService(VagaRepository repositorio, EmpresaRepository empresas,
                       TecnologiaRepository tecnologias, CandidaturaRepository candidaturas) {
        this.repositorio = repositorio;
        this.empresas = empresas;
        this.tecnologias = tecnologias;
        this.candidaturas = candidaturas;
    }

    // Aula 08 · uma página por vez, no formato Pagina (o contrato é nosso).
    public Pagina<VagaResposta> listar(Pageable pageable) {
        return Pagina.de(repositorio.findAll(pageable).map(VagaResposta::de));
    }

    public VagaResposta buscarPorId(Long id) {
        return VagaResposta.de(encontrar(id));
    }

    @Transactional
    public VagaResposta criar(VagaEntrada entrada) {
        Vaga nova = new Vaga(entrada.titulo(), entrada.descricao(), entrada.area(),
                entrada.senioridade(), entrada.local(),
                Boolean.TRUE.equals(entrada.aceitaIniciante()),
                empresaDe(entrada.empresaSlug()));
        nova.trocarTecnologias(tecnologiasDe(entrada.tecnologias()));
        return VagaResposta.de(repositorio.save(nova));
    }

    // Aula 08 · cadê o save? Dentro da transação, a vaga que o findById trouxe
    // é VIGIADA pelo Hibernate. No fim do método, ele compara com o que tinha
    // lido e escreve o update sozinho (dirty checking). Sem mudança, sem update.
    @Transactional
    public VagaResposta atualizar(Long id, VagaEntrada entrada) {
        Vaga vaga = encontrar(id);
        vaga.atualizar(entrada.titulo(), entrada.descricao(), entrada.area(),
                entrada.senioridade(), entrada.local(),
                Boolean.TRUE.equals(entrada.aceitaIniciante()),
                empresaDe(entrada.empresaSlug()));
        vaga.trocarTecnologias(tecnologiasDe(entrada.tecnologias()));
        return VagaResposta.de(vaga);
    }

    // Vaga com candidaturas não se apaga: quem se candidatou perderia o
    // registro sem ninguém decidir isso. A regra é dita antes, com o motivo,
    // em vez do 409 genérico da chave estrangeira. Mesma escolha da empresa.
    @Transactional
    public void apagar(Long id) {
        Vaga vaga = encontrar(id);
        long total = candidaturas.countByVagaId(id);
        if (total > 0) {
            throw new ConflitoException("A vaga " + id + " tem " + total
                    + " candidatura(s). Ela não pode ser apagada.");
        }
        repositorio.delete(vaga);
    }

    private Vaga encontrar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Vaga " + id + " não encontrada."));
    }

    // Slug que não existe é erro de quem chamou: 400 no campo empresaSlug.
    private Empresa empresaDe(String slug) {
        return empresas.findBySlug(slug)
                .orElseThrow(() -> new CampoInvalidoException("empresaSlug",
                        "não existe empresa com o slug '" + slug + "'"));
    }

    // Aula 07 · cada nome vira a entidade. Nome desconhecido é 400, e não "cria
    // na hora": senão "Java", "java " e "JAVA" viram três tecnologias.
    private Set<Tecnologia> tecnologiasDe(List<String> nomes) {
        if (nomes == null) {
            return Set.of();
        }
        return nomes.stream()
                .map(String::strip)
                .map(nome -> tecnologias.findByNomeIgnoreCase(nome)
                        .orElseThrow(() -> new CampoInvalidoException("tecnologias",
                                "não existe a tecnologia " + nome)))
                .collect(Collectors.toSet());
    }
}
