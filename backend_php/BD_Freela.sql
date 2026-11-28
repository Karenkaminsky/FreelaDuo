-- Cria o banco de dados caso ele não exista
CREATE DATABASE IF NOT EXISTS BD_Freela CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE BD_Freela;

-- Desativa temporariamente a checagem de chaves estrangeiras para permitir a limpeza limpa
SET FOREIGN_KEY_CHECKS = 0;

-- Remove todas as tabelas existentes em ordem reversa de dependência
DROP TABLE IF EXISTS comentarios;
DROP TABLE IF EXISTS curtidas;
DROP TABLE IF EXISTS posts;
DROP TABLE IF EXISTS favoritos;
DROP TABLE IF EXISTS mensagens;
DROP TABLE IF EXISTS transacoes;
DROP TABLE IF EXISTS assinaturas;
DROP TABLE IF EXISTS planos;
DROP TABLE IF EXISTS contratos;
DROP TABLE IF EXISTS propostas;
DROP TABLE IF EXISTS projetos;
DROP TABLE IF EXISTS empresas;
DROP TABLE IF EXISTS freelancers;
DROP TABLE IF EXISTS publicacoes;
DROP TABLE IF EXISTS usuarios;

-- Reativa a checagem de chaves estrangeiras
SET FOREIGN_KEY_CHECKS = 1;

-- =========================================================================
-- CRIAÇÃO DAS TABELAS DO SISTEMA (NA ORDEM CORRETA DE DEPENDÊNCIA)
-- =========================================================================

-- 1. TABELA PRINCIPAL DE USUÁRIOS (Deve vir ANTES de freelancers, empresas, projetos, etc.)
CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    tipo_conta ENUM('Freelancer', 'Empresa', 'Admin') NOT NULL DEFAULT 'Freelancer',
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    email_confirmado TINYINT(1) DEFAULT 0,
    token_confirmacao VARCHAR(64) NULL,
    token_expira DATETIME NULL,
    token_recuperacao VARCHAR(255) NULL,
    token_expiracao DATETIME NULL,
    google_id VARCHAR(100) NULL,
    linkedin_id VARCHAR(100) NULL,
    github_id VARCHAR(100) NULL,
    senha VARCHAR(255) NULL,
    documento VARCHAR(20) UNIQUE NULL,
    telefone VARCHAR(20),
    cidade VARCHAR(100),
    estado CHAR(2),
    foto VARCHAR(255) DEFAULT 'default.png',
    data_cadastro DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. DADOS COMPLEMENTARES DO FREELANCER
CREATE TABLE freelancers (
    id_freelancer INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT UNIQUE NOT NULL,
    especialidade VARCHAR(100),
    descricao TEXT,
    experiencia VARCHAR(100),
    stacks VARCHAR(255) DEFAULT 'PHP, JavaScript',
    valor_hora DECIMAL(8,2) DEFAULT 0.00,
    rating DECIMAL(3,2) DEFAULT 5.00,
    avaliacoes INT DEFAULT 0,
    status_online TINYINT(1) DEFAULT 1,
    portfolio VARCHAR(250),
    disponibilidade VARCHAR(50),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. DADOS COMPLEMENTARES DA EMPRESA
CREATE TABLE empresas (
    id_empresa INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT UNIQUE NOT NULL,
    site VARCHAR(255),
    setor VARCHAR(100),
    descricao TEXT,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. PROJETOS
CREATE TABLE projetos (
    id_projeto INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    descricao TEXT NOT NULL,
    categoria VARCHAR(100) NOT NULL,
    orcamento DECIMAL(10,2),
    data_inicio DATE NOT NULL,
    data_termino DATE NOT NULL,
    status ENUM('Aberto', 'Em andamento', 'Concluido', 'Cancelado') DEFAULT 'Aberto',
    data_publicacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    INDEX idx_projeto_status (status),
    INDEX idx_projeto_usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. PROPOSTAS
CREATE TABLE propostas (
    id_proposta INT AUTO_INCREMENT PRIMARY KEY,
    id_projeto INT NOT NULL,
    id_freelancer INT NOT NULL,
    valor_proposto DECIMAL(10,2) NOT NULL,
    prazo_dias INT NOT NULL,
    mensagem TEXT,
    status ENUM('Pendente', 'Aceita', 'Recusada') DEFAULT 'Pendente',
    data_envio DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_projeto) REFERENCES projetos(id_projeto) ON DELETE CASCADE,
    FOREIGN KEY (id_freelancer) REFERENCES freelancers(id_freelancer) ON DELETE CASCADE,
    UNIQUE KEY uk_projeto_freelancer (id_projeto, id_freelancer)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. CONTRATOS
CREATE TABLE contratos (
    id_contrato INT AUTO_INCREMENT PRIMARY KEY,
    id_projeto INT NOT NULL,
    id_freelancer INT NOT NULL,
    id_proposta INT UNIQUE NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    valor_final DECIMAL(10,2) NOT NULL,
    status ENUM('Ativo', 'Concluido', 'Cancelado') DEFAULT 'Ativo',
    data_criacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_projeto) REFERENCES projetos(id_projeto) ON DELETE RESTRICT,
    FOREIGN KEY (id_freelancer) REFERENCES freelancers(id_freelancer) ON DELETE RESTRICT,
    FOREIGN KEY (id_proposta) REFERENCES propostas(id_proposta) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. PLANOS DE ASSINATURA 
CREATE TABLE planos (
    id_plano INT AUTO_INCREMENT PRIMARY KEY,
    nome_plano VARCHAR(50) NOT NULL, 
    tipo_alvo ENUM('Freelancer', 'Empresa') NOT NULL,
    preco DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    ciclo ENUM('Mensal', 'Anual') DEFAULT 'Mensal',
    descricao TEXT NULL,
    ativo TINYINT(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. ASSINATURAS DOS USUÁRIOS
CREATE TABLE assinaturas (
    id_assinatura INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_plano INT NOT NULL,
    status ENUM('Ativa', 'Pendente', 'Cancelada', 'Expirada') DEFAULT 'Ativa',
    data_inicio DATETIME DEFAULT CURRENT_TIMESTAMP,
    data_expiracao DATETIME NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_plano) REFERENCES planos(id_plano) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. TRANSAÇÕES FINANCEIRAS
CREATE TABLE transacoes (
    id_transacao INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_contrato INT NULL,
    id_assinatura INT NULL,
    valor DECIMAL(10,2) NOT NULL,
    tipo ENUM('Assinatura', 'Pagamento de Projeto', 'Comissao Plataforma', 'Saque') NOT NULL,
    status_pagamento ENUM('Pendente', 'Aprovado', 'Rejeitado', 'Estornado') DEFAULT 'Pendente',
    metodo_pagamento VARCHAR(50) NULL,
    transacao_gateway_id VARCHAR(100) NULL,
    data_transacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_contrato) REFERENCES contratos(id_contrato) ON DELETE SET NULL,
    FOREIGN KEY (id_assinatura) REFERENCES assinaturas(id_assinatura) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. MENSAGENS
CREATE TABLE mensagens (
    id_mensagem INT AUTO_INCREMENT PRIMARY KEY,
    id_remetente INT NOT NULL,
    id_destinatario INT NOT NULL,
    mensagem TEXT NOT NULL,
    lida BOOLEAN DEFAULT FALSE,
    data_envio DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_remetente) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_destinatario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    INDEX idx_chat (id_remetente, id_destinatario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 11. FAVORITOS
CREATE TABLE favoritos (
    id_favorito INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_projeto INT NULL,
    id_freelancer_favorito INT NULL,
    data_adicionado DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_projeto) REFERENCES projetos(id_projeto) ON DELETE CASCADE,
    FOREIGN KEY (id_freelancer_favorito) REFERENCES freelancers(id_freelancer) ON DELETE CASCADE,
    CONSTRAINT chk_favorito CHECK (
        (id_projeto IS NOT NULL AND id_freelancer_favorito IS NULL) OR 
        (id_projeto IS NULL AND id_freelancer_favorito IS NOT NULL)
    ),
    UNIQUE KEY uk_favorito_projeto (id_usuario, id_projeto),
    UNIQUE KEY uk_favorito_freelancer (id_usuario, id_freelancer_favorito)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 12. POSTS (Comunidade)
CREATE TABLE posts (
    id_post INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    conteudo TEXT NOT NULL,
    data_postagem DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE curtidas (
    id_curtida INT AUTO_INCREMENT PRIMARY KEY,
    id_post INT NOT NULL,
    id_usuario INT NOT NULL,
    data_curtida DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY usuario_post_unico (id_post, id_usuario),
    FOREIGN KEY (id_post) REFERENCES posts(id_post) ON DELETE CASCADE,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE comentarios (
    id_comentario INT AUTO_INCREMENT PRIMARY KEY,
    id_post INT NOT NULL,
    id_usuario INT NOT NULL,
    conteudo TEXT NOT NULL,
    data_comentario DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_post) REFERENCES posts(id_post) ON DELETE CASCADE,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 13. PUBLICAÇÕES / DICAS (Criada DEPOIS da tabela usuarios)
CREATE TABLE publicacoes (
    id_publicacao INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    titulo VARCHAR(255) NOT NULL,
    conteudo TEXT NOT NULL,
    tipo_alvo ENUM('Freelancer', 'Empresa') NOT NULL DEFAULT 'Freelancer',
    data_criacao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================================
-- POPULAÇÃO DE DADOS INICIAIS (SEEDS)
-- =========================================================================

-- Planos Oficiais
INSERT INTO planos (nome_plano, tipo_alvo, preco, ciclo, descricao) VALUES
(
    'Freelancer Iniciante', 
    'Freelancer', 
    0.00, 
    'Mensal', 
    'Ideal para começar: criação de perfil completo, acesso à vitrine de projetos e envio de até 3 propostas por mês.'
),
(
    'Freelancer Destaque Tech', 
    'Freelancer', 
    29.90, 
    'Mensal', 
    'Para acelerar sua carreira: propostas ilimitadas, selo de Talento Verificado e destaque nas buscas das empresas.'
),
(
    'Empresa Free', 
    'Empresa', 
    0.00, 
    'Mensal', 
    'Para demandas pontuais: publicação de até 2 projetos ativos simultaneamente e acesso ao catálogo de desenvolvedores.'
),
(
    'Empresa Scale / Enterprise', 
    'Empresa', 
    99.90, 
    'Mensal', 
    'Para equipes em crescimento: projetos ilimitados, vagas fixadas no topo da vitrine e suporte prioritário.'
);

-- Usuário Admin Padrão (id_usuario = 1)
INSERT INTO usuarios (tipo_conta, nome, email, senha, documento, telefone, cidade, estado) 
VALUES (
    'Admin', 
    'Administrador Master', 
    'admin@freela.com', 
    '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 
    '000.000.000-00', 
    '(11) 99999-9999', 
    'São Paulo', 
    'SP'
);

-- Empresa de Teste (id_usuario = 2)
INSERT INTO usuarios (tipo_conta, nome, email, senha, documento, telefone, cidade, estado) 
VALUES (
    'Empresa', 
    'Tech Solutions Ltda', 
    'empresa@tech.com', 
    '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 
    '12.345.678/0001-90', 
    '(11) 3333-4444', 
    'São Paulo', 
    'SP'
);

-- Publicações Iniciais Segmentadas
INSERT INTO publicacoes (id_usuario, titulo, conteudo, tipo_alvo) VALUES 
(
    1,
    'Dicas para Conseguir seu Primeiro Freela',
    'Aprenda a montar um portfólio atraente e destacar seus projetos acadêmicos para conquistar clientes iniciantes no FreelaDuo.',
    'Freelancer'
),
(
    1,
    'Como Precificar seus Projetos Web',
    'Entenda o tempo gasto, custos de infraestrutura e valor de mercado para cobrar de forma justa sem perder competitividade.',
    'Freelancer'
),
(
    1,
    'Encontrando Talentos em Tecnologia',
    'Como avaliar desenvolvedores júniores e estudantes dedicados para somar forças em projetos e MVPs corporativos.',
    'Empresa'
),
(
    1,
    'Boas Práticas de Gestão de Escopo',
    'Mantenha um alinhamento claro com os freelancers contratados para garantir entregas pontuais e de alta qualidade.',
    'Empresa'
);

-- Projetos Iniciais para o Feed e TCC
INSERT INTO projetos (id_usuario, titulo, descricao, categoria, orcamento, data_inicio, data_termino, status) VALUES 
(
    2,
    'Desenvolvimento de Landing Page Responsiva',
    'Precisamos de um desenvolvedor front-end para criar uma landing page de alta conversão para o lançamento de um novo SaaS de inteligência artificial.',
    'Front-end',
    2500.00,
    CURDATE(),
    DATE_ADD(CURDATE(), INTERVAL 15 DAY),
    'Aberto'
),
(
    2,
    'API RESTful em Node.js com Autenticação JWT',
    'Busco programador backend para estruturar uma API robusta de gerenciamento de estoque, integrada com banco de dados MySQL e documentada com Swagger.',
    'Back-end',
    4200.00,
    CURDATE(),
    DATE_ADD(CURDATE(), INTERVAL 30 DAY),
    'Aberto'
),
(
    2,
    'Painel Administrativo em PHP e MySQL',
    'Desenvolvimento de um dashboard corporativo completo para controle financeiro de pequenas empresas, incluindo gráficos dinâmicos e relatórios em PDF.',
    'Full Stack',
    3100.00,
    CURDATE(),
    DATE_ADD(CURDATE(), INTERVAL 20 DAY),
    'Aberto'
),
(
    2,
    'Correção de Bugs e Otimização SEO em E-commerce',
    'Loja virtual em WooCommerce apresentando lentidão no carregamento e falhas no layout mobile. Necessário otimização de performance e ajustes em CSS/JS.',
    'Suporte / Manutenção',
    1800.00,
    CURDATE(),
    DATE_ADD(CURDATE(), INTERVAL 10 DAY),
    'Aberto'
),
(
    2,
    'Aplicativo Mobile Complementar (MVP)',
    'Criação de um MVP em React Native para conexão rápida com API já existente, permitindo notificações push e chat em tempo real para prestadores de serviço.',
    'Mobile',
    5500.00,
    CURDATE(),
    DATE_ADD(CURDATE(), INTERVAL 45 DAY),
    'Aberto'
);