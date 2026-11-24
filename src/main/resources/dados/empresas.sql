-- Frente 2 · as empresas. Roda a cada subida: pula o slug que já está lá.
INSERT INTO empresas (nome, slug, site, descricao)
SELECT carga.nome, carga.slug, carga.site, carga.descricao
  FROM (VALUES
    ('Aurora Tech', 'aurora-tech', 'aurora.tech', 'Produto de gestão para clínicas. Time pequeno, remoto desde 2020.'),
    ('Nuvem Rosa', 'nuvem-rosa', 'nuvemrosa.com.br', 'Consultoria de dados para o varejo do Nordeste.'),
    ('Mareh Digital', 'mareh-digital', 'mareh.digital', 'Agência de produtos digitais em Olinda.'),
    ('Coral Labs', 'coral-labs', 'corallabs.io', 'Plataforma de educação corporativa.'),
    ('Tucano Systems', 'tucano-systems', 'tucano.sys.br', 'Integrações e APIs para logística.')
  ) AS carga (nome, slug, site, descricao)
 WHERE NOT EXISTS (SELECT 1 FROM empresas e WHERE e.slug = carga.slug);
