-- Cantores
INSERT INTO cantor (nome, tipo, pais)
SELECT 'Charli XCX', 'SOLO', 'Reino Unido'
WHERE NOT EXISTS (
    SELECT 1 FROM cantor WHERE nome = 'Charli XCX'
);

INSERT INTO cantor (nome, tipo, pais)
SELECT 'Lorde', 'SOLO', 'Nova Zelandia'
WHERE NOT EXISTS (
    SELECT 1 FROM cantor WHERE nome = 'Lorde'
);

-- Estilos musicais
INSERT INTO estilo_musical (nome, descricao)
SELECT 'Pop', 'Pop contemporaneo'
WHERE NOT EXISTS (
    SELECT 1 FROM estilo_musical WHERE nome = 'Pop'
);

INSERT INTO estilo_musical (nome, descricao)
SELECT 'Electropop', 'Pop com elementos eletronicos'
WHERE NOT EXISTS (
    SELECT 1 FROM estilo_musical WHERE nome = 'Electropop'
);

-- Usuario administrador (senha: 123456)
INSERT INTO usuario (nome, email, senha, cargo, perfil, ativo, keycloak_id)
SELECT
    'Administrador',
    'admin@veudevinil.com',
    '120000:dOgdoo7x8NNSCLQvQkN99Q==:YiMDbROEYUInhmE7xn/j0r1JUiRsI08U+ox1VejOyg0=',
    'Administrador',
    'ADMIN',
    true,
    '2b454bed-f00f-43a4-8dda-33d2b5d4b101'
WHERE NOT EXISTS (
    SELECT 1 FROM usuario WHERE email = 'admin@veudevinil.com'
);

-- Usuario do cliente de exemplo (senha: 123456)
INSERT INTO usuario (nome, email, senha, cargo, perfil, ativo, keycloak_id)
SELECT
    'Cliente Teste',
    'cliente@exemplo.com',
    '120000:dOgdoo7x8NNSCLQvQkN99Q==:YiMDbROEYUInhmE7xn/j0r1JUiRsI08U+ox1VejOyg0=',
    'Cliente',
    'CLIENTE',
    true,
    '2b454bed-f00f-43a4-8dda-33d2b5d4b102'
WHERE NOT EXISTS (
    SELECT 1 FROM usuario WHERE email = 'cliente@exemplo.com'
);

-- Cliente de exemplo vinculado ao usuario
INSERT INTO cliente (id_usuario, cpf, telefone, data_nascimento, cadastro_completo)
SELECT u.id, '11144477735', '63999999999', DATE '2000-01-01', true
FROM usuario u
WHERE u.email = 'cliente@exemplo.com'
  AND NOT EXISTS (
      SELECT 1 FROM cliente c WHERE c.id_usuario = u.id
  );

-- Endereco de exemplo do cliente
INSERT INTO endereco (cep, logradouro, numero, complemento, bairro, cidade, estado, principal, id_cliente)
SELECT '77001-000', 'Quadra 104 Sul', '10', 'Apto 202', 'Plano Diretor Sul', 'Palmas', 'TO', true, c.id
FROM cliente c
JOIN usuario u ON c.id_usuario = u.id
WHERE u.email = 'cliente@exemplo.com'
  AND NOT EXISTS (
      SELECT 1 FROM endereco e WHERE e.id_cliente = c.id
  );

-- Vinil padrao
INSERT INTO vinil (
    titulo, ano_lancamento, preco, descricao, codigo_barras,
    status, estoque, id_estilo_musical, id_usuario,
    album_duplo, cor_disco, possui_encarte, possui_poster,
    gramatura, tamanho
)
SELECT
    'brat', 2024, 159.90, 'Album brat em vinil.',
    '5054197888888', 'DISPONIVEL', 10,
    em.id, u.id, false, 'VERDE', true, false, '140g', '12 polegadas'
FROM estilo_musical em
CROSS JOIN usuario u
WHERE em.nome = 'Electropop'
  AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (
      SELECT 1 FROM vinil WHERE codigo_barras = '5054197888888'
  );

-- Vinil Deluxe
INSERT INTO vinil (
    titulo, ano_lancamento, preco, descricao, codigo_barras,
    status, estoque, id_estilo_musical, id_usuario,
    album_duplo, cor_disco, possui_encarte, possui_poster,
    gramatura, tamanho
)
SELECT
    'Brat and It''s Completely Different but Also Still Brat', 2024, 189.90,
    'Edicao especial com acabamento diferenciado.',
    '5054197999999', 'DISPONIVEL', 5,
    em.id, u.id, true, 'TRANSPARENTE', true, true, '180g', '12 polegadas'
FROM estilo_musical em
CROSS JOIN usuario u
WHERE em.nome = 'Electropop'
  AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (
      SELECT 1 FROM vinil WHERE codigo_barras = '5054197999999'
  );

-- Versao especial associada ao vinil Deluxe
INSERT INTO versao_especial_vinil (id, tipo_edicao, item_extra, id_vinil_base)
SELECT v.id, 'Remixes / edicao especial', 'Poster exclusivo', base.id
FROM vinil v CROSS JOIN vinil base
WHERE v.codigo_barras = '5054197999999' AND base.codigo_barras = '5054197888888'
  AND NOT EXISTS (
      SELECT 1 FROM versao_especial_vinil ve WHERE ve.id = v.id
  );

-- Migração idempotente do exemplo já instalado: preserva IDs, pedidos e estoque.
UPDATE versao_especial_vinil SET id_vinil_base = (SELECT id FROM vinil WHERE codigo_barras = '5054197888888')
WHERE id = (SELECT id FROM vinil WHERE codigo_barras = '5054197999999') AND id_vinil_base IS NULL;

UPDATE vinil SET titulo = 'Brat and It''s Completely Different but Also Still Brat'
WHERE codigo_barras = '5054197999999' AND titulo = 'brat - Deluxe';

-- Relacionamentos entre vinis e cantores
INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id
FROM vinil v
CROSS JOIN cantor c
WHERE v.titulo = 'brat'
  AND c.nome = 'Charli XCX'
  AND NOT EXISTS (
      SELECT 1 FROM vinil_cantor vc
      WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id
  );

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id
FROM vinil v
CROSS JOIN cantor c
WHERE v.codigo_barras = '5054197999999'
  AND c.nome = 'Charli XCX'
  AND NOT EXISTS (
      SELECT 1 FROM vinil_cantor vc
      WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id
  );

-- Musicas de exemplo
INSERT INTO musica (titulo, faixa, duracao, id_vinil)
SELECT '360', 1, 160, v.id
FROM vinil v
WHERE v.titulo = 'brat'
  AND NOT EXISTS (
      SELECT 1 FROM musica m
      WHERE m.titulo = '360' AND m.id_vinil = v.id
  );

INSERT INTO musica (titulo, faixa, duracao, id_vinil)
SELECT 'Von dutch', 2, 172, v.id
FROM vinil v
WHERE v.titulo = 'brat'
  AND NOT EXISTS (
      SELECT 1 FROM musica m
      WHERE m.titulo = 'Von dutch' AND m.id_vinil = v.id
  );


-- Catalogo adicional para demonstracao. Precos, estoque, cores, codigos de barras e caracteristicas fisicas sao ficticios.
-- Carga inicial: nao atualiza precos nem estoques existentes.

INSERT INTO cantor (nome, tipo, pais, data_criacao)
SELECT 'Billie Eilish', 'SOLO', 'Estados Unidos', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM cantor WHERE nome = 'Billie Eilish');

INSERT INTO cantor (nome, tipo, pais, data_criacao)
SELECT 'The Weeknd', 'SOLO', 'Canada', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM cantor WHERE nome = 'The Weeknd');

INSERT INTO cantor (nome, tipo, pais, data_criacao)
SELECT 'The Cure', 'BANDA', 'Reino Unido', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM cantor WHERE nome = 'The Cure');

INSERT INTO cantor (nome, tipo, pais, data_criacao)
SELECT 'Daft Punk', 'DUPLA', 'Franca', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM cantor WHERE nome = 'Daft Punk');

INSERT INTO cantor (nome, tipo, pais, data_criacao)
SELECT 'Rosalia', 'SOLO', 'Espanha', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM cantor WHERE nome = 'Rosalia');

INSERT INTO cantor (nome, tipo, pais, data_criacao)
SELECT 'GENER8ION', 'SOLO', 'Franca', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM cantor WHERE nome = 'GENER8ION');

INSERT INTO cantor (nome, tipo, pais, data_criacao)
SELECT 'Yung Lean', 'SOLO', 'Suecia', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM cantor WHERE nome = 'Yung Lean');

INSERT INTO cantor (nome, tipo, pais, data_criacao)
SELECT 'Bad Bunny', 'SOLO', 'Porto Rico', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM cantor WHERE nome = 'Bad Bunny');

INSERT INTO estilo_musical (nome, descricao, data_criacao)
SELECT 'Rock', 'Rock alternativo', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM estilo_musical WHERE nome = 'Rock');

INSERT INTO estilo_musical (nome, descricao, data_criacao)
SELECT 'R&B', 'Rhythm and blues', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM estilo_musical WHERE nome = 'R&B');

INSERT INTO estilo_musical (nome, descricao, data_criacao)
SELECT 'House', 'Musica eletronica', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM estilo_musical WHERE nome = 'House');

INSERT INTO estilo_musical (nome, descricao, data_criacao)
SELECT 'Pop experimental', 'Pop experimental', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM estilo_musical WHERE nome = 'Pop experimental');

INSERT INTO estilo_musical (nome, descricao, data_criacao)
SELECT 'Dance/Eletrônica', 'Musica dance e eletronica', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM estilo_musical WHERE nome = 'Dance/Eletrônica');

INSERT INTO estilo_musical (nome, descricao, data_criacao)
SELECT 'Reggaeton', 'Musica urbana latina; inclui fusoes com outros ritmos', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM estilo_musical WHERE nome = 'Reggaeton');

-- Melodrama: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'Melodrama', 2017, 179.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000015', 'DISPONIVEL', 8, em.id, u.id, false, 'AZUL', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'Pop' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000015');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000015' AND c.nome = 'Lorde'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'Green Light', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000015'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'Green Light');

-- Hit Me Hard and Soft: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'Hit Me Hard and Soft', 2024, 199.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000022', 'DISPONIVEL', 12, em.id, u.id, false, 'BRANCO', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'Pop' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000022');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000022' AND c.nome = 'Billie Eilish'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'Skinny', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000022'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'Skinny');

-- Happier Than Ever: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'Happier Than Ever', 2021, 169.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000039', 'DISPONIVEL', 6, em.id, u.id, false, 'AMARELO', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'Pop' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000039');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000039' AND c.nome = 'Billie Eilish'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'Getting Older', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000039'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'Getting Older');

-- After Hours: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'After Hours', 2020, 199.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000046', 'DISPONIVEL', 9, em.id, u.id, false, 'VERMELHO', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'R&B' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000046');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000046' AND c.nome = 'The Weeknd'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'Alone Again', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000046'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'Alone Again');

-- Disintegration: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'Disintegration', 1989, 189.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000053', 'DISPONIVEL', 7, em.id, u.id, false, 'PRETO', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'Rock' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000053');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000053' AND c.nome = 'The Cure'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'Plainsong', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000053'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'Plainsong');

-- Discovery: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'Discovery', 2001, 209.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000060', 'DISPONIVEL', 4, em.id, u.id, false, 'MULTICOLORIDO', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'House' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000060');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000060' AND c.nome = 'Daft Punk'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'One More Time', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000060'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'One More Time');

-- Motomami: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'Motomami', 2022, 179.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000077', 'DISPONIVEL', 5, em.id, u.id, false, 'VERMELHO', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'Pop experimental' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000077');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000077' AND c.nome = 'Rosalia'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'Saoko', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000077'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'Saoko');

-- Charli: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'Charli', 2019, 179.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000084', 'DISPONIVEL', 6, em.id, u.id, false, 'TRANSPARENTE', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'Electropop' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000084');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000084' AND c.nome = 'Charli XCX'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'Next Level Charli', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000084'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'Next Level Charli');

-- STORM: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'STORM', 2026, 129.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000091', 'DISPONIVEL', 7, em.id, u.id, false, 'PRETO', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'Dance/Eletrônica' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000091');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000091' AND c.nome = 'GENER8ION'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'STORM I', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000091'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'STORM I');

-- Debí Tirar Más Fotos: registro demonstrativo
INSERT INTO vinil (titulo, ano_lancamento, preco, descricao, codigo_barras, status, estoque, id_estilo_musical, id_usuario, album_duplo, cor_disco, possui_encarte, possui_poster, gramatura, tamanho, data_criacao)
SELECT 'Debí Tirar Más Fotos', 2025, 219.90, 'Exemplar de demonstracao; especificacoes ficticias.', '2000000000107', 'DISPONIVEL', 9, em.id, u.id, false, 'AZUL', true, false, '180g', '12 polegadas', CURRENT_TIMESTAMP
FROM estilo_musical em CROSS JOIN usuario u
WHERE em.nome = 'Reggaeton' AND u.email = 'admin@veudevinil.com'
  AND NOT EXISTS (SELECT 1 FROM vinil WHERE codigo_barras = '2000000000107');

INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000107' AND c.nome = 'Bad Bunny'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'NUEVAYoL', 1, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000107'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'NUEVAYoL');

-- STORM: segundo artista e segunda faixa do single.
INSERT INTO vinil_cantor (id_vinil, id_cantor)
SELECT v.id, c.id FROM vinil v CROSS JOIN cantor c
WHERE v.codigo_barras = '2000000000091' AND c.nome = 'Yung Lean'
  AND NOT EXISTS (SELECT 1 FROM vinil_cantor vc WHERE vc.id_vinil = v.id AND vc.id_cantor = c.id);

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'STORM II', 2, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000091'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'STORM II');

INSERT INTO musica (titulo, faixa, id_vinil, data_criacao)
SELECT 'DtMF', 16, v.id, CURRENT_TIMESTAMP FROM vinil v
WHERE v.codigo_barras = '2000000000107'
  AND NOT EXISTS (SELECT 1 FROM musica m WHERE m.id_vinil = v.id AND m.titulo = 'DtMF');
