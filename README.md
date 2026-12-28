# Auto Service API

API REST para cadastro de clientes, veículos, serviços, peças e insumos, abertura e acompanhamento de ordens de serviço, controle de estoque e consulta do tempo médio de execução por serviço.

## Requisitos

- Docker Desktop com Docker Compose v2, ou Docker Engine e o plugin `docker compose`.
- Para executar testes diretamente no computador: JDK 17 ou superior e PowerShell no Windows (ou Bash em Linux/macOS).

## Executar com Docker Compose

1. Crie o arquivo de configuração local:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Gere uma chave JWT aleatória de 256 bits. No PowerShell:

   ```powershell
   $bytes = [byte[]]::new(32)
   [System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
   [Convert]::ToBase64String($bytes)
   ```

   Cole o resultado na variável `JWT_SECRET_BASE64` do `.env`. Altere também `POSTGRES_PASSWORD` e `ADMIN_PASSWORD`; a senha do administrador deve ter pelo menos 12 caracteres. Não use os valores de exemplo em ambientes compartilhados.

3. Construa a imagem e inicie a API e o PostgreSQL:

   ```powershell
   docker compose up --build -d
   ```

   O Compose aguarda o PostgreSQL ficar saudável antes de iniciar a API. Na primeira inicialização, o Flyway aplica as migrations e a aplicação cria a conta administrativa definida no `.env`.

4. Acompanhe a inicialização:

   ```powershell
   docker compose logs -f app
   ```

   A API fica disponível em `http://localhost:8080`. A interface Swagger fica em `http://localhost:8080/swagger-ui.html`; a especificação OpenAPI JSON fica em `http://localhost:8080/v3/api-docs`.

O PostgreSQL é publicado na porta `5433` do computador por padrão, evitando conflito com uma instalação local que use `5432`. Para mudar a porta, altere `POSTGRES_PORT` no `.env`.

## Fazer login e usar o JWT

Use as credenciais administrativas de `ADMIN_USERNAME` e `ADMIN_PASSWORD` no `.env`:

```powershell
$body = @{
    username = "admin-local"
    password = "substitua-pela-senha-do-seu-env"
} | ConvertTo-Json

$login = Invoke-RestMethod `
    -Method Post `
    -Uri "http://localhost:8080/auth/login" `
    -ContentType "application/json" `
    -Body $body

$login
```

Envie o token nas chamadas protegidas:

```powershell
Invoke-RestMethod `
    -Method Get `
    -Uri "http://localhost:8080/clientes" `
    -Headers @{ Authorization = "Bearer $($login.accessToken)" }
```

No Swagger UI, execute `POST /auth/login`, copie `accessToken`, clique em **Authorize** e cole o token sem o prefixo `Bearer`. A interface adiciona o prefixo às requisições. Rotas administrativas exigem `ADMIN`; clientes autenticados consultam e decidem orçamentos apenas das próprias OS.

Contas de clientes existentes são provisionadas por um administrador em `POST /auth/clientes/{clienteId}/conta`. O projeto ainda não possui fluxo de convite ou recuperação de senha; a senha inicial do cliente deve ser entregue por um canal seguro fora da API.

## Executar testes

Os testes de integração usam PostgreSQL. Inicie somente o banco pelo Compose:

```powershell
docker compose up -d db
```

Depois configure as variáveis no terminal (use os valores correspondentes ao `.env`) e execute o Maven Wrapper:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5433/auto_service"
$env:DB_USER = "auto_service"
$env:DB_PASSWORD = "substitua-pela-senha-do-seu-env"
$env:JWT_SECRET_BASE64 = "cole-a-chave-base64-do-seu-env"
.\mvnw.cmd test
```

No Linux/macOS, use `./mvnw test` e exporte as mesmas variáveis no shell.

### Cobertura dos domínios críticos

Com o PostgreSQL e as variáveis de teste configurados, execute:

```powershell
.\mvnw.cmd verify
```

O JaCoCo gera o relatório HTML em `target/site/jacoco/index.html` e verifica cobertura de linhas mínima de 80% nos pacotes `domain`, `domain.enums` e `service`. O comando `test` executa os testes, mas o relatório e a verificação são executados na fase `verify`.

## Kubernetes: desenvolvimento e produção

Os manifestos usam Kustomize: `k8s/base` contém os recursos compartilhados e `k8s/overlays/dev` e `k8s/overlays/prod` definem namespaces, configuração de ambiente e limites de escala.

```powershell
kubectl apply -k k8s/overlays/dev
kubectl apply -k k8s/overlays/prod
```

Cada namespace precisa do Secret `auto-service-api-secrets` com `DB_USER`, `DB_PASSWORD`, `JWT_SECRET_BASE64`, `ADMIN_USERNAME` e `ADMIN_PASSWORD`. Não versione esses valores. O PostgreSQL também deve estar acessível pelo Service indicado em `config.env`; no overlay de produção, substitua o endereço de exemplo pelo endpoint privado do banco escolhido. O HPA requer o Metrics Server. O overlay dev escala de 1 a 3 réplicas; o prod usa de 3 a 10.

## Parar os serviços

Para parar os containers mantendo os dados do PostgreSQL:

```powershell
docker compose down
```

Para apagar também o volume de dados do banco:

```powershell
docker compose down -v
```

O segundo comando remove permanentemente os dados armazenados no volume `postgres-data`.

## Banco de dados

O projeto usa PostgreSQL por ser um banco relacional open source com suporte a chaves estrangeiras, restrições e transações. Essas garantias atendem aos relacionamentos entre cliente, veículo, ordem de serviço, itens e estoque; o Flyway controla a evolução do esquema.

## Configuração e segurança

- `.env` contém segredos de desenvolvimento e é ignorado pelo Git. O arquivo `.env.example` contém somente valores de exemplo.
- Use uma chave JWT aleatória de pelo menos 256 bits e mantenha-a estável enquanto tokens emitidos ainda forem válidos. 
- As senhas não devem ser colocadas no README, no Dockerfile, no Compose ou em commits.
- Para execução sem Docker, configure PostgreSQL local e as variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET_BASE64`, `ADMIN_USERNAME` e `ADMIN_PASSWORD`; depois execute `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`).
