# Assistech — Gestão de assistência técnica

Projeto da disciplina Tecnologias Back-End I do UNIESP. O Assistech é uma API para cadastrar clientes e equipamentos, abrir ordens de serviço e acompanhar o andamento dos reparos.

**Integrante:** Bruno Campelo

## Problema e público

Quando um cliente deixa um notebook na assistência e depois liga para saber se ele está pronto, o atendente precisa localizar o equipamento, identificar o defeito relatado e informar em qual etapa está o reparo.

O Assistech reúne essas informações em uma ordem de serviço. O público principal são atendentes e técnicos de assistências que precisam registrar e consultar atendimentos.

## História de usuário e critérios de aceite

**Como atendente de uma assistência técnica, quero abrir uma ordem para um equipamento e acompanhar as etapas do reparo para informar ao cliente a situação do atendimento.**

| Situação | Resultado esperado |
|---|---|
| Abrir uma ordem para um equipamento cadastrado | A API retorna `201 Created`, gera um ID e atribui o status `RECEBIDO`. |
| Tentar finalizar uma ordem recém-recebida | A API retorna `409 Conflict`. Ao consultar a ordem, o status continua `RECEBIDO`. |
| Avançar pelas etapas na sequência prevista | A API atualiza o status a cada etapa e registra a data de conclusão quando o reparo é finalizado. |
| Consultar as ordens de um cliente por status | A API retorna as ordens que atendem aos dois filtros. |

## Modelo de dados

```mermaid
erDiagram
    CLIENTE ||--o{ EQUIPAMENTO : possui
    EQUIPAMENTO ||--o{ ORDEM_SERVICO : recebe
```

Um cliente pode ter vários equipamentos. Cada equipamento pertence a um cliente e pode ter várias ordens ao longo do tempo. A ordem registra o defeito relatado, o valor, o status e as datas de entrada e conclusão.

## Tecnologias e requisitos

- Java 21 e Spring Boot
- Spring Web, Spring Data JPA e Bean Validation
- H2 em memória
- Maven Wrapper, incluído no repositório
- Postman para executar a coleção de requisições

Para rodar o projeto, instale o **JDK 21**. O primeiro build precisa de internet para baixar as dependências.

## Como executar

Clone o repositório e entre na pasta que contém o `pom.xml`:

```bash
git clone https://github.com/ghostlife083/assistech.git
cd assistech/cadastro-clientes
```

No Windows, abra o PowerShell nessa pasta e execute:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
bash mvnw spring-boot:run
```

Também é possível abrir a pasta `cadastro-clientes` no IntelliJ, carregar o Maven e executar a classe `CadastroClientesApplication`.

Com a aplicação iniciada, abra `http://localhost:8080/clientes`. Em um banco novo, a resposta esperada é `[]`.

## Banco de dados

O H2 guarda os cadastros em memória enquanto a aplicação está rodando. É possível criar um registro pelo Postman e consultá-lo em outra requisição na mesma execução. Ao encerrar a aplicação, os dados dessa execução são perdidos.

O console está disponível em `http://localhost:8080/h2-console`. Use a JDBC URL configurada em `src/main/resources/application.yaml`, usuário `sa` e senha em branco.

## Endpoints do MVP

| Recurso | Rotas implementadas | Finalidade |
|---|---|---|
| Clientes | `GET /clientes`, `POST /clientes`, `GET /clientes/{id}`, `PUT /clientes/{id}`, `DELETE /clientes/{id}` | Cadastrar, consultar, editar e excluir clientes. |
| Equipamentos | `GET /equipamentos`, `POST /equipamentos`, `GET /equipamentos/{id}`, `PUT /equipamentos/{id}`, `DELETE /equipamentos/{id}` | Gerenciar equipamentos e vinculá-los ao cliente pelo `clienteId`. |
| Ordens | `GET /ordens`, `POST /ordens`, `GET /ordens/{id}`, `PUT /ordens/{id}`, `DELETE /ordens/{id}` | Abrir e acompanhar ordens. A exclusão é permitida enquanto a ordem está em `RECEBIDO`. |
| Status | `PATCH /ordens/{id}/status` | Avançar a etapa do reparo. |
| Filtro | `GET /ordens?clienteId={id}&status=FINALIZADO` | Localizar as ordens finalizadas de um cliente. |

## Regra de negócio

A ordem segue esta sequência:

`RECEBIDO` → `EM_ANALISE` → `AGUARDANDO_APROVACAO` → `EM_MANUTENCAO` → `FINALIZADO`

Se uma ordem em `RECEBIDO` receber diretamente `{"status":"FINALIZADO"}`, a API retorna `409 Conflict`. A consulta posterior deve mostrar que o status permaneceu `RECEBIDO`.

## Como reproduzir a demonstração

1. Inicie a aplicação e importe `Assistech.postman_collection.json` no Postman.
2. Execute **Criar cliente**, **Cadastrar equipamento** e **Abrir ordem**, nessa sequência. A coleção usa os IDs retornados para relacionar os registros.
3. Com a ordem recém-aberta, envie o `PATCH` que tenta finalizá-la. Confira o `409` e consulte a mesma ordem com `GET /ordens/{id}`.
4. Envie as quatro mudanças de status na sequência prevista. Na última resposta, confira `FINALIZADO` e `dataConclusao`.
5. Consulte as ordens finalizadas do cliente e confirme que o ID da ordem aparece na lista.

Para executar os testes automatizados do projeto no Windows, use `.\mvnw.cmd test`. No Linux ou macOS, use `bash mvnw test`.

## Próximo passo

Adicionar histórico de mudanças de status para consultar quando cada etapa do atendimento ocorreu.
