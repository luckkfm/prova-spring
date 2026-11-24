-- Frente 1 · as vagas. Só entram com a tabela vazia: senão, uma vaga apagada
-- pela API voltaria na próxima subida. O empresa_id sai do slug.
INSERT INTO vagas (titulo, descricao, area, senioridade, localizacao, aceita_iniciante, empresa_id)
SELECT carga.titulo, carga.descricao, carga.area, carga.senioridade, carga.localizacao, carga.aceita, e.id
  FROM (VALUES
    (1, 'Pessoa Desenvolvedora Front-end Júnior', 'Telas do produto em React e Next.js, pareando com gente mais experiente.', 'Front-end', 'Júnior', 'Remoto', TRUE, 'aurora-tech'),
    (2, 'Estágio em Front-end', 'Primeiro contato com HTML, CSS e JavaScript num time de agência.', 'Front-end', 'Estágio', 'Presencial · Olinda', TRUE, 'mareh-digital'),
    (3, 'Pessoa Desenvolvedora Front-end Pleno', 'Dono de features inteiras, do desenho à publicação.', 'Front-end', 'Pleno', 'Remoto', FALSE, 'nuvem-rosa'),
    (4, 'Pessoa Desenvolvedora React Júnior', 'Interface da plataforma de cursos, com foco em acessibilidade.', 'Front-end', 'Júnior', 'Híbrido · Recife', TRUE, 'coral-labs'),
    (5, 'Pessoa Desenvolvedora Java Júnior', 'APIs REST com Spring Boot, integrando transportadoras.', 'Back-end', 'Júnior', 'Remoto', TRUE, 'tucano-systems'),
    (6, 'Pessoa Desenvolvedora Back-end Pleno', 'Serviços de agendamento e faturamento, com fila e cache.', 'Back-end', 'Pleno', 'Remoto', FALSE, 'aurora-tech'),
    (7, 'Pessoa Desenvolvedora Node Pleno', 'Serviço de trilhas e progresso, em TypeScript.', 'Back-end', 'Pleno', 'Híbrido · Recife', FALSE, 'coral-labs'),
    (8, 'Analista de Dados Júnior', 'SQL, planilhas e construção de painéis para clientes do varejo.', 'Dados', 'Júnior', 'Híbrido · Recife', TRUE, 'nuvem-rosa'),
    (9, 'Estágio em Dados', 'Limpeza de base e primeiros painéis, com acompanhamento semanal.', 'Dados', 'Estágio', 'Remoto', TRUE, 'nuvem-rosa'),
    (10, 'Pessoa Engenheira de Dados Pleno', 'Pipelines de rastreamento de carga, em Python e SQL.', 'Dados', 'Pleno', 'Remoto', FALSE, 'tucano-systems'),
    (11, 'Pessoa Desenvolvedora Mobile Júnior', 'Aplicativos em React Native para clientes da agência.', 'Mobile', 'Júnior', 'Remoto', TRUE, 'mareh-digital'),
    (12, 'Pessoa Desenvolvedora Android Júnior', 'Aplicativo de agenda para as clínicas parceiras.', 'Mobile', 'Júnior', 'Presencial · Recife', FALSE, 'aurora-tech')
  ) AS carga (ordem, titulo, descricao, area, senioridade, localizacao, aceita, slug)
  JOIN empresas e ON e.slug = carga.slug
 WHERE NOT EXISTS (SELECT 1 FROM vagas)
 ORDER BY carga.ordem;
