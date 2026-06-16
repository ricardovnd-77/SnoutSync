USE petsync;

SET SQL_SAFE_UPDATES = 0;

UPDATE servico
SET preco_pequeno = 30,
    preco_medio = 40,
    preco_grande = 50
WHERE nome IN ('Banho', 'Tosa');

UPDATE servico
SET preco_pequeno = 55,
    preco_medio = 75,
    preco_grande = 95
WHERE nome = 'Banho + Tosa';

SET @coluna_preco_mensal_existe := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'plano'
      AND column_name = 'preco_mensal'
);

SET @sql := IF(
    @coluna_preco_mensal_existe = 0,
    'ALTER TABLE plano ADD COLUMN preco_mensal DECIMAL(10,2) NOT NULL DEFAULT 200 AFTER data_fim',
    'SELECT "Coluna preco_mensal ja existe"'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE plano
SET preco_mensal = 200;

SET SQL_SAFE_UPDATES = 1;

SELECT nome, preco_pequeno, preco_medio, preco_grande
FROM servico;

SELECT *
FROM plano;
