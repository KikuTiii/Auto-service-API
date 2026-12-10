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

## Regras implementadas

- `ADMIN`: clientes, veículos, serviços, estoque e operações internas da OS.
- `CLIENTE`: consulta somente as próprias OS e aprova/rejeita orçamento somente das próprias OS.
- Senhas são armazenadas com BCrypt; o JWT usa assinatura HMAC-SHA256.
- O conteúdo do token não é criptografado. Não inclua senha, CPF/CNPJ ou dados sensíveis nos claims.
- A aplicação valida assinatura, emissor, audiência e expiração.

## Limitações conhecidas

Este fluxo é um MVP para estudo. A criação/entrega de contas de cliente depende de operação administrativa. Ainda faltam testes automatizados para login, expiração/assinatura inválida, papéis e isolamento entre clientes, além de rate limiting e processo de rotação de chaves.
