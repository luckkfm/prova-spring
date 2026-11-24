package br.edu.faculdade.vagas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Confere, rota por rota, o que os desafios 07 e 08 pedem. Roda sempre num H2
 * em memória novo (as propriedades daqui ganham do .env): os testes nunca
 * mexem no banco do Supabase. Cada teste recebe a carga inicial do zero.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:teste;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ApiTests {

    @Autowired
    MockMvc mvc;

    // ---------------------------------------------------------------- frente 1

    @Test
    void vagasVemPaginadas() throws Exception {
        mvc.perform(get("/vagas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo", hasSize(5)))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.totalDeElementos").value(12))
                .andExpect(jsonPath("$.totalDePaginas").value(3));

        mvc.perform(get("/vagas?page=1&size=3&sort=titulo,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tamanho").value(3))
                .andExpect(jsonPath("$.totalDePaginas").value(4));
    }

    @Test
    void tamanhoTemTetoDe20EOrdenacaoInvalidaE400() throws Exception {
        mvc.perform(get("/vagas?size=1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tamanho").value(20))
                .andExpect(jsonPath("$.totalDePaginas").value(1));

        mvc.perform(get("/vagas?sort=salario"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Não dá para ordenar por 'salario'."));
    }

    @Test
    void vagaComTecnologiasPeloNome() throws Exception {
        mvc.perform(post("/vagas").contentType(MediaType.APPLICATION_JSON).content("""
                        { "titulo": "Pessoa Desenvolvedora Kotlin Pleno", "area": "Mobile",
                          "senioridade": "Pleno", "empresaSlug": "aurora-tech",
                          "tecnologias": ["Kotlin", "java "] }
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.tecnologias", contains("Java", "Kotlin")));

        mvc.perform(post("/vagas").contentType(MediaType.APPLICATION_JSON).content("""
                        { "titulo": "X", "area": "Mobile", "senioridade": "Pleno",
                          "empresaSlug": "aurora-tech", "tecnologias": ["Cobol"] }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.tecnologias").value("não existe a tecnologia Cobol"));

        mvc.perform(post("/vagas").contentType(MediaType.APPLICATION_JSON).content("""
                        { "titulo": "X", "area": "Mobile", "senioridade": "Pleno",
                          "empresaSlug": "nao-existe" }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.empresaSlug").exists());
    }

    @Test
    void putTrocaDadosETecnologiasSemSave() throws Exception {
        mvc.perform(put("/vagas/5").contentType(MediaType.APPLICATION_JSON).content("""
                        { "titulo": "Pessoa Desenvolvedora Java Júnior", "area": "Back-end",
                          "senioridade": "Júnior", "empresaSlug": "tucano-systems",
                          "tecnologias": ["Java", "Spring Boot", "SQL", "Kotlin"] }
                        """))
                .andExpect(status().isOk());

        mvc.perform(get("/vagas/5"))
                .andExpect(jsonPath("$.tecnologias", contains("Java", "Kotlin", "SQL", "Spring Boot")));
    }

    @Test
    void vagaComCandidaturasNaoSeApaga() throws Exception {
        mvc.perform(delete("/vagas/1")).andExpect(status().isConflict());
        mvc.perform(delete("/vagas/3")).andExpect(status().isNoContent());
        mvc.perform(delete("/vagas/3")).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- frente 2

    @Test
    void vagasDaEmpresaEBuscaPorNome() throws Exception {
        mvc.perform(get("/empresas/coral-labs/vagas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/empresas/nao-existe/vagas")).andExpect(status().isNotFound());

        mvc.perform(get("/empresas?nome=aur"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].slug").value("aurora-tech"));
        mvc.perform(get("/empresas?nome=xyz")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void empresaComVagasDa409ComOMotivo() throws Exception {
        mvc.perform(delete("/empresas/aurora-tech"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("A empresa aurora-tech tem 3 vaga(s). Apague ou mova as vagas antes."));

        mvc.perform(post("/empresas").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"nome\": \"Vazia\", \"slug\": \"vazia\" }"))
                .andExpect(status().isCreated());
        mvc.perform(delete("/empresas/vazia")).andExpect(status().isNoContent());
    }

    // ---------------------------------------------------------------- frente 3

    @Test
    void candidaturas() throws Exception {
        mvc.perform(get("/pessoas/1/candidaturas")).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/pessoas/99/candidaturas")).andExpect(status().isNotFound());

        String corpo = "{ \"vagaId\": 6 }";
        mvc.perform(post("/pessoas/2/candidaturas").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/pessoas/2/candidaturas/5"));
        mvc.perform(post("/pessoas/2/candidaturas").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());
        mvc.perform(post("/pessoas/2/candidaturas").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"vagaId\": 999 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.vagaId").value("não existe a vaga 999"));

        mvc.perform(delete("/pessoas/1/candidaturas/3")).andExpect(status().isNotFound());
        mvc.perform(delete("/pessoas/3/candidaturas/4")).andExpect(status().isNoContent());
        mvc.perform(delete("/pessoas/3/candidaturas/4")).andExpect(status().isNotFound());
    }

    @Test
    void loteGravaTudoOuNada() throws Exception {
        mvc.perform(post("/pessoas/6/candidaturas/lote").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"vagaIds\": [6, 7, 999] }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.vagaIds").value("não existe a vaga 999"));
        mvc.perform(get("/pessoas/6/candidaturas")).andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(post("/pessoas/6/candidaturas/lote").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"vagaIds\": [10, 6, 10] }"))
                .andExpect(status().isConflict());
        mvc.perform(get("/pessoas/6/candidaturas")).andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(post("/pessoas/6/candidaturas/lote").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"vagaIds\": [6, 7] }"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void apagarPessoaLevaAsCandidaturas() throws Exception {
        mvc.perform(delete("/pessoas/1")).andExpect(status().isNoContent());
        mvc.perform(get("/pessoas/1/candidaturas")).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- frente 4

    @Test
    void buscaComOsCincoFiltrosNoBanco() throws Exception {
        mvc.perform(get("/vagas/busca")).andExpect(jsonPath("$", hasSize(12)));
        mvc.perform(get("/vagas/busca?area=Dados")).andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(get("/vagas/busca?area=front-end&aceitaIniciante=true")).andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(get("/vagas/busca?tecnologia=react"))
                .andExpect(jsonPath("$[*].id", contains(1, 3, 4)))
                .andExpect(jsonPath("$[0].tecnologias", contains("Next.js", "React", "TypeScript")));
        mvc.perform(get("/vagas/busca?empresa=nuvem-rosa")).andExpect(jsonPath("$[*].id", contains(3, 8, 9)));
        mvc.perform(get("/vagas/busca?tecnologia=sql&area=dados")).andExpect(jsonPath("$[*].id", contains(8, 9, 10)));
    }

    @Test
    void buscaSemFiltroNaoPerdeVagaSemTecnologia() throws Exception {
        mvc.perform(post("/vagas").contentType(MediaType.APPLICATION_JSON).content("""
                        { "titulo": "Sem tecnologia", "area": "Back-end", "senioridade": "Pleno",
                          "empresaSlug": "aurora-tech" }
                        """))
                .andExpect(status().isCreated());
        mvc.perform(get("/vagas/busca")).andExpect(jsonPath("$", hasSize(13)));
        mvc.perform(get("/vagas/busca?area=Back-end")).andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void estatisticasContadasNoBanco() throws Exception {
        mvc.perform(get("/estatisticas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeVagas").value(12))
                .andExpect(jsonPath("$.aceitamIniciante").value(7))
                .andExpect(jsonPath("$.porArea.Dados").value(3))
                .andExpect(jsonPath("$.porArea.Front-end").value(4))
                .andExpect(jsonPath("$.porSenioridade.Júnior").value(6))
                .andExpect(jsonPath("$.porEmpresa.aurora-tech").value(3))
                .andExpect(jsonPath("$.porEmpresa.nuvem-rosa").value(3));
    }
}
