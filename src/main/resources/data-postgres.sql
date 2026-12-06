-- Dados iniciais do PostgreSQL (perfil docker).
-- Idempotente: pode rodar a cada subida do backend sem duplicar registros.

-- Usuarios de teste (senha: 12345678, hash BCrypt)
INSERT INTO usuario (nome, email, senha, cargo, ativo)
SELECT 'Rafael', 'rafael@email.com', '$2a$10$PjgLDBpyvOh4CxBg.RcyDePwec/HwYYc1080gRStkDepra0j3Aj9.', 'FUNCIONARIO', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE email = 'rafael@email.com');

INSERT INTO usuario (nome, email, senha, cargo, ativo)
SELECT 'Jenny', 'jenny@email.com', '$2a$10$PjgLDBpyvOh4CxBg.RcyDePwec/HwYYc1080gRStkDepra0j3Aj9.', 'FUNCIONARIO', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE email = 'jenny@email.com');

-- Generos
INSERT INTO genero (nome, descricao)
SELECT 'RPG', 'Jogos de interpretacao de papeis'
WHERE NOT EXISTS (SELECT 1 FROM genero WHERE nome = 'RPG');

INSERT INTO genero (nome, descricao)
SELECT 'Aventura', 'Jogos de exploracao e missoes'
WHERE NOT EXISTS (SELECT 1 FROM genero WHERE nome = 'Aventura');

INSERT INTO genero (nome, descricao)
SELECT 'Terror', 'Jogos de suspense e sobrevivencia'
WHERE NOT EXISTS (SELECT 1 FROM genero WHERE nome = 'Terror');

INSERT INTO genero (nome, descricao)
SELECT 'Acao', 'Jogos dinamicos e de combate'
WHERE NOT EXISTS (SELECT 1 FROM genero WHERE nome = 'Acao');

-- Tipos de jogo
INSERT INTO tipo_jogo (nome_tipo, descricao)
SELECT 'Tabuleiro', 'Jogos jogados sobre um tabuleiro fisico'
WHERE NOT EXISTS (SELECT 1 FROM tipo_jogo WHERE nome_tipo = 'Tabuleiro');

INSERT INTO tipo_jogo (nome_tipo, descricao)
SELECT 'Cartas', 'Jogos baseados em baralhos de cartas'
WHERE NOT EXISTS (SELECT 1 FROM tipo_jogo WHERE nome_tipo = 'Cartas');

INSERT INTO tipo_jogo (nome_tipo, descricao)
SELECT 'Dados', 'Jogos baseados em rolagem de dados'
WHERE NOT EXISTS (SELECT 1 FROM tipo_jogo WHERE nome_tipo = 'Dados');
