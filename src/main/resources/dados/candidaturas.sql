-- Aula 07 · algumas candidaturas de partida. Os ids saem do e-mail da pessoa e
-- do título da vaga. Só entram com a tabela vazia: senão, quem desistisse de
-- uma candidatura a veria voltar na próxima subida.
INSERT INTO candidaturas (pessoa_id, vaga_id, criada_em)
SELECT p.id, v.id, carga.criada_em
  FROM (VALUES
    ('ana@exemplo.com',   'Pessoa Desenvolvedora Front-end Júnior', TIMESTAMP '2026-10-05 09:30:00'),
    ('ana@exemplo.com',   'Pessoa Desenvolvedora React Júnior',     TIMESTAMP '2026-10-06 14:10:00'),
    ('bruno@exemplo.com', 'Pessoa Desenvolvedora Java Júnior',      TIMESTAMP '2026-10-07 11:00:00'),
    ('carla@exemplo.com', 'Estágio em Dados',                       TIMESTAMP '2026-10-08 16:45:00')
  ) AS carga (email, titulo, criada_em)
  JOIN pessoas p ON p.email = carga.email
  JOIN vagas v   ON v.titulo = carga.titulo
 WHERE NOT EXISTS (SELECT 1 FROM candidaturas)
 ORDER BY carga.criada_em;
