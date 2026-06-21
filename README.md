# TLS 1.2 - Suporte no Java

## Versão mínima

A versão mínima do Java que habilita o TLS 1.2 **por padrão** (sem alteração de código) é:

> **Java 7 update 131 (1.7.0_131)**

### Detalhamento por versão

| Versão | TLS 1.2 |
|---|---|
| Java 7u1 – 7u3 | Sem suporte |
| Java 7u4 – 7u130 | Suportado, mas **desabilitado por padrão** |
| **Java 7u131+** | **Habilitado por padrão** |
| Java 8+ | Habilitado por padrão |

### Habilitação manual (Java 7u4 – 7u130)

Caso não seja possível atualizar para 7u131+, o TLS 1.2 pode ser habilitado manualmente:

**Via código:**

```java
SSLContext context = SSLContext.getInstance("TLSv1.2");
context.init(null, null, null);
```

**Via propriedade de sistema:**

```
-Dhttps.protocols=TLSv1.2
```

## Cipher suites

### Ciphers recomendados

Os ciphers mais seguros para uso com TLS 1.2, disponíveis a partir do Java 7u131:

| Cipher suite | Destaque |
|---|---|
| `TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384` | Mais seguro — AES-256 + GCM + forward secrecy |
| `TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256` | Boa performance — AES-128 + GCM + forward secrecy |
| `TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384` | Para certificados ECDSA |
| `TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256` | Para certificados ECDSA, mais rápido |

### Por que esses ciphers?

- **ECDHE** — forward secrecy: sessões passadas permanecem protegidas mesmo se a chave privada vazar no futuro
- **AES-GCM** — modo autenticado que protege confidencialidade e integridade em uma operação, sem vulnerabilidades do modo CBC (BEAST, POODLE)
- **SHA256/SHA384** — hashes robustos para integridade

### Ciphers a evitar

Qualquer cipher contendo: `RC4`, `DES`, `3DES`, `MD5`, `NULL`, `EXPORT`, `anon`

## Aplicação de teste

Este projeto inclui três aplicações Java para validação do TLS 1.2:

- `TLS12Test.java` — teste standalone que verifica os protocolos suportados e faz uma conexão HTTPS real.
- `TLSInfoServer.java` — servidor HTTP que expõe o endpoint `GET /tls` retornando um JSON com protocolos e cipher suites. Pode ser chamado via Postman ou qualquer cliente HTTP.
- `CipherCheck.java` — lista todos os ciphers habilitados e os ciphers GCM suportados.

### Como executar

```powershell
# Compilar
.\jdk7\zulu7.56.0.11-ca-jdk7.0.352-win_x64\bin\javac.exe TLS12Test.java TLSInfoServer.java CipherCheck.java

# Executar teste standalone
.\jdk7\zulu7.56.0.11-ca-jdk7.0.352-win_x64\bin\java.exe -cp . TLS12Test

# Verificar ciphers disponíveis
.\jdk7\zulu7.56.0.11-ca-jdk7.0.352-win_x64\bin\java.exe -cp . CipherCheck

# Iniciar servidor HTTP (porta 8080)
.\jdk7\zulu7.56.0.11-ca-jdk7.0.352-win_x64\bin\java.exe -cp . TLSInfoServer
```

### Exemplo de resposta do endpoint

```
GET http://localhost:8080/tls
```

```json
{
  "java_version": "1.7.0_352",
  "java_vendor": "Azul Systems, Inc.",
  "supported_protocols": ["SSLv2Hello", "SSLv3", "TLSv1", "TLSv1.1", "TLSv1.2"],
  "enabled_protocols": ["TLSv1.2"],
  "tls_1_2_enabled_by_default": true,
  "recommended_ciphers": [
    "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384",
    "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256",
    "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
    "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
  ],
  "secure_ciphers": ["..."],
  "insecure_ciphers": []
}
```
