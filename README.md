# Banco Digital - Projeto Final CDB (código de base)

Este projeto final é um desafio do código de base onde tem uma API REST de um sistema bancário digital desenvolvida com **Spring Boot**, simulando operações como abertura de contas, emissão de cartões, transferências PIX, fatura de cartão de crédito, aplicação de taxas e seguros.

---

## Tecnologias Utilizadas

- Java 17
- Spring Boot
- Spring Data JPA
- MySQL
- Postman
- Maven

---

## Funcionalidades

- Cadastro de Clientes com validação de CPF, nome, idade e endereço
- Criação de contas Corrente e Poupança  
  - Corrente com taxa de manutenção mensal  
  - Poupança com rendimento mensal (juros compostos)
- Emissão de cartões de crédito e débito  
  - Débito com limite diário ajustável  
  - Crédito com limite baseado no tipo de cliente
- Fatura de cartão com taxa de utilização
- Seguros de viagem e fraude
- Transferência entre contas via PIX
- Depósito e Saque
- Atualização automática da categoria do cliente (COMUM, SUPER, PREMIUM)

---

## Validações de Dados

Durante o cadastro ou atualização de um cliente, as seguintes validações são aplicadas:

- CPF:
  
  Obrigatório
  Deve conter 11 dígitos numéricos (\\d{11})
  Validação lógica via algoritmo oficial
  Não pode conter todos os dígitos iguais

- Nome:
  
  Obrigatório
  Deve conter apenas letras (maiúsculas/minúsculas) e espaços
  Tamanho entre 2 e 100 caracteres

- Idade:

  Obrigatório
  O cliente deve ter pelo menos 18 anos com base na data de nascimento (LocalDate)

- Endereço (Rua, Número, CEP):

  Rua não pode ser vazia
  Número deve ser maior que zero
  CEP deve estar no formato válido 00000-000

---

## Endpoints REST

Todas as rotas exigem autenticação HTTP Basic, exceto `POST /clientes`. O CPF é o usuário e a senha é a senha cadastrada. Em produção, use HTTPS.

**Clientes**
- POST `/clientes` — cadastro público; recebe `ClienteRequestDTO`
- GET `/clientes` — dados do cliente autenticado
- GET `/clientes/{id}` — buscar o próprio cliente
- GET `/clientes/buscar?nome=Pedro` — buscar o próprio cliente por nome
- GET `/clientes/info/{id}` — informações do próprio cliente
- PUT `/clientes/{id}` — atualizar o próprio cliente
- DELETE `/clientes/{id}` — remover o próprio cliente

**Contas**
- POST `/contas/corrente` e POST `/contas/poupanca` — JSON `{"clienteId": 1}`
- GET `/contas` — listar contas próprias
- GET `/contas/{id}` — detalhes da própria conta
- GET `/contas/{id}/saldo` — consultar saldo
- POST `/contas/{id}/deposito` — JSON `{"valor": 100.00}`
- POST `/contas/{id}/saque` — JSON `{"valor": 50.00}`
- DELETE `/contas/{id}` — remover conta sem saldo
- PUT `/contas/{id}/manutencao` — aplicar taxa mensal
- PUT `/contas/{id}/rendimentos` — aplicar rendimento mensal

**Transferências**
- POST `/transferencias?origemId=1&destinoId=2&valor=25.00&descricao=Pix`
- GET `/transferencias/conta/{contaId}` — histórico de uma conta própria
- GET `/transferencias/{id}` — transferência em que o cliente é titular de uma das contas

**Cartões**
- POST `/cartoes/credito` e POST `/cartoes/debito` — JSON `{"contaId": 1, "senha": 1234}`
- GET `/cartoes/{id}`, `/cartoes/cliente/{clienteId}` e `/cartoes/conta/{numeroConta}` — cartões próprios
- PUT `/cartoes/{id}/ativar` e PUT `/cartoes/{id}/desativar`
- PUT `/cartoes/{id}/senha` — JSON `{"novaSenha": 4321}`
- POST `/cartoes/credito/{id}/gasto` — JSON `{"valor": 25.00}`
- GET `/cartoes/credito/{id}/fatura`
- POST `/cartoes/credito/{id}/pagar` e POST `/cartoes/credito/{id}/fechar`
- PUT `/cartoes/credito/{id}/limite` — JSON `{"limite": 1000.00}`
- POST `/cartoes/debito/{id}/pagar` — JSON `{"valor": 25.00}`
- PUT `/cartoes/debito/{id}/limite-diario` — JSON `{"novoLimite": 500.00}`

**Seguros**
- POST `/seguros/contratar/viagem/{cartaoId}`
- GET `/seguros/{id}` e GET `/seguros/cliente/{clienteId}`
- DELETE `/seguros/{id}/cancelar` — seguro contra fraude não pode ser cancelado

Valores monetários são `BigDecimal`, limitados a duas casas decimais e arredondados com `HALF_UP`. Depósitos, saques, compras e pagamentos precisam ser positivos.

### CORS para o frontend local

No perfil `demo`, o backend permite por padrão somente `http://localhost:5173` (porta padrão do Vite), sem wildcard. Se usar outra porta, configure a origem exata do dev server antes de iniciar a API; por exemplo, para Angular:

```powershell
$env:CORS_ALLOWED_ORIGIN="http://localhost:4200"
```

Nos demais perfis, `CORS_ALLOWED_ORIGIN` é obrigatório; não há uma origem de desenvolvimento permitida por padrão. O valor deve incluir protocolo, host e porta. Para conferir, envie um preflight `OPTIONS` ao backend com `Origin` igual à origem configurada e espere `Access-Control-Allow-Origin` com esse mesmo valor. Uma origem diferente deve ser recusada.

Com a API em execução no perfil `demo`, teste a origem padrão no PowerShell:

```powershell
curl.exe -i -X OPTIONS "http://localhost:8080/contas" `
  -H "Origin: http://localhost:5173" `
  -H "Access-Control-Request-Method: GET" `
  -H "Access-Control-Request-Headers: authorization"
```

O preflight deve retornar `200` e `Access-Control-Allow-Origin: http://localhost:5173`. Alterar `Origin` para uma origem não configurada deve retornar `403`.

### Erros

Os erros usam o mesmo formato JSON, sem stack trace ou detalhes internos:

```json
{
  "timestamp": "2026-12-29T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Dados de entrada inválidos.",
  "path": "/contas/1/deposito",
  "fields": {"valor": "deve ser maior ou igual a 0.01"}
}
```

As respostas usam `400` para entrada inválida, `401` para falta de autenticação, `403` para titularidade, `404` para recurso inexistente, `405` para método não permitido, `409` para conflito de estado e `422` para saldo insuficiente.

---

## Como Rodar o Projeto

1. Clonar o Repositório

git clone https://github.com/PedroHenri10/bancoDigitalProjetoFinalCDB.git

2. Importar no Eclipse

Vá em File > Import

Escolha Existing Maven Projects

Selecione a pasta do projeto clonado

Finalize com Finish


3. Executar a Aplicação

Localize a classe BancoDigitalProjetoFinalCdbApplication

Clique com o botão direito > Run As > Java Application


4. Testar com Postman ou Insomnia

A aplicação estará rodando em:
http://localhost:8080

---

### Banco de dados MySQL

O perfil padrão não contém credenciais. Configure `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` no ambiente antes de iniciar a aplicação. Exemplo PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/banco_digitalCDB"
$env:DB_USERNAME="seu_usuario"
$env:DB_PASSWORD="sua_senha"
```

Em banco já existente, faça backup e execute uma vez `src/main/resources/db/manual/convert-money-to-decimal.sql` para converter as colunas monetárias antigas para `DECIMAL(19,2)`. A conversão arredonda valores existentes para centavos. Em banco novo, o Hibernate cria as colunas com a escala definida pelas entidades.

### Demonstração local

O perfil `demo` usa H2 em memória, gera apenas dados fictícios e escuta somente em `127.0.0.1`. Inicie com `mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"`.

- Usuário/CPF: `52998224725`
- Senha: `Demo@1234`
- Banco temporário: recriado quando a aplicação reinicia
---

## Testes

Execute `.\mvnw.cmd test` na pasta do projeto. Os testes usam H2 no perfil `demo` e cobrem validação de transferências, saldo insuficiente, pagamento de fatura, cartão inativo, titularidade e preflight CORS.



---

Autor

💻 Pedro Henrique Nunes

🌐 https://www.linkedin.com/in/p-henrique-nunes

✉️ dinhonoliver@gmail.com
