# Security e JWT (ambiente local)

## Configuração necessária

A aplicação agora exige `JWT_SECRET_BASE64`. Gere um segredo local de 256 bits no PowerShell e exporte-o apenas no terminal que iniciará a aplicação:

```powershell
$bytes = [byte[]]::new(32)
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
```

Para provisionar o primeiro administrador, configure também:

```powershell
$env:ADMIN_USERNAME = 'admin-local'
$env:ADMIN_PASSWORD = 'use-uma-senha-local-com-ao-menos-12-caracteres'
```

Não salve os valores reais no Git. O segredo JWT precisa ser o mesmo enquanto os tokens emitidos estiverem válidos. Em produção, use um gerenciador de segredos e HTTPS.

## Fluxo de uso

1. Inicie a aplicação com `JWT_SECRET_BASE64`, `ADMIN_USERNAME` e `ADMIN_PASSWORD` configurados.
2. Envie `POST /auth/login` com `{"username":"admin-local","password":"..."}`.
3. Envie o token retornado nas próximas chamadas: `Authorization: Bearer <accessToken>`.
4. O administrador cria a conta de um cliente existente com `POST /auth/clientes/{clienteId}/conta`, enviando `username` e uma senha temporária combinada por um canal seguro.
5. O cliente autentica em `/auth/login`. O token tem validade de 15 minutos e identifica o usuário pelo ID interno; para cliente, também inclui o ID interno do cliente.

As credenciais iniciais do cliente devem ser entregues fora da API por um canal seguro. O projeto ainda não tem e-mail, telefone, convite de uso único ou recuperação de senha.

## Swagger/OpenAPI

Com a aplicação em execução, abra `http://localhost:8080/swagger-ui.html`. A especificação OpenAPI em JSON fica em `http://localhost:8080/v3/api-docs`.

Para testar uma rota protegida no Swagger UI:

1. Execute `POST /auth/login` usando o usuário e a senha configurados.
2. Copie o campo `accessToken` da resposta.
3. Clique em **Authorize**, cole somente o token e confirme. A interface inclui o prefixo `Bearer` nas chamadas.
4. Escolha uma rota autorizada ao papel da conta. O token de administrador acessa as rotas administrativas; o token do cliente acessa somente as próprias OS e decisões de orçamento.

O endpoint de login é público. As operações administrativas e de OS documentadas exigem autenticação; Swagger UI e `/v3/api-docs` ficam públicos para facilitar o uso local.

## Regras implementadas

- `ADMIN`: clientes, veículos, serviços, estoque e operações internas da OS.
- `CLIENTE`: consulta somente as próprias OS e aprova/rejeita orçamento somente das próprias OS.
- Senhas são armazenadas com BCrypt; o JWT usa assinatura HMAC-SHA256.
- O conteúdo do token não é criptografado. Não inclua senha, CPF/CNPJ ou dados sensíveis nos claims.
- A aplicação valida assinatura, emissor, audiência e expiração.

## Limitações conhecidas

Este fluxo é um MVP para estudo. A criação/entrega de contas de cliente depende de operação administrativa. Há testes de integração para login, papéis, isolamento de OS, cadastros e estoque; ainda faltam cenários específicos para token expirado/assinatura inválida, além de rate limiting e processo de rotação de chaves.
