TRABALHO FINAL DE POO
Sistema de Gerenciamento Financeiro com Rateio de Pagamentos
Java 21 (configuração do Eclipse) | Swing | JDBC | MySQL
VERSÃO DTO / DAO / BO: sintaxe Java convencional, sem records, lambdas, streams ou interfaces genéricas próprias.

COMO EXECUTAR NO ECLIPSE
1. Extraia o ZIP em uma pasta fora do projeto atual. O nome do projeto é TrabalhoFinalPoo.
2. Se já existir um projeto com esse nome no Eclipse, use outro workspace (File > Switch Workspace > Other...) ou renomeie o projeto anterior antes de importar. Não apague seu projeto anterior.
3. Copie o arquivo mysql-connector-j-26.10.0.jar (ou o Connector/J que você baixou) para a pasta lib deste projeto. Renomeie a cópia para mysql-connector-j.jar. O driver não acompanha o ZIP.
4. No Eclipse: File > Import > General > Existing Projects into Workspace > Select root directory. Escolha a pasta TrabalhoFinalPoo, marque o projeto e clique Finish.
5. Em db.properties, altere senha=sua_senha para a senha real do MySQL e confira usuário, porta e banco. Não compartilhe este arquivo após inserir credenciais. A senha é lida como texto; barras invertidas devem ser escapadas como \\ no formato properties.
6. No Workbench, se o banco ainda não existe, execute sql/01_criacao.sql. O script não apaga dados. Se já criou as tabelas seguindo o DER, não precisa recriá-las. O script sql/02_dados_opcionais.sql é apenas para banco vazio com IDs começando em 1. Não o execute se já inseriu dados.
7. Confira se o servidor MySQL está ligado. Clique em src > app > Main.java > Run As > Java Application.
8. Se o arquivo db.properties não for encontrado, vá a Run > Run Configurations > Java Application > Main > Arguments > Working directory e aponte para a raiz do projeto.
9. Se o JAR não aparecer, pressione F5 no projeto e confira Build Path > Configure Build Path > Libraries. Este projeto é não modular: o driver deve estar no Classpath, não no Modulepath. Não adicione module-info.java.

TELAS
Categorias: cadastrar, editar, excluir e listar.
Instituições: cadastrar, editar, excluir e listar.
Contas bancárias: cadastro vinculado à instituição, edição, inativação e exclusão quando não há rateios.
Despesas: cadastro, vencimento, valor, situação e registro de pagamento.
Rateios: selecionar despesa, adicionar/substituir valores por conta, remover e salvar a distribuição em uma transação.
Relatórios: nove opções, filtro por período, visualização em tabela e exportação CSV (compatível com Excel).

FLUXO DE TESTE
- Cadastre uma categoria e duas instituições.
- Cadastre uma conta bancária ativa para cada instituição.
- Cadastre uma despesa de 1000,00 com data de criação e vencimento (AAAA-MM-DD).
- Na aba Rateios, selecione a despesa e clique Editar distribuição.
- Escolha uma conta, informe 600,00 e clique Adicionar / substituir. Faça o mesmo para outra conta com 400,00. Salve.
- Em Despesas, selecione a despesa, clique Editar e informe a data do pagamento.
- Em Relatórios, escolha um relatório, ajuste as datas e clique Gerar.
- Para editar rateios de uma despesa paga, primeiro limpe sua data de pagamento e salve a despesa.

REGRAS ADOTADAS
- Valores monetários em BigDecimal/DECIMAL(12,2), positivos.
- Rateios podem ficar incompletos enquanto a despesa estiver em aberto, mas não podem ultrapassar o valor total.
- Uma despesa só pode ser marcada como paga quando estiver totalmente rateada. Pagamento em uma única data, conforme DER.
- Apenas contas ativas podem receber novas parcelas; contas inativas mantêm os rateios existentes. A edição da distribuição substitui os registros de rateio em uma transação (IDs podem mudar).
- A instituição de uma conta já utilizada em rateios não pode ser alterada. A exclusão de cadastros com vínculos é impedida pelas FKs. A exclusão de despesa aberta também remove seus rateios.
- Os relatórios de gastos/custos/pagamentos/categorias consideram despesas pagas no período. O de rateios considera a data de criação da despesa e separa valores pagos e a pagar, conforme a situação atual.
- O modelo não tem tabela de usuário, autenticação ou pagamentos parciais. O sistema é acadêmico, para uso local, e não registra auditoria. As regras de rateio são aplicadas pelo programa; alterações SQL externas podem ignorá-las.
- Exportação CSV em vez de PDF, para não exigir dependências adicionais.

ORGANIZAÇÃO
app: classe Main, entrada do sistema.
database: Conexao, configuração JDBC externa.
dto: CategoriaCustoDTO, InstituicaoDTO, ContaDTO, PendenciaDTO, RateioDTO e ResultadoRelatorioDTO. Transportam dados, com construtores e getters/setters.
dao: FinanceiroDAO e RelatorioDAO, consultas parametrizadas e persistência.
bo: FinanceiroBO e RelatorioBO, validações, regras de negócio, coordenação das transações e seleção dos relatórios.
relatorio: classe abstrata RelatorioFinanceiro, cinco subclasses concretas ; delegam SQL ao RelatorioDAO e mantêm a herança.
view: TelaPrincipal, abas Swing e ActionListener convencional.
sql: scripts de criação e dados opcionais.
diagramas: três arquivos PlantUML de arquitetura, DTOs e relatórios.
testes: teste local das regras do BO, fora da pasta src.

VALIDAÇÃO
Código compilado com javac 21 usando --release 8 para verificar a compatibilidade da sintaxe e das APIs utilizadas. 15 verificações locais de regras de negócio executadas com sucesso (testes/TesteBO.java). Nenhum teste local depende do MySQL.
A conexão e as telas com dados reais não foram executadas neste ambiente, pois não há servidor MySQL do usuário nem driver JDBC instalado aqui. Faça o fluxo de teste acima no Eclipse.

ATUALIZAÇÃO DE UM PROJETO EXISTENTE
Faça uma cópia do seu projeto antes de atualizar. Substitua a pasta src inteira pela desta versão (não apenas mescle as pastas, pois o package model foi substituído por dto e ResultadoRelatorio foi movido). Preserve db.properties, lib e os dados no MySQL. No Eclipse, pressione F5 e execute Project > Clean. Não adicione module-info.java.
