# 🕯️ AromaStore API

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.10-green)
![Database](https://img.shields.io/badge/Database-H2-blue)
![Security](https://img.shields.io/badge/Security-JWT-red)
![API](https://img.shields.io/badge/API-REST-blue)
![Version](https://img.shields.io/badge/Version-1.0.0-brightgreen)

## 📖 Sobre o projeto

A AromaStore API é uma aplicação back-end desenvolvida
como projeto acadêmico do curso de Análise e Desenvolvimento
de Sistemas.

O sistema tem como objetivo centralizar o gerenciamento
comercial de uma rede de lojas de velas aromáticas,
permitindo o controle de produtos, unidades, estoques,
pedidos multicanal e pagamentos simulados.

A aplicação utiliza arquitetura em camadas, persistência
relacional, autenticação JWT, autorização por perfil
e auditoria de operações.

## 🎯 Objetivos

- Centralizar as operações comerciais.
- Controlar o estoque individualmente por unidade.
- Integrar diferentes canais de atendimento.
- Garantir a rastreabilidade das operações.
- Proteger o acesso aos recursos da aplicação.
- Disponibilizar uma API REST documentada.

## 🚀 Funcionalidades implementadas

- Cadastro e autenticação de usuários.
- Autenticação JWT.
- Controle de acesso por perfil.
- Cadastro e gerenciamento de produtos.
- Cadastro e gerenciamento de unidades.
- Controle de estoque por unidade e produto.
- Registro de entradas e saídas de estoque.
- Histórico de movimentações.
- Criação de pedidos multicanal.
- Consulta de pedidos por canal.
- Simulação de pagamentos aprovados e recusados.
- Baixa automática de estoque após pagamento aprovado.
- Prevenção de pagamentos aprovados em duplicidade.
- Validação de dados e regras de negócio.
- Tratamento padronizado de erros.
- Auditoria persistente de operações.
- Documentação Swagger/OpenAPI.

## 🛠️ Tecnologias utilizadas

| Tecnologia | Finalidade |
|---|---|
| Java 21 | Linguagem de programação |
| Spring Boot 4.0.10 | Framework back-end |
| Spring Web MVC | Desenvolvimento da API REST |
| Spring Data JPA | Persistência de dados |
| Hibernate | Mapeamento objeto-relacional |
| H2 Database | Banco de dados relacional |
| Spring Security | Segurança da aplicação |
| JWT | Autenticação baseada em tokens |
| BCrypt | Proteção de senhas |
| Bean Validation | Validação de dados |
| Swagger/OpenAPI | Documentação da API |
| Maven | Gerenciamento de dependências |
| Git e GitHub | Controle de versão |

## 🏗️ Arquitetura

O projeto utiliza uma arquitetura organizada em camadas,
separando responsabilidades e facilitando a manutenção.

```text
Cliente / Swagger / Postman
            |
            v
    Controller (API)
            |
            v
    Application Service
            |
            v
       Domain Model
            |
            v
 Infrastructure / Repository
            |
            v
        Banco H2
```

### Estrutura de diretórios

```text
src/main/java/com/aromastore/api/
├── application/
│   ├── dto/
│   └── service/
├── config/
├── controller/
├── domain/
│   └── model/
├── exception/
└── infrastructure/
    ├── gateway/
    └── repository/
```

- Controller: disponibilização dos endpoints REST.
- Application: serviços e regras de negócio.
- Domain: entidades e modelos de domínio.
- Infrastructure: persistência e integração simulada.
- Config: segurança, autenticação e documentação.
- Exception: tratamento padronizado de erros.

## ⚙️ Pré-requisitos

- Java JDK 21.
- Git.
- Terminal PowerShell ou equivalente.
- Navegador web.
- Postman (opcional).

O projeto disponibiliza Maven Wrapper, não sendo
obrigatória a instalação global do Maven.

## 📥 Instalação

Clone o repositório:

```bash
git clone https://github.com/PabloDelponte/aromastore-api.git
cd aromastore-api
```

## 🔐 Variáveis de ambiente

O arquivo `.env.example` apresenta as variáveis necessárias.

| Variável | Finalidade |
|---|---|
| JWT_SECRET | Chave secreta JWT em Base64 |
| ADMIN_EMAIL | E-mail do administrador inicial |
| ADMIN_PASSWORD | Senha do administrador inicial |
| ADMIN_RESET_PASSWORD | Permite redefinir a senha do administrador |

O Spring Boot não carrega automaticamente o arquivo `.env`.
As variáveis devem ser configuradas no ambiente de execução.

### Configuração no Windows (PowerShell)

Gere uma chave JWT:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

Configure o administrador inicial:

```powershell
$env:ADMIN_EMAIL = "admin@aromastore.com"
$env:ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Digite a senha do administrador" -AsSecureString)).Password
$env:ADMIN_RESET_PASSWORD = "false"
```

Utilize uma senha forte e nunca publique credenciais reais.

## ▶️ Executando a aplicação

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS, após configurar as variáveis de ambiente:

```bash
./mvnw spring-boot:run
```

A aplicação estará disponível em:

http://localhost:8080

### Compilação

```powershell
.\mvnw.cmd clean compile
```

## 📚 Documentação da API

Com a aplicação em execução:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Health Check: http://localhost:8080/api/health

A documentação Swagger está disponível localmente para
consulta e execução de requisições.

Também existe uma versão pública para consulta dos
contratos da API:

https://pablodelponte.github.io/aromastore-api/

A aplicação back-end permanece em execução local.

## 👥 Perfis de acesso

| Recurso | Público | CLIENTE | ADMIN |
|---|---|---|---|
| Cadastro e login | Sim | Sim | Sim |
| Health Check | Sim | Sim | Sim |
| Consulta de produtos | Não | Sim | Sim |
| Consulta de unidades | Não | Sim | Sim |
| Gerenciamento de produtos | Não | Não | Sim |
| Gerenciamento de unidades | Não | Não | Sim |
| Estoque | Não | Não | Sim |
| Pedidos | Não | Não | Sim |
| Pagamentos | Não | Não | Sim |
| Auditoria | Não | Não | Sim |

## 🔑 Autenticação

Realize o login utilizando:

POST `/api/auth/login`

```json
{
  "email": "admin@aromastore.com",
  "senha": "SUA_SENHA"
}
```

Após a autenticação, utilize o token recebido no
cabeçalho das requisições protegidas:

```text
Authorization: Bearer SEU_TOKEN_JWT
```

No Swagger, utilize o botão Authorize e informe o token.

Os tokens possuem validade de 3600 segundos.

## 📡 Principais endpoints

| Método | Endpoint | Finalidade |
|---|---|---|
| GET | /api/health | Verificar disponibilidade |
| POST | /api/auth/cadastro | Cadastrar usuário |
| POST | /api/auth/login | Autenticar usuário |
| GET | /api/produtos | Listar produtos |
| POST | /api/produtos | Cadastrar produto |
| GET | /api/produtos/{id} | Consultar produto |
| PUT | /api/produtos/{id} | Atualizar produto |
| DELETE | /api/produtos/{id} | Excluir produto |
| GET | /api/unidades | Listar unidades |
| POST | /api/unidades | Cadastrar unidade |
| GET | /api/estoques | Listar estoques |
| POST | /api/estoques | Cadastrar estoque |
| POST | /api/estoques/{id}/entrada | Registrar entrada |
| POST | /api/estoques/{id}/saida | Registrar saída |
| GET | /api/estoques/{id}/historico | Consultar movimentações |
| POST | /api/pedidos | Criar pedido |
| GET | /api/pedidos | Listar pedidos |
| GET | /api/pedidos/{id} | Consultar pedido |
| GET | /api/pedidos/{id}/itens | Consultar itens |
| POST | /api/pagamentos | Processar pagamento mock |
| GET | /api/pagamentos | Listar pagamentos |
| GET | /api/pagamentos/pedido/{pedidoId} | Consultar pagamentos do pedido |
| GET | /api/auditorias | Consultar auditorias |

A relação completa dos endpoints está disponível no Swagger.

## 🛒 Multicanalidade

Todo pedido deve possuir um canal de origem.

| Canal | Descrição |
|---|---|
| APP | Aplicativo |
| TOTEM | Terminal de autoatendimento |
| BALCAO | Atendimento presencial |
| PICKUP | Retirada de pedidos |
| WEB | Plataforma web |

Exemplo de consulta por canal:

```text
GET /api/pedidos?canalPedido=WEB
```

## 💳 Fluxo principal

1. O administrador cadastra uma unidade.
2. Cadastra os produtos.
3. Registra o estoque disponível.
4. Cria um pedido informando o canal e os itens.
5. O sistema valida a disponibilidade de estoque.
6. O pedido recebe o status AGUARDANDO_PAGAMENTO.
7. O pagamento é processado pelo gateway mock.
8. Se aprovado, o estoque é atualizado automaticamente.
9. Se recusado, o estoque permanece inalterado.
10. As operações são registradas na auditoria.

### Exemplo de criação de pedido

POST `/api/pedidos`

```json
{
  "unidadeId": 1,
  "canalPedido": "WEB",
  "itens": [
    {
      "produtoId": 1,
      "quantidade": 2
    }
  ]
}
```

### Exemplo de pagamento

POST `/api/pagamentos`

```json
{
  "pedidoId": 1,
  "formaPagamento": "PIX",
  "simularAprovacao": true
}
```

Para simular um pagamento recusado, utilize
`simularAprovacao: false`.

Os identificadores dos exemplos devem ser substituídos
pelos IDs existentes no banco de dados.

## 🗄️ Banco de dados

A aplicação utiliza H2 com persistência em arquivo.

```text
jdbc:h2:file:./data/aromastore-db
```

Principais entidades:

- Usuario
- Produto
- Unidade
- Estoque
- MovimentacaoEstoque
- Pedido
- ItemPedido
- Pagamento
- Auditoria

O Hibernate realiza a criação e atualização automática
do esquema por meio de `ddl-auto=update`.

O administrador inicial é criado mediante configuração
das variáveis de ambiente.

Produtos, unidades e estoques devem ser cadastrados
pelos endpoints da API.

Não há migrations versionadas ou seed completo nesta versão.

Os arquivos locais do banco de dados não são
publicados no GitHub.

## 🛡️ Segurança e LGPD

O projeto adota medidas básicas de proteção de dados:

- Autenticação JWT.
- Autorização baseada em perfis.
- Senhas protegidas com BCrypt.
- Credenciais configuradas por variáveis de ambiente.
- Console H2 desabilitado.
- Tratamento de erros sem exposição de stack traces.
- Restrição de acesso aos registros de auditoria.
- Ausência de armazenamento de dados de cartões.

Os pagamentos são exclusivamente simulados.

As medidas implementadas representam requisitos
iniciais de segurança e privacidade, não uma
certificação de conformidade integral com a LGPD.

## 📋 Auditoria

A auditoria registra operações sensíveis, incluindo:

- Criação de pedidos.
- Processamento de pagamentos.
- Alterações de status decorrentes de pagamentos.
- Cadastro de estoque.
- Entradas e saídas de estoque.

Cada registro contém informações sobre o usuário,
perfil, ação, recurso, resultado e data da operação.

O acesso à auditoria é restrito ao administrador.

## ⚠️ Tratamento de erros

Exemplo de resposta HTTP 409:

```json
{
  "timestamp": "2026-11-30T12:00:00Z",
  "status": 409,
  "codigo": "CONFLITO_REGRA_NEGOCIO",
  "mensagem": "Estoque insuficiente."
}
```

| Código HTTP | Significado |
|---|---|
| 200 | Operação realizada |
| 201 | Recurso criado |
| 204 | Operação sem conteúdo de resposta |
| 400 | Dados inválidos |
| 401 | Não autenticado |
| 403 | Acesso negado |
| 404 | Recurso não encontrado |
| 409 | Conflito de regra de negócio |
| 500 | Erro interno |

## 🧪 Testes funcionais

Durante o desenvolvimento, foram realizados testes
manuais utilizando o Swagger.

| Cenário | Resultado observado |
|---|---|
| Cadastro de usuário | 201 |
| Login válido | 200 |
| Consulta de produtos autenticada | 200 |
| Criação de pedido válido | 201 |
| Consulta de pedidos por canal | 200 |
| Pagamento mock aprovado | 201 |
| Pagamento mock recusado | 201 |
| Consulta de auditoria pelo ADMIN | 200 |
| Requisição sem autenticação | 401 |
| Acesso indevido pelo CLIENTE | 403 |
| Pedido sem canal de origem | 400 |
| Estoque insuficiente | 409 |
| Pagamento aprovado em duplicidade | 409 |
| Consulta de produto inexistente | 404 |

Também foi verificada a atualização automática
do estoque após a aprovação do pagamento e sua
preservação após a recusa.

## 📈 Melhorias futuras

- Programa de fidelização.
- Promoções e campanhas comerciais.
- Cancelamento de pedidos.
- Gerenciamento completo do ciclo de status dos pedidos.
- Pedidos diretamente pelo perfil CLIENTE.
- Paginação das consultas.
- Migrations versionadas com Flyway ou Liquibase.
- Ampliação dos testes automatizados.
- Políticas de retenção e anonimização de dados.
- Integração com gateway de pagamento real.
- Implantação em ambiente de produção.

## 👨‍💻 Autor

**Pablo Delponte da Silva**

Acadêmico de Análise e Desenvolvimento de Sistemas.

GitHub: https://github.com/PabloDelponte

---

Projeto desenvolvido para fins acadêmicos.
## Documentação pública e testes funcionais

- Swagger UI: https://pablodelponte.github.io/aromastore-api/
- OpenAPI: https://github.com/PabloDelponte/aromastore-api/blob/main/openapi.json
- Coleção Postman: https://github.com/PabloDelponte/aromastore-api/blob/main/AromaStore.postman_collection.json

### Resultados dos testes

Testes executados em 30/11/2026:

- 22 cenários executados.
- 34 verificações aprovadas.
- 100% de aprovação.
- Nenhuma falha ou erro de execução.
- Tempo total: 2,137 segundos.
- Tempo médio de resposta: 46 ms.

A documentação pública é destinada à consulta.
A API deve ser executada localmente na porta 8080.
Os pagamentos são simulados, sem transações financeiras reais.

