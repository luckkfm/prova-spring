package br.edu.faculdade.vagas;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmpresaService {

    private final EmpresaRepository repositorio;
    private final VagaRepository vagas;

    public EmpresaService(EmpresaRepository repositorio, VagaRepository vagas) {
        this.repositorio = repositorio;
        this.vagas = vagas;
    }

    // Aula 08 · sem nome, todas; com nome, o filtro é do banco (like).
    public List<EmpresaResposta> listar(String nome) {
        List<Empresa> empresas = nome == null
                ? repositorio.findAll(Sort.by("nome"))
                : repositorio.findByNomeContainingIgnoreCaseOrderByNome(nome);
        return empresas.stream()
                .map(EmpresaResposta::de)
                .toList();
    }

    public EmpresaResposta buscarPorSlug(String slug) {
        return EmpresaResposta.de(encontrar(slug));
    }

    // Aula 08 · as vagas pelo lado da vaga, num select só (pelo e.vagas() eram
    // 1 + 1 por vaga). Empresa sem vaga é [], empresa que não existe é 404.
    public List<VagaResposta> vagasDa(String slug) {
        encontrar(slug);
        return vagas.findByEmpresaSlugOrderById(slug).stream()
                .map(VagaResposta::de)
                .toList();
    }

    @Transactional
    public EmpresaResposta criar(EmpresaEntrada entrada) {
        if (repositorio.existsBySlug(entrada.slug())) {
            throw new ConflitoException("Já existe uma empresa com o slug '" + entrada.slug() + "'.");
        }
        Empresa nova = new Empresa(entrada.nome(), entrada.slug(),
                entrada.site(), entrada.descricao());
        return EmpresaResposta.de(repositorio.save(nova));
    }

    @Transactional
    public EmpresaResposta atualizar(String slug, EmpresaEntrada entrada) {
        Empresa empresa = encontrar(slug);
        if (!slug.equals(entrada.slug()) && repositorio.existsBySlug(entrada.slug())) {
            throw new ConflitoException("Já existe uma empresa com o slug '" + entrada.slug() + "'.");
        }
        empresa.atualizar(entrada.nome(), entrada.slug(), entrada.site(), entrada.descricao());
        return EmpresaResposta.de(empresa);
    }

    // Aula 07 · empresa com vagas não se apaga, e o 409 diz quantas e o que
    // fazer. Sem cascade: apagar uma empresa não pode levar vagas e
    // candidaturas junto. Aula 08 · conta no banco, sem carregar a lista.
    @Transactional
    public void apagar(String slug) {
        Empresa empresa = encontrar(slug);
        long total = vagas.countByEmpresaSlug(slug);
        if (total > 0) {
            throw new ConflitoException("A empresa " + slug + " tem " + total
                    + " vaga(s). Apague ou mova as vagas antes.");
        }
        repositorio.delete(empresa);
    }

    private Empresa encontrar(String slug) {
        return repositorio.findBySlug(slug)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Empresa '" + slug + "' não encontrada."));
    }
}
