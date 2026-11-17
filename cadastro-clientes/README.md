# Assistech — projeto de Back-end I

API de assistência técnica construída sobre o ZIP do Spring Initializr do Bruno.
Mantidos Java 21, Spring Boot 4.1.2 e o pacote br.edu.uniesp.cadastro_clientes do arquivo original. O nome exibido da aplicação foi alterado para Assistech.

## Abrir e executar no IntelliJ
1. Extraia o ZIP. Abra a pasta cadastro-clientes que contém pom.xml.
2. Configure Project SDK como JDK 21. Na janela Maven, clique em Reload All Maven Projects e aguarde o download com internet.
3. Abra src/main/java/br/edu/uniesp/cadastro_clientes/CadastroClientesApplication.java e execute o main.
4. Aguarde a mensagem Started CadastroClientesApplication. A API atende em http://localhost:8080.
5. Não existe página inicial/frontend; acessar / no navegador retornará 404. Use /clientes para conferir a API.

Alternativa no terminal do Windows, dentro da pasta do pom.xml:
```powershell
.\mvnw.cmd spring-boot:run
```
Linux/macOS: `bash mvnw spring-boot:run`.
Se a porta 8080 estiver ocupada, encerre a outra aplicação ou altere server.port no application.yaml e baseUrl no Postman.

## Banco
H2 em arquivo: os dados permanecem após reiniciar. A pasta data é criada no diretório em que a aplicação é executada. Não apague essa pasta se quiser preservar os cadastros.
Console local: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:file:./data/assistech
Usuário: sa; senha vazia. Conecte enquanto a aplicação estiver rodando.
Configuração didática local, sem autenticação. Não publicar na internet dessa forma. ddl-auto: update é usado para facilitar o estudo, não substitui migrações em produção.

## Ordem para estudar o código
1. entity: Cliente, Equipamento e OrdemServico representam tabelas. StatusOrdem é o enum das etapas.
2. repository: interfaces JpaRepository fornecem operações de banco e consultas por nomes de métodos.
3. dto: records recebem JSON e definem validações como @NotBlank, @Email e @NotNull.
4. service/AssistechService: concentra as regras de negócio e transações.
5. controller: recebe chamadas HTTP e delega ao serviço.
6. exception: transforma erros de validação e regras em respostas HTTP.
Fluxo: requisição → controller → service → repository → banco.
As respostas usam entidades; os relacionamentos são unidirecionais para evitar recursão no JSON. Não há Lombok: getters e setters estão explícitos para facilitar o estudo.

## Testar com Postman
Importe Assistech.postman_collection.json. Execute as requisições na ordem: criar cliente, equipamento, ordem e as quatro alterações de status. Os IDs das respostas são guardados automaticamente em variáveis da coleção, sem depender de serem 1.

Exemplo manual de POST http://localhost:8080/clientes, Body → raw → JSON:
```json
{"nome":"Bruno Campelo","email":"bruno@example.com","telefone":"83999999999"}
```
Copie o id retornado para clienteId no POST /equipamentos:
```json
{"tipo":"Notebook","marca":"Acer","modelo":"Nitro V15","clienteId":1}
```
Use o id do equipamento no POST /ordens:
```json
{"equipamentoId":1,"defeito":"Não liga","valor":150.00}
```
Troque os IDs dos exemplos pelos IDs efetivamente retornados.

| Método | Rota | Função |
|---|---|---|
| GET / POST | /clientes | Listar / cadastrar |
| GET / PUT / DELETE | /clientes/{id} | Buscar / editar / excluir |
| GET / POST | /equipamentos | Listar / cadastrar |
| GET / PUT / DELETE | /equipamentos/{id} | Buscar / editar / excluir |
| GET / POST | /ordens | Listar / abrir |
| GET / PUT / DELETE | /ordens/{id} | Buscar / editar / excluir |
| PATCH | /ordens/{id}/status | Alterar etapa |

PUT exige todos os campos do DTO, como no POST. PATCH recebe apenas `{"status":"EM_ANALISE"}`.
GET /ordens aceita clienteId e status, separados ou juntos: /ordens?clienteId=1&status=FINALIZADO.

## Regras adotadas para esta versão
- Cliente pode ter vários equipamentos; cada equipamento pertence a um cliente.
- Equipamento pode ter várias ordens. Não se troca o proprietário quando já existem ordens.
- Ordens começam em RECEBIDO e passam, sem saltos, por EM_ANALISE → AGUARDANDO_APROVACAO → EM_MANUTENCAO → FINALIZADO.
- Entrada e conclusão são definidas pelo sistema. Valor não pode ser negativo e aceita até duas casas decimais.
- Reenviar o status atual não altera nada. Ordem finalizada não pode ser editada nem reaberta.
- Só se exclui ordem em RECEBIDO; equipamentos com ordens e clientes com equipamentos não podem ser excluídos.
- Cadastro válido retorna 201, exclusão 204, dados inválidos 400, ID inexistente 404 e conflito de regra 409.
- Sem CPF, login, pagamentos ou frontend nesta versão. Email e telefone não são únicos.

## Verificação
Os testes de integração em AssistechServiceTests verificam conclusão do reparo, filtros, bloqueio de reabertura, vínculos e saltos de status.
Execute no terminal do Windows: `.\mvnw.cmd test` (Linux/macOS: `bash mvnw test`).
Nesta entrega não foi possível compilar ou executar os testes: o ambiente não resolveu o host repo.maven.apache.org ao buscar o parent Spring Boot. A versão 4.1.2 foi preservada do ZIP original; a resolução das dependências ainda precisa ser confirmada no seu computador. Não houve validação de execução HTTP.
