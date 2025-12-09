-- Limpar todas as tabelas e reiniciar IDs
TRUNCATE TABLE auditoria RESTART IDENTITY CASCADE;
TRUNCATE TABLE previsao RESTART IDENTITY CASCADE;
TRUNCATE TABLE localidade RESTART IDENTITY CASCADE;
TRUNCATE TABLE utilizador RESTART IDENTITY CASCADE;

-- Inserir localidades
INSERT INTO localidade (id_localidade, nome, latitude, longitude)
VALUES
  (1, 'Lisboa', 38.7169, -9.1399),
  (2, 'Porto', 41.1496, -8.6109),
  (3, 'Faro', 37.0194, -7.9322),
  (4, 'Coimbra', 40.2056, -8.4196),
  (5, 'Genérica', 0.0, 0.0);  -- usada para eventos sem localidade

-- Inserir utilizadores
INSERT INTO utilizador (id_utilizador, nome)
VALUES
  (1, 'Rodrigo'),
  (2, 'APU'),
  (3, 'Diogo');

-- Inserir previsões
INSERT INTO previsao (id_previsao, data_registo, temperatura, condicao, id_localidade)
VALUES
  (1, CURRENT_DATE, 22.5, 'Sol', 1),
  (2, CURRENT_DATE, 18.2, 'Chuva', 2),
  (3, CURRENT_DATE, 25.3, 'Sol', 3),
  (4, CURRENT_DATE - INTERVAL '1 day', 23.0, 'Nuvens', 1),
  (5, CURRENT_DATE - INTERVAL '2 day', 21.0, 'Sol', 1),
  (6, CURRENT_DATE - INTERVAL '3 day', 19.0, 'Chuva', 1);

-- Inserir histórico de auditoria inicial
INSERT INTO auditoria (id_auditoria, data_hora, id_utilizador, id_localidade)
VALUES
  (1, NOW(), 1, 1),
  (2, NOW(), 2, 1),
  (3, NOW(), 1, 2);

-- Reposicionar sequência do ID da auditoria para o próximo valor
SELECT setval(pg_get_serial_sequence('auditoria', 'id_auditoria'), COALESCE(MAX(id_auditoria), 0) + 1, false)
FROM auditoria;
