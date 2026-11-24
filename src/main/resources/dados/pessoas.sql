-- Frente 3 · as pessoas. Pula o e-mail que já está lá.
INSERT INTO pessoas (nome, email, area, senioridade)
SELECT carga.nome, carga.email, carga.area, carga.senioridade
  FROM (VALUES
    (1, 'Ana Nogueira', 'ana@exemplo.com', 'Front-end', 'Júnior'),
    (2, 'Bruno Sales', 'bruno@exemplo.com', 'Back-end', 'Júnior'),
    (3, 'Carla Menezes', 'carla@exemplo.com', 'Dados', 'Estágio'),
    (4, 'Diego Tavares', 'diego@exemplo.com', 'Front-end', 'Pleno'),
    (5, 'Elisa Prado', 'elisa@exemplo.com', 'Mobile', 'Júnior'),
    (6, 'Fábio Vasconcelos', 'fabio@exemplo.com', 'Back-end', 'Pleno')
  ) AS carga (ordem, nome, email, area, senioridade)
 WHERE NOT EXISTS (SELECT 1 FROM pessoas p WHERE p.email = carga.email)
 ORDER BY carga.ordem;
