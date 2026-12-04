-- Execute somente em um banco vazio, com IDs iniciando em 1.
USE sistema_financeiro;
START TRANSACTION;
INSERT INTO categoria_custo (descricao) VALUES ('Energia elétrica'),('Água e saneamento'),('Alimentação'),('Manutenção'),('Internet e telefonia');
INSERT INTO instituicao (nome,cidade,cnpj,telefone) VALUES ('Instituição A','Rio do Sul',NULL,'4733331001'),('Instituição B','Blumenau',NULL,'4733331002'),('Instituição C','Navegantes',NULL,'4733331003'),('Instituição D','Itajaí',NULL,'4733331004'),('Instituição E','Brusque',NULL,'4733331005');
INSERT INTO contas (id_instituicao,banco,agencia,conta,status) VALUES (1,'Banco do Brasil','1234','12345-6',TRUE),(1,'Sicredi','2345','23456-7',TRUE),(2,'Caixa Econômica','3456','34567-8',TRUE),(3,'Itaú','4567','45678-9',TRUE),(4,'Bradesco','5678','56789-0',TRUE);
INSERT INTO pendencia (id_categoria,data_criacao,data_pagamento,data_vencimento,descricao,valor) VALUES (1,'2026-11-01','2026-11-09','2026-11-10','Conta de energia elétrica',1500),(2,'2026-11-01','2026-11-17','2026-11-15','Conta de água',350),(3,'2026-11-05','2026-11-18','2026-11-20','Compra de alimentos',1200),(4,'2026-12-01',NULL,'2026-12-15','Manutenção de equipamentos',800),(5,'2026-11-01',NULL,'2026-11-25','Mensalidade de internet',200);
INSERT INTO rateio (id_pendencia,id_conta,valor) VALUES (1,1,750),(1,3,750),(2,2,350),(3,3,600),(3,4,600),(4,4,800),(5,5,200);
COMMIT;
