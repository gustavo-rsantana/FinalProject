# API de Orçamento com Spring AI

API REST para registrar e consultar transações financeiras. O projeto demonstra como integrar recursos de IA a uma aplicação Spring Boot sem misturar as responsabilidades do controlador, dos casos de uso e do domínio.

## O que o projeto fazia originalmente

A versão base recebia comandos de voz relacionados a gastos financeiros e executava operações reais na aplicação.

O fluxo principal era:

1. A pessoa usuária envia um arquivo de áudio para a API.
2. O áudio é convertido em texto pela transcrição da OpenAI.
3. O `ChatClient` interpreta a intenção do comando.
4. A IA usa Tool Calling para criar uma transação ou consultar transações de uma categoria.
5. A resposta final é convertida em áudio MP3 e devolvida para a pessoa usuária.

Além do fluxo com IA, a API já disponibilizava os endpoints abaixo:

| Método | Endpoint | Finalidade |
| --- | --- | --- |
| `POST` | `/transactions` | Cria uma transação financeira. |
| `GET` | `/transactions/{category}` | Lista transações de uma categoria. |
| `POST` | `/transactions/ai` | Processa um comando de voz e devolve a resposta em MP3. |

As categorias disponíveis são: `MANTIMENTOS`, `PHARMA` e `AUTO`.

## Tecnologias utilizadas

- Java 25 e Spring Boot
- Spring AI com OpenAI
  - `ChatClient`
  - Tool Calling
  - Transcrição de áudio
  - Geração de voz
- Spring Data JPA e MySQL
- Gradle
- JUnit 5 e Mockito

## Como executar

Pré-requisitos:

- Java 25
- MySQL em execução
- Chave de API da OpenAI para usar o fluxo de áudio

Defina a chave de API:

```bash
export OPENAI_API_KEY="sua_chave_aqui"
```

No Windows PowerShell:

```powershell
$env:OPENAI_API_KEY="sua_chave_aqui"
```

Inicie a aplicação:

```bash
./gradlew bootRun
```

Execute os testes:

```bash
./gradlew test
```

## Como testar o fluxo original

Crie uma transação. O campo `amount` deve ser informado em centavos:

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Mercado","category":"MANTIMENTOS","amount":1250}'
```

Liste as transações de uma categoria:

```bash
curl http://localhost:8080/transactions/MANTIMENTOS
```

Para o fluxo de voz, envie um arquivo de áudio em português:

```bash
curl -X POST http://localhost:8080/transactions/ai -F "file=@comando.m4a" --output resposta.mp3
```

## Melhorias implementadas

### Resumo de gastos por categoria

Foi criado o endpoint abaixo para consultar quantas transações existem em uma categoria e o valor total gasto:

| Método | Endpoint | Finalidade |
| --- | --- | --- |
| `GET` | `/transactions/{category}/summary` | Retorna quantidade de transações e total gasto na categoria. |

Exemplo:

```bash
curl http://localhost:8080/transactions/MANTIMENTOS/summary
```

Resposta esperada:

```json
{
  "category": "MANTIMENTOS",
  "transactionCount": 2,
  "totalAmount": 18.25
}
```

### Consulta pela IA

A nova função também foi registrada como ferramenta para o `ChatClient`. Assim, a pessoa usuária pode perguntar por áudio, por exemplo:

> “Quanto gastei no mercado?”

A IA identifica a categoria e usa a ferramenta `get-category-summary` para obter os dados reais no banco antes de montar a resposta.

### Validações de transação

Antes de salvar uma transação, a API agora verifica se:

- a descrição foi informada;
- a categoria foi informada;
- o valor é maior que zero.

### Correção de valores monetários

Os valores são registrados em centavos e agora são corretamente convertidos para reais nas respostas da API. Por exemplo, `1250` centavos é retornado como `12.50` reais.

### Testes adicionados

Foram criados testes unitários para:

- cálculo da quantidade e do total no resumo por categoria;
- rejeição de transações com valor zero ou negativo;
- rejeição de transações sem descrição.

## Resumo do que foi adicionado

- Novo caso de uso para resumir gastos por categoria.
- Novo endpoint: `GET /transactions/{category}/summary`.
- Nova ferramenta de IA: `get-category-summary`.
- Validações de dados antes da persistência.
- Conversão correta de centavos para reais nas respostas.
- Testes unitários das regras adicionadas.
- Documentação atualizada com exemplos de uso.

## Aprendizados

Esta evolução mostra que a mesma regra de negócio pode ser reutilizada pela API REST e pela IA. O controlador trata as requisições HTTP, os casos de uso concentram as regras da aplicação e a IA apenas escolhe qual ferramenta autorizada deve executar.
