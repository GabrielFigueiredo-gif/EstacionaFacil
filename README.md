# EstacionaFácil

API REST para o controle de um estacionamento privado: cadastro de vagas e veículos, registro de entrada e saída, alocação automática de vaga e cálculo do valor a pagar, incluindo recarga de veículos elétricos.

Projeto da disciplina **Oficina Prática Backend I** (UNIESP).

**Integrantes:** Celso Fernandes ([@Celso-Fernandes-ON](https://github.com/Celso-Fernandes-ON)), Gabriel Figueiredo ([@GabrielFigueiredo-gif](https://github.com/GabrielFigueiredo-gif)) e Arthur Mendes ([@Mendzin](https://github.com/Mendzin)).

## Tecnologias

- Java 21 e Maven (wrapper incluído)
- Spring Boot 4.1 (Web MVC, Data JPA, Validation)
- PostgreSQL com migrations do Flyway
- Lombok

## Como rodar

**Pré-requisitos:** Java 21 e PostgreSQL em execução na porta 5432.

1. Crie o banco de dados:

   ```sql
   CREATE DATABASE vagas;
   ```

2. Defina a senha do usuário `postgres` na variável de ambiente `DB_PASSWORD`:

   ```bash
   # Linux / macOS / Git Bash
   export DB_PASSWORD=sua_senha

   # PowerShell
   $env:DB_PASSWORD="sua_senha"
   ```

   No IntelliJ, use *Run > Edit Configurations > Environment variables*.

3. Suba a aplicação:

   ```bash
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```

A API fica em `http://localhost:8080`. O Flyway cria as tabelas na primeira subida, e o Hibernate roda com `ddl-auto=validate`, ou seja, só confere se as entidades batem com o banco.

**Erro `Migration checksum mismatch`:** acontece quando uma migration já aplicada no seu banco local foi alterada no repositório. Em desenvolvimento, recrie o banco (`DROP DATABASE vagas; CREATE DATABASE vagas;`) e suba de novo.

**Testes:** `./mvnw test`. O `CalculadoraDeValorTest` não precisa de banco. O `SmartApplicationTests` sobe a aplicação inteira e precisa do PostgreSQL configurado.

## Estrutura do projeto

```
src/main/java/com/estaciona/smart
├── controller   rotas HTTP: recebem a requisição, validam e devolvem o status
├── services     regras de negócio e transações
├── repository   acesso ao banco (Spring Data JPA)
├── entities     entidades JPA e as regras de transição de estado
├── dto          objetos de entrada (Request) e saída (Response)
└── infra        tratamento de erros, exceções e configurações
src/main/resources
├── application.properties
└── db/migration   scripts do Flyway (V01, V02, V03)
```

## Regras de negócio

### Vagas

- **Tipos** (`Type`): `MOTO`, `CONVENCIONAL` e `ELETRICO` (vaga com carregador).
- **Status**: `LIVRE`, `OCUPADO` e `OBSTRUIDO` (bloqueio temporário, por exemplo para manutenção).
- **Desativar** é exclusão lógica (`active = false`) e é diferente de obstruir. Vaga ocupada não pode ser desativada, obstruída nem alterada.
- O nome da vaga é único e normalizado (sem espaços nas pontas e em minúsculas).

### Veículos

- Identificados pela placa, que é única e normalizada (maiúsculas, sem espaços). Aceita o padrão antigo (`ABC1234`) e o Mercosul (`ABC1D23`).
- A placa não pode ser alterada e o veículo não pode ser excluído, para preservar o histórico.
- O tipo do veículo só pode mudar se ele não tiver permanência ativa.
- `PUT /veiculos/{id}` é parcial: só os campos enviados são alterados.

### Permanências

- **Status**: `ATIVA`, `FINALIZADA` e `CANCELADA`.
- Cada veículo tem no máximo uma permanência ativa, e cada vaga também.
- **Entrada:** se a placa já está cadastrada, basta informá-la. Se for nova, é preciso enviar também `make`, `model` e `type`, e o veículo é cadastrado na própria entrada.
- **Alocação da vaga:** o tipo da vaga é igual ao tipo do veículo e vence a vaga livre de menor nome. Veículo elétrico tenta primeiro uma vaga `ELETRICO` e, se não houver, usa uma `CONVENCIONAL`. Moto e convencional nunca usam vaga elétrica. Sem vaga disponível, a entrada é recusada com 409.
- **Observação** (até 200 caracteres): pode ser informada na entrada, na saída e editada depois. Cada edição substitui a anterior, e uma permanência cancelada não aceita edição. Texto em branco vira vazio.
- **Cancelamento:** só permanências `ATIVA` podem ser canceladas, e a vaga é liberada.

### Cálculo do valor (na saída)

1. O tempo é medido em minutos completos entre a entrada e a saída.
2. Até a **tolerância** (`parking.tolerance`), o estacionamento custa `0,00`.
3. Acima dela, as horas cobradas são o tempo arredondado para cima (61 minutos contam 2 horas).
4. Em vaga **elétrica**, desconta-se `parking.free-hours` das horas cobradas.
5. `custo do estacionamento = horas cobradas × tarifa por hora do tipo do veículo`.
6. `custo da recarga = kWh × preço do kWh`, só em vaga elétrica. O kWh é informado pelo operador na saída: obrigatório em vaga elétrica e proibido nas demais.
7. `valor total = estacionamento + recarga`, com 2 casas decimais (arredondamento `HALF_UP`).

O cálculo é feito no backend e nunca vem do cliente.

### Concorrência

A escolha da vaga na entrada usa lock pessimista com `SKIP LOCKED`: duas entradas simultâneas nunca pegam a mesma vaga, e cada uma segue para a próxima livre. Operações que mudam a vaga (atualizar, obstruir, desativar...) também travam a linha. Como última proteção, o banco tem índices únicos parciais que impedem duas permanências ativas para o mesmo veículo ou a mesma vaga.

## Configuração das tarifas

Em `src/main/resources/application.properties`:

| Chave | Valor atual | Significado |
|---|---|---|
| `parking.tolerance` | `5m` | tempo sem cobrança |
| `parking.free-hours` | `1` | horas grátis na vaga elétrica |
| `parking.price-per-kwh` | `0.7` | preço do kWh |
| `parking.hourly-rate.moto` | `7.00` | hora de moto |
| `parking.hourly-rate.convencional` | `15.00` | hora de veículo convencional |
| `parking.hourly-rate.eletrico` | `15.00` | hora de veículo elétrico |

A tolerância aceita unidades (`5m`, `300s`, `1h`). Todos os tipos precisam ter tarifa, senão a aplicação não sobe.

## Rotas

### Vagas — `/vagas`

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/vagas` | cadastra uma vaga | 201 |
| GET | `/vagas` | lista as vagas ativas. Filtros: `?status=LIVRE\|OCUPADO\|OBSTRUIDO` e `?ativo=false` (inativas) | 200 |
| GET | `/vagas/{id}` | busca uma vaga | 200 |
| PUT | `/vagas/{id}` | atualiza nome e tipo (os dois obrigatórios) | 200 |
| DELETE | `/vagas/{id}` | desativa a vaga | 204 |
| PATCH | `/vagas/{id}/reativar` | reativa uma vaga desativada | 204 |
| PATCH | `/vagas/{id}/obstruir` | obstrui a vaga | 204 |
| PATCH | `/vagas/{id}/desobstruir` | libera uma vaga obstruída | 204 |

### Veículos — `/veiculos`

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/veiculos` | cadastra um veículo | 201 |
| GET | `/veiculos` | lista os veículos | 200 |
| GET | `/veiculos/{id}` | busca por id | 200 |
| GET | `/veiculos/placa/{placa}` | busca por placa | 200 |
| PUT | `/veiculos/{id}` | atualiza marca, modelo e/ou tipo (parcial) | 200 |

### Permanências — `/permanencias`

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/permanencias/entrada` | registra a entrada e aloca a vaga | 201 |
| PATCH | `/permanencias/{placa}/saida` | registra a saída e calcula o valor | 200 |
| PUT | `/permanencias/{id}` | edita a observação | 200 |
| DELETE | `/permanencias/{id}` | cancela a permanência | 204 |
| GET | `/permanencias` | lista (padrão: só as ativas). Filtros: `?status=` e `?placa=` | 200 |
| GET | `/permanencias/{id}` | busca por id (ticket) | 200 |

### Paginação

As listagens aceitam `?page=0&size=10&sort=campo,asc`. A resposta tem este formato:

```json
{
  "content": [ ... ],
  "page": { "size": 10, "number": 0, "totalElements": 25, "totalPages": 3 }
}
```

Lista vazia devolve `200` com `content: []`, não é erro.

### Exemplos

**Entrada de veículo novo** — `POST /permanencias/entrada`

```json
{
  "licensePlate": "ABC1234",
  "make": "Fiat",
  "model": "Uno",
  "type": "CONVENCIONAL",
  "observation": "Arranhão na porta traseira"
}
```

Para um veículo já cadastrado, basta `{ "licensePlate": "ABC1234" }`.

**Saída em vaga elétrica** — `PATCH /permanencias/ELE1A23/saida`

```json
{ "kwhConsumed": 10.0, "observation": "Carga completa" }
```

Resposta, para 90 minutos de permanência (1 hora cobrada depois da hora grátis):

```json
{
  "ticket": 3,
  "licensePlate": "ELE1A23",
  "vacancyName": "e-01",
  "dateStart": "2026-12-01T10:00:00",
  "dateEnd": "2026-12-01T11:30:00",
  "minutes": 90,
  "chargedHours": 1,
  "kwhConsumed": 10.00,
  "costParking": 15.00,
  "costCharging": 7.00,
  "amountPaid": 22.00,
  "observation": "Carga completa"
}
```

Em vaga comum, o corpo da saída é opcional (`kwhConsumed` não deve ser enviado).

## Tratamento de erros

Erros de regra e de recurso usam o formato `{ "code": "...", "message": "..." }`. Erros de validação dos campos devolvem uma lista `[{ "field": "...", "message": "..." }]`.

| Código | HTTP | Quando |
|---|---|---|
| `REGRA_DE_NEGOCIO` | 400 | regra violada (vaga ocupada, permanência cancelada...) |
| `NAO_ENCONTRADO` | 404 | registro inexistente |
| `CONFLITO` | 409 | duplicidade ou sem vaga disponível |
| `TIPO_INVALIDO` | 400 | valor de enum inválido |
| `VALOR_INVALIDO` | 400 | valor com tipo errado no JSON |
| `JSON_INVALIDO` | 400 | JSON malformado ou ausente |
| `PARAMETRO_INVALIDO` | 400 | parâmetro de URL inválido ou ordenação inexistente |
| `METODO_NAO_PERMITIDO` | 405 | método HTTP não aceito na rota |
| `TIPO_MIDIA_NAO_SUPORTADO` | 415 | `Content-Type` diferente de JSON |
| `ROTA_NAO_ENCONTRADA` | 404 | rota inexistente |
| `ERRO_INTERNO` | 500 | erro inesperado (o detalhe fica no log) |

## Guia para quem vai programar

**Qual exceção usar**

| Situação | Exceção | Resposta |
|---|---|---|
| Regra de negócio violada, por exemplo uma transição de estado inválida na entidade | `IllegalArgumentException` | 400 `REGRA_DE_NEGOCIO` |
| Registro não existe | `EntityNotFoundException` | 404 `NAO_ENCONTRADO` |
| Duplicidade ou falta de vaga | `ConflictException` | 409 `CONFLITO` |

**Padrões do código**

- **Idioma:** o código (classes, métodos, campos, tabelas, DTOs) fica em inglês. O que o cliente vê fica em português: rotas, parâmetros de URL, mensagens e códigos de erro e valores de enum. Os nomes dos campos do JSON ficam em inglês.
- **DTOs:** `{Entidade}{Ação}{Request|Response}`, por exemplo `VacancyCreateRequest` e `StayExitResponse`.
- **Camadas:** o controller só recebe e devolve HTTP, sem regra. As regras de estado ficam nos métodos das entidades, e as que dependem do banco ficam no service.
- **Injeção:** `@RequiredArgsConstructor` com campos `private final`. Não use `@Autowired` em campo.
- **Transações:** todo método do service que altera dados leva `@Transactional` (do Spring: `org.springframework.transaction.annotation`), e as consultas levam `@Transactional(readOnly = true)`.
- **Atualização:** o `PUT` sempre leva o id na URL, nunca no corpo.
- **Migrations:** depois de mergeada na `main`, uma migration não se edita. Qualquer ajuste vai em uma nova (`V04__...`).
- **Normalização:** placa e nome de vaga têm um único método de normalização na entidade (`Vehicle.normalizePlate` e `Vacancy.normalizeName`). Use sempre ele.

## Testes manuais

A coleção do Insomnia está em [`docs/EstacionaFacil.yaml`](docs/EstacionaFacil.yaml): importe no Insomnia e execute as pastas na ordem Vagas, Veículos e Permanências, a partir de um banco recém-criado. Cada requisição traz o resultado esperado na aba Docs.

O script `scripts/teste_concorrencia.py` dispara várias entradas ao mesmo tempo para conferir que duas delas nunca pegam a mesma vaga.
