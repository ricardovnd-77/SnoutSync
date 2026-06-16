SET SQL_SAFE_UPDATES = 0;

USE petsync;

INSERT INTO servico (nome, descricao, preco_pequeno, preco_medio, preco_grande, duracao_pequeno, duracao_medio, duracao_grande)
SELECT 'Banho', 'Banho completo', 30, 40, 50, 30, 40, 50
WHERE NOT EXISTS (SELECT 1 FROM servico WHERE nome = 'Banho');

INSERT INTO servico (nome, descricao, preco_pequeno, preco_medio, preco_grande, duracao_pequeno, duracao_medio, duracao_grande)
SELECT 'Tosa', 'Tosa completa', 30, 40, 50, 30, 45, 60
WHERE NOT EXISTS (SELECT 1 FROM servico WHERE nome = 'Tosa');

INSERT INTO servico (nome, descricao, preco_pequeno, preco_medio, preco_grande, duracao_pequeno, duracao_medio, duracao_grande)
SELECT 'Banho + Tosa', 'Banho completo com tosa', 55, 75, 95, 60, 75, 90
WHERE NOT EXISTS (SELECT 1 FROM servico WHERE nome = 'Banho + Tosa');

SET @banho_id = (SELECT id FROM servico WHERE nome = 'Banho' LIMIT 1);

UPDATE agendamento
SET servico_id = @banho_id
WHERE servico_id IN (
    SELECT id FROM servico WHERE nome NOT IN ('Banho', 'Tosa', 'Banho + Tosa')
);

DELETE FROM servico
WHERE nome NOT IN ('Banho', 'Tosa', 'Banho + Tosa');

SET SQL_SAFE_UPDATES = 1;

SELECT id, nome FROM servico;
