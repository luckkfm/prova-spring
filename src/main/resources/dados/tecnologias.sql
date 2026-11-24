-- Aula 07 · o catálogo de tecnologias, e quais vagas pedem cada uma.
-- O catálogo pula o nome que já existe. Os pares só entram com a tabela do
-- meio vazia: senão, tirar uma tecnologia de uma vaga pelo PUT durava até a
-- próxima subida.
INSERT INTO tecnologias (nome)
SELECT carga.nome
  FROM (VALUES ('Java'), ('Spring Boot'), ('React'), ('Next.js'), ('TypeScript'),
               ('SQL'), ('Python'), ('React Native'), ('Kotlin'), ('HTML e CSS')
  ) AS carga (nome)
 WHERE NOT EXISTS (SELECT 1 FROM tecnologias t WHERE t.nome = carga.nome);

INSERT INTO vaga_tecnologias (vaga_id, tecnologia_id)
SELECT v.id, t.id FROM vagas v JOIN tecnologias t ON
     (v.titulo = 'Pessoa Desenvolvedora Front-end Júnior'  AND t.nome IN ('React', 'Next.js', 'TypeScript'))
  OR (v.titulo = 'Estágio em Front-end'                    AND t.nome IN ('HTML e CSS'))
  OR (v.titulo = 'Pessoa Desenvolvedora Front-end Pleno'   AND t.nome IN ('React', 'TypeScript'))
  OR (v.titulo = 'Pessoa Desenvolvedora React Júnior'      AND t.nome IN ('React', 'HTML e CSS'))
  OR (v.titulo = 'Pessoa Desenvolvedora Java Júnior'       AND t.nome IN ('Java', 'Spring Boot', 'SQL'))
  OR (v.titulo = 'Pessoa Desenvolvedora Back-end Pleno'    AND t.nome IN ('Java', 'Spring Boot'))
  OR (v.titulo = 'Pessoa Desenvolvedora Node Pleno'        AND t.nome IN ('TypeScript', 'SQL'))
  OR (v.titulo = 'Analista de Dados Júnior'                AND t.nome IN ('SQL'))
  OR (v.titulo = 'Estágio em Dados'                        AND t.nome IN ('SQL', 'Python'))
  OR (v.titulo = 'Pessoa Engenheira de Dados Pleno'        AND t.nome IN ('Python', 'SQL'))
  OR (v.titulo = 'Pessoa Desenvolvedora Mobile Júnior'     AND t.nome IN ('React Native', 'TypeScript'))
  OR (v.titulo = 'Pessoa Desenvolvedora Android Júnior'    AND t.nome IN ('Kotlin'))
WHERE NOT EXISTS (SELECT 1 FROM vaga_tecnologias);
