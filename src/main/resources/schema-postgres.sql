DROP TABLE IF EXISTS auditoria CASCADE;
DROP TABLE IF EXISTS previsao CASCADE;
DROP TABLE IF EXISTS localidade CASCADE;
DROP TABLE IF EXISTS utilizador CASCADE;

CREATE TABLE localidade (
    id_localidade SERIAL PRIMARY KEY,
    nome VARCHAR(100) UNIQUE NOT NULL,
    latitude NUMERIC(8,5) NOT NULL,
    longitude NUMERIC(8,5) NOT NULL
);

CREATE TABLE previsao (
    id_previsao SERIAL PRIMARY KEY,
    data_registo DATE NOT NULL,
    temperatura NUMERIC(4,1) NOT NULL,
    condicao VARCHAR(20) NOT NULL,
    id_localidade INT NOT NULL REFERENCES localidade(id_localidade) ON DELETE CASCADE,
    UNIQUE (data_registo, id_localidade)
);

CREATE TABLE utilizador (
    id_utilizador SERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL
);

CREATE TABLE auditoria (
    id_auditoria SERIAL PRIMARY KEY,
    data_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_utilizador INT NOT NULL REFERENCES utilizador(id_utilizador) ON DELETE CASCADE,
    id_localidade INT NOT NULL REFERENCES localidade(id_localidade) ON DELETE CASCADE
);
