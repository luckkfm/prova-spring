# Leque de Vagas API

API REST do Leque de Vagas, feita em Spring Boot para a disciplina de Introdução ao Spring Boot. Ela guarda as vagas, as empresas que publicam essas vagas, as tecnologias que cada vaga pede, as pessoas cadastradas e as candidaturas delas. O front-end que consome os dados é o [lequedevagas-web](https://github.com/Um-Leque-de-Tecnologia/lequedevagas-web).

Este README cobre a 2ª etapa: a API rodando num PostgreSQL (Supabase), com as tabelas ligadas (aula 07) e as buscas, contagens e paginação feitas no banco, além de transações (aula 08).

## Quem fez cada frente

O projeto foi feito por uma pessoa só, que assumiu as quatro frentes.

| Frente | Recurso | Pessoa | GitHub |
| --- | --- | --- | --- |
| 1 | Vaga: CRUD, tecnologias, paginação | Lucas Fernandes de Moura | [@luckkfm](https://github.com/luckkfm) |
| 2 | Empresa: CRUD, vagas da empresa, busca por nome | Lucas Fernandes de Moura | [@luckkfm](https://github.com/luckkfm) |
| 3 | Pessoa e candidaturas: CRUD, lote, apagar com transação | Lucas Fernandes de Moura | [@luckkfm](https://github.com/luckkfm) |
| 4 | Busca e estatísticas no banco | Lucas Fernandes de Moura | [@luckkfm](https://github.com/luckkfm) |

### Sobre o histórico do Git

- Os dois primeiros commits (autora Nicoly-Almeida) são a base do projeto cedida pela professora: a API de referência no ponto das aulas 02 e 04.
- Os commits de 13/10 aparecem com o autor DiogoBruno06, mas foram feitos por Lucas: o Git estava configurado com a conta errada quando eles foram enviados.
- Os commits a partir de 24/11 estão no usuário correto, [@luckkfm](https://github.com/luckkfm).

## Decisões do projeto

| Decisão | Por quê |
| --- | --- |
| `GET /vagas` devolve um record `Pagina` nosso, e não o `Page` do Spring | o JSON do `Page` é detalhe interno do Spring Data e muda entre versões; o contrato da API é da equipe |
| 5 vagas por página por padrão, teto de 20 | uma página pequena por padrão, e ninguém consegue trazer a tabela inteira com `?size=100000` |
| tecnologias entram pelo nome, e nome desconhecido é 400 | criar na hora faria "Java", "java " e "JAVA" virarem três tecnologias e quebraria a busca |
| o PUT de vaga troca o conjunto inteiro de tecnologias | o PUT manda o estado final do recurso |
| vaga com candidaturas não se apaga (409) | quem se candidatou perderia o registro sem ninguém decidir; mesma regra da empresa com vagas |
| empresa com vagas não se apaga (409), e não há `cascade` | apagar uma empresa não pode levar vagas e candidaturas junto |
| apagar uma pessoa apaga as candidaturas dela, numa transação | a candidatura não existe sem a pessoa; um `delete` só, tudo ou nada |
| o lote de candidaturas é `@Transactional` | se uma vaga falha, nenhuma candidatura fica gravada pela metade |
| `open-in-view` desligado | relação LAZY lida fora do service vira erro na hora, e não N+1 escondido |
| todos os erros em Problem Details, inclusive 405 e 415 do Spring | o cliente lê sempre o mesmo formato de erro |
| porta 8081 | era a porta da 1ª etapa, e o `requisicoes.http` já usava |

## Tecnologias

- Java 21
- Spring Boot 4.1.1 (Web MVC, Validation, Data JPA)
- PostgreSQL no Supabase (H2 em memória quando não há `.env`)
- Maven Wrapper

## Como rodar

Precisa do JDK 21.

1. Crie o `.env` a partir do modelo e preencha com os dados do **seu** banco no Supabase (Connect → Session pooler):

   ```bash
   cp .env.example .env
   ```

   ```properties
   DB_URL=jdbc:postgresql://aws-0-sa-east-1.pooler.supabase.com:5432/postgres
   DB_USER=postgres.SEU-PROJETO
   DB_PASSWORD=a-senha-do-banco
   ```

   O `.env` está no `.gitignore` e **nunca** vai para o GitHub: ele tem a senha do banco. O `application.properties` lê o arquivo com `spring.config.import=optional:file:.env[.properties]`.

2. Suba a API:

   ```bash
   ./mvnw spring-boot:run     # Linux e macOS
   mvnw.cmd spring-boot:run   # Windows
   ```

A API sobe em `http://localhost:8081`.

Num projeto novo do Supabase, as tabelas nascem sozinhas (`ddl-auto=update`) e a carga em `src/main/resources/dados/` entra na primeira subida (`spring.sql.init.mode=always`): 5 empresas, 12 vagas, 10 tecnologias, 6 pessoas e 4 candidaturas. Cada arquivo só insere o que ainda não está lá, então reiniciar a API não duplica nada nem apaga o que foi gravado.

Sem `.env`, a API sobe num H2 em memória (modo PostgreSQL), com a mesma carga. Serve para testar rápido, mas nada fica salvo entre uma subida e outra. Console em `http://localhost:8081/h2-console`, JDBC URL `jdbc:h2:mem:vagas`, usuário `sa`, senha vazia.

O Supabase grátis pausa o projeto depois de uma semana parado. Se a subida parar na conexão com o banco, abra o painel e clique em Restore.

## Organização

Todas as classes ficam no pacote `br.edu.faculdade.vagas`, separadas por responsabilidade:

| Camada | Classes | Papel |
| --- | --- | --- |
| Controller | `VagaController`, `EmpresaController`, `PessoaController`, `CandidaturaController`, `BuscaController`, `EstatisticasController` | recebe a requisição HTTP e devolve o status certo |
| Service | `VagaService`, `EmpresaService`, `PessoaService`, `CandidaturaService`, `BuscaService`, `EstatisticasService` | regras de negócio, transações e conversão entre entidade e DTO |
| Repository | `VagaRepository`, `EmpresaRepository`, `PessoaRepository`, `TecnologiaRepository`, `CandidaturaRepository` | acesso ao banco com Spring Data JPA |
| Entidade | `Vaga`, `Empresa`, `Tecnologia`, `Pessoa`, `Candidatura` | tabelas `vagas`, `empresas`, `tecnologias`, `vaga_tecnologias`, `pessoas` e `candidaturas` |
| DTO | `*Entrada`, `*Resposta`, `Pagina`, `Contagem`, `LoteDeCandidaturas` | o que o cliente envia e o que a API devolve |
| Erros | `TratadorDeErros` e as exceções | respostas de erro no formato Problem Details |

### As relações

| Relação | Tipo | Por quê |
| --- | --- | --- |
| Vaga → Empresa | `@ManyToOne` (dona da coluna `empresa_id`) e `@OneToMany(mappedBy)` do outro lado | muitas vagas para uma empresa; sem cascade, para apagar uma empresa não levar vagas e candidaturas junto |
| Vaga ↔ Tecnologia | `@ManyToMany` com a tabela `vaga_tecnologias` | o vínculo só guarda as duas chaves; `Set` porque a mesma tecnologia duas vezes não faz sentido |
| Pessoa ↔ Vaga | entidade `Candidatura` com dois `@ManyToOne` | o vínculo tem dado próprio (`criadaEm`); o unique no par `(pessoa_id, vaga_id)` impede candidatura repetida no banco |

A entidade nunca sai pelo controller: o cliente recebe sempre um DTO achatado, o que evita JSON circular. Todas as relações são LAZY, e quem precisa delas busca junto com `@EntityGraph`. O `open-in-view` está desligado, então uma relação lida fora do service vira erro na hora, e não um N+1 escondido.

## Rotas

### Vagas (frente 1)

| Método | Rota | Sucesso | Erros |
| --- | --- | --- | --- |
| GET | `/vagas?page=&size=&sort=` | 200, paginado | 400 (`sort` por campo que não existe) |
| GET | `/vagas/{id}` | 200 | 400, 404 |
| POST | `/vagas` | 201 + `Location` | 400 |
| PUT | `/vagas/{id}` | 200 | 400, 404 |
| DELETE | `/vagas/{id}` | 204 | 404, 409 (vaga com candidaturas) |

A paginação começa em `page=0`, com 5 por página e ordenada por `id` quando nada vem. O `size` tem teto de 20 (`spring.data.web.pageable.max-page-size`): pedir mais não é erro, vem o teto.

As tecnologias vão no POST e no PUT pelo nome (`"tecnologias": ["Java", "Spring Boot"]`), sem diferenciar maiúsculas nem espaços. Nome que não está no catálogo é 400. O PUT troca o conjunto inteiro e não chama `save`: o Hibernate compara a vaga lida com a alterada e escreve o `update` sozinho (dirty checking).

### Empresas (frente 2)

| Método | Rota | Sucesso | Erros |
| --- | --- | --- | --- |
| GET | `/empresas?nome=` | 200 | |
| GET | `/empresas/{slug}` | 200 | 404 |
| GET | `/empresas/{slug}/vagas` | 200 | 404 |
| POST | `/empresas` | 201 + `Location` | 400, 409 |
| PUT | `/empresas/{slug}` | 200 | 400, 404, 409 |
| DELETE | `/empresas/{slug}` | 204 | 404, 409 |

`?nome=aur` filtra no banco com `like`, sem diferenciar maiúsculas. Uma empresa com vagas não se apaga: o 409 diz quantas vagas ela tem, contadas com `count` no banco.

### Pessoas e candidaturas (frente 3)

| Método | Rota | Sucesso | Erros |
| --- | --- | --- | --- |
| GET | `/pessoas` | 200 | |
| GET | `/pessoas/{id}` | 200 | 400, 404 |
| POST | `/pessoas` | 201 + `Location` | 400, 409 |
| PUT | `/pessoas/{id}` | 200 | 400, 404, 409 |
| DELETE | `/pessoas/{id}` | 204, com as candidaturas | 404 |
| GET | `/pessoas/{id}/candidaturas` | 200 | 404 |
| POST | `/pessoas/{id}/candidaturas` | 201 + `Location` | 400, 404, 409 |
| POST | `/pessoas/{id}/candidaturas/lote` | 201 | 400, 404, 409 |
| DELETE | `/pessoas/{id}/candidaturas/{candidaturaId}` | 204 | 404 |

O lote (`{ "vagaIds": [6, 7] }`) é uma transação: se uma vaga não existe ou se repete, nenhuma candidatura fica gravada. Apagar uma pessoa apaga as candidaturas dela com um único `delete ... where pessoa_id = ?` (`@Modifying @Query`), na mesma transação do delete da pessoa.

### Busca e estatísticas (frente 4)

| Método | Rota | Sucesso | Erros |
| --- | --- | --- | --- |
| GET | `/vagas/busca?area=&senioridade=&aceitaIniciante=&empresa=&tecnologia=` | 200 | 400 |
| GET | `/estatisticas` | 200 | |

Os cinco filtros são opcionais e combináveis, e todos ficam no `where` de um `@Query` em JPQL. Cada um vira `(:x is null or ...)`, e os de texto ganham `cast(:x as String)`, porque no PostgreSQL um parâmetro `null` chega sem tipo e `lower(bytea)` não existe. O filtro de tecnologia usa `exists`, e não `join`: com `join`, uma vaga sem nenhuma tecnologia sumiria da busca mesmo sem esse filtro. As estatísticas são contadas pelo banco com `group by`, e o resultado vem num record `Contagem` (`select new`).

## Mudanças de contrato

| Rota | Antes (1ª etapa) | Agora |
| --- | --- | --- |
| `GET /vagas` | uma lista `[ ... ]` com todas as vagas | um objeto `{ "conteudo": [...], "pagina", "tamanho", "totalDeElementos", "totalDePaginas" }`, 5 por página |
| `VagaResposta` | sem tecnologias | com `"tecnologias": [...]`, em ordem alfabética |
| `GET /estatisticas` | `porArea` e `porSenioridade` | também `porEmpresa` |
| `POST`/`PUT /vagas` com empresa que não existe | 422 | 400, com o erro no campo `empresaSlug` |

Quem consome a API (o front-end) precisa ler `conteudo` no `GET /vagas`.

## Quanto atravessa a rede (frente 4)

Para cada rota, quantas vagas vieram do banco para a resposta sair:

| Rota | Aula 05 | Aula 08 |
| --- | --- | --- |
| `GET /vagas/busca?area=Dados` | 12 vagas para devolver 3 | 3 |
| `GET /estatisticas` | 12 vagas para contar | 0, só números |
| `GET /vagas` | as 12, sempre | uma página (5 por padrão, no máximo 20) |

## Quantos SQLs cada rota faz

Contados no log (`Hibernate:`), com a carga inicial:

| Rota | SQLs | O que são |
| --- | --- | --- |
| `GET /vagas` | 2 | a página (com join de empresa e tecnologias, `offset ... fetch first`) e o `count` |
| `GET /vagas/1` | 1 | a vaga com empresa e tecnologias |
| `GET /vagas/busca?area=Dados` | 1 | um select com o `where` dos filtros |
| `GET /estatisticas` | 5 | `count`, `count` de iniciantes e três `group by` |
| `GET /pessoas/1/candidaturas` | 2 | a pessoa existe? e as candidaturas com vaga e empresa |
| `GET /empresas/coral-labs/vagas` | 2 | a empresa, e as vagas dela com join (na aula 07 eram 4) |
| `DELETE /empresas/aurora-tech` | 2 | a empresa e o `count` das vagas (409) |
| `DELETE /pessoas/1` | 3 | a pessoa, um delete das candidaturas, o delete da pessoa |

Sem o `@EntityGraph`, cada vaga custaria mais um select para a empresa e outro para as tecnologias: o N+1.

## Erros

Todo erro volta como `application/problem+json`:

| Status | Quando |
| --- | --- |
| 400 | campo inválido, JSON malformado, id que não é número, `sort` por campo que não existe, ou um campo que aponta para algo que não existe (empresa, tecnologia, vaga) |
| 404 | recurso não encontrado |
| 409 | slug, e-mail ou candidatura repetidos; empresa com vagas ou vaga com candidaturas sendo apagada |
| 405 / 415 | método HTTP que a rota não aceita, ou corpo que não é JSON |

Exemplo de `POST /vagas` com uma tecnologia que não existe:

```json
{
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Um ou mais campos estão inválidos.",
  "instance": "/vagas",
  "campos": { "tecnologias": "não existe a tecnologia Cobol" }
}
```

## Coleção de requisições

Todas as chamadas estão em [`requisicoes.http`](requisicoes.http), separadas por frente e com o status esperado no título. Rode de cima para baixo, uma vez, com o banco recém-carregado: no PostgreSQL o que se cria ou apaga fica gravado, então numa segunda rodada alguns status mudam. No IntelliJ é só clicar no botão de executar ao lado de cada requisição. No VS Code precisa da extensão REST Client.

Resposta de `GET /vagas/1`:

```json
{
  "id": 1,
  "titulo": "Pessoa Desenvolvedora Front-end Júnior",
  "descricao": "Telas do produto em React e Next.js, pareando com gente mais experiente.",
  "area": "Front-end",
  "senioridade": "Júnior",
  "local": "Remoto",
  "aceitaIniciante": true,
  "empresaSlug": "aurora-tech",
  "empresaNome": "Aurora Tech",
  "tecnologias": ["Next.js", "React", "TypeScript"]
}
```

Resposta de `GET /estatisticas`:

```json
{
  "totalDeVagas": 12,
  "aceitamIniciante": 7,
  "porArea": { "Back-end": 3, "Dados": 3, "Front-end": 4, "Mobile": 2 },
  "porSenioridade": { "Estágio": 2, "Júnior": 6, "Pleno": 4 },
  "porEmpresa": { "aurora-tech": 3, "coral-labs": 2, "mareh-digital": 2, "nuvem-rosa": 3, "tucano-systems": 2 }
}
```

## Testes

```bash
./mvnw test
```

O único teste é o `contextLoads` que veio do Initializr: ele sobe a aplicação inteira. A conferência das rotas é o `requisicoes.http`, rodado de cima para baixo.

## O que ficou em aberto

_Anotar aqui as perguntas da apresentação que a equipe não soube responder._
