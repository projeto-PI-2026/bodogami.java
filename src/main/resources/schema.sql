



CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome varchar(120),
    cpf char(11),
    data_nascimento date,
    email varchar(120),
    telefone varchar(20),
    senha varchar(255),
    logradouro varchar(200),
    bairro varchar(80),
    cidade varchar(80),
    termo_aceito_em TIMESTAMP,
    token_recuperacao varchar(100),
    token_expira_em TIMESTAMP
);

create table usuario (
    id_usuario int auto_increment primary key,
    nome varchar(120),
    email varchar(120),
    senha varchar(255),
    cargo varchar(20),
    ativo BOOLEAN
);


CREATE TABLE genero (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(60) NOT NULL,
    descricao VARCHAR(200)
);

CREATE TABLE tipo_jogo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome_tipo VARCHAR(45)  NOT NULL,
    descricao VARCHAR(200)
);


CREATE TABLE jogo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipo_jogo_id INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(200),
    editora VARCHAR(45),
    valor_aluguel_diaria DECIMAL(10,2) NOT NULL,
    imagem_url VARCHAR(200),
    min_jogadores INT,
    max_jogadores INT,
    idade_min INT,
    CONSTRAINT fk_tipo_jogo_jogo FOREIGN KEY (tipo_jogo_id)
        REFERENCES tipo_jogo(id)
);

CREATE TABLE exemplar (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo_jogo VARCHAR(45),
    estado_conservacao VARCHAR(45),
    status VARCHAR(45),
    data_aquisicao TIMESTAMP,
    jogo_id INT NOT NULL,
    CONSTRAINT fk_jogo_exemplar FOREIGN KEY (jogo_id)
        REFERENCES jogo(id) ON DELETE CASCADE
);


CREATE TABLE jogo_genero (
    jogo_id   INT NOT NULL,
    genero_id INT NOT NULL,
    PRIMARY KEY (jogo_id, genero_id),
    CONSTRAINT fk_jogogenero_genero FOREIGN KEY (genero_id)
        REFERENCES genero (id) ON DELETE CASCADE,
    CONSTRAINT fk_jogogenero_jogo FOREIGN KEY (jogo_id)
        REFERENCES jogo (id) ON DELETE CASCADE
);

INSERT INTO genero (nome, descricao) VALUES ('RPG', 'Jogos de interpretação de papéis');
INSERT INTO genero (nome, descricao) VALUES ('Aventura', 'Jogos de exploração e missões');
INSERT INTO genero (nome, descricao) VALUES ('Terror', 'Jogos de suspense e sobrevivência');
INSERT INTO genero (nome, descricao) VALUES ('Ação', 'Jogos dinâmicos e de combate');
INSERT INTO tipo_jogo (nome_tipo, descricao) VALUES ('Tabuleiro', 'Jogos jogados sobre um tabuleiro físico');
INSERT INTO tipo_jogo (nome_tipo, descricao) VALUES ('Cartas', 'Jogos baseados em baralhos de cartas');
INSERT INTO tipo_jogo (nome_tipo, descricao) VALUES ('Dados', 'Jogos baseados em rolagem de dados');

CREATE TABLE pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    modalidade VARCHAR(30) NOT NULL,
    modalidade_aluguel VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    data_hora TIMESTAMP NOT NULL,
    data_retirada DATE NOT NULL,
    data_devolucao DATE NOT NULL,
    dias INT NOT NULL,
    cep VARCHAR(9),
    logradouro VARCHAR(200),
    numero VARCHAR(20),
    complemento VARCHAR(100),
    bairro VARCHAR(80),
    cidade VARCHAR(80),
    uf VARCHAR(2),
    valor_total DECIMAL(10,2) NOT NULL,
    versao BIGINT,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id_cliente)
);

CREATE TABLE item_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    jogo_id INT NOT NULL,
    quantidade INT NOT NULL,
    valor_diaria DECIMAL(10,2) NOT NULL,
    dias INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_item_pedido_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedido (id),
    CONSTRAINT fk_item_pedido_jogo FOREIGN KEY (jogo_id)
        REFERENCES jogo (id)
);

CREATE TABLE aluguel (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL UNIQUE,
    cliente_id INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    data_retirada DATE NOT NULL,
    data_prevista DATE NOT NULL,
    data_devolucao DATE,
    valor_total DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_aluguel_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedido (id),
    CONSTRAINT fk_aluguel_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id_cliente)
);

CREATE TABLE item_aluguel (
    id INT AUTO_INCREMENT PRIMARY KEY,
    aluguel_id INT NOT NULL,
    exemplar_id INT NOT NULL,
    estado_saida VARCHAR(45),
    estado_retorno VARCHAR(45),
    CONSTRAINT fk_item_aluguel_aluguel FOREIGN KEY (aluguel_id)
        REFERENCES aluguel (id),
    CONSTRAINT fk_item_aluguel_exemplar FOREIGN KEY (exemplar_id)
        REFERENCES exemplar (id)
);

CREATE TABLE checklist_retirada (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    item_pedido_id INT NOT NULL,
    conferido BOOLEAN NOT NULL,
    observacao VARCHAR(200),
    CONSTRAINT fk_checklist_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedido (id),
    CONSTRAINT fk_checklist_item_pedido FOREIGN KEY (item_pedido_id)
        REFERENCES item_pedido (id)
);

CREATE TABLE pagamento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT,
    aluguel_id INT,
    forma VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    valor DECIMAL(10,2) NOT NULL,
    data TIMESTAMP NOT NULL,
    id_cliente INT,
    id_usuario INT,
    id_assinatura INT,
    numero_comprovante VARCHAR(20) UNIQUE,
    tipo VARCHAR(12),
    competencia DATE,
    forma_pagamento VARCHAR(10),
    data_pagamento TIMESTAMP,
    CONSTRAINT fk_pagamento_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedido (id),
    CONSTRAINT fk_pagamento_aluguel FOREIGN KEY (aluguel_id)
        REFERENCES aluguel (id),
    CONSTRAINT fk_pagamento_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente),
    CONSTRAINT fk_pagamento_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario)
);

CREATE TABLE devolucao (
    id INT AUTO_INCREMENT PRIMARY KEY,
    aluguel_id INT NOT NULL,
    data TIMESTAMP NOT NULL,
    avaria VARCHAR(200),
    peca_faltante VARCHAR(200),
    observacao VARCHAR(200),
    CONSTRAINT fk_devolucao_aluguel FOREIGN KEY (aluguel_id)
        REFERENCES aluguel (id)
);


-- Tabelas financeiras da regra de negócio presentes no DER Bodogami.
-- O campo multa.valor representa o saldo atualmente em aberto.
CREATE TABLE plano_assinatura (
    id_plano INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(30) NOT NULL,
    limite_jogos INT NOT NULL,
    valor_mensal DECIMAL(10,2) NOT NULL,
    ativo BOOLEAN NOT NULL
);

CREATE TABLE assinatura (
    id_assinatura INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_plano INT NOT NULL,
    data_inicio DATE NOT NULL,
    data_cancelamento DATE,
    dia_vencimento INT NOT NULL,
    status VARCHAR(10) NOT NULL,
    CONSTRAINT fk_assinatura_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente),
    CONSTRAINT fk_assinatura_plano FOREIGN KEY (id_plano)
        REFERENCES plano_assinatura (id_plano)
);

CREATE TABLE multa (
    id_multa INT AUTO_INCREMENT PRIMARY KEY,
    id_aluguel INT NOT NULL,
    id_aluguel_item INT,
    id_pagamento INT,
    tipo VARCHAR(10) NOT NULL,
    descricao VARCHAR(200),
    valor DECIMAL(10,2) NOT NULL,
    data_vencimento DATE NOT NULL,
    status VARCHAR(10) NOT NULL,
    CONSTRAINT fk_multa_aluguel FOREIGN KEY (id_aluguel)
        REFERENCES aluguel (id),
    CONSTRAINT fk_multa_item FOREIGN KEY (id_aluguel_item)
        REFERENCES item_aluguel (id),
    CONSTRAINT fk_multa_pagamento FOREIGN KEY (id_pagamento)
        REFERENCES pagamento (id)
);

-- Nome utilizado no DER; a aplicação legada mantém item_aluguel como tabela JPA.
CREATE VIEW aluguel_item AS
SELECT id AS id_aluguel_item,
       aluguel_id AS id_aluguel,
       exemplar_id AS id_exemplar,
       estado_saida,
       estado_retorno
FROM item_aluguel;

ALTER TABLE pagamento ADD CONSTRAINT fk_pagamento_assinatura FOREIGN KEY (id_assinatura) REFERENCES assinatura (id_assinatura);
