# 💾 Pokédex Full Stack — React + Spring Boot + MongoDB

Atividade 04 da disciplina **Desenvolvimento e Integração de Aplicações Web**.

A Pokédex da Atividade 03 deixou de ler o `pokedex-data.json` e passou a consumir uma **API REST em Spring Boot**, que guarda os dados no **MongoDB**. Os dados iniciais vêm do **`Script_Pokedex.sql`**.

```text
Script_Pokedex.sql
        ↓  (lido e convertido pela API na primeira execução)
     MongoDB
        ↓
Spring Boot REST API  (http://localhost:8080/api)
        ↓
   React + Vite       (http://localhost:5173)
```

| Pokédex | Detalhes |
| --- | --- |
| ![Pokédex](docs/pokedex.png) | ![Detalhes](docs/detalhes.png) |
| **Cadastro / edição** | **Treinadores (tema escuro)** |
| ![Formulário](docs/formulario.png) | ![Treinadores](docs/treinadores-dark.png) |

---

## ✅ Funcionalidades

**Requisitos da atividade**

- 🐾 Lista de Pokémon carregada da API (`GET /api/pokemons`)
- 🔎 Pesquisa por nome ou número, feita no MongoDB enquanto o usuário digita
- 🧬 Filtro por tipo, também feito no MongoDB (`?type=`)
- 📄 Detalhes do Pokémon buscados na API (`GET /api/pokemons/{id}`)
- 📊 Atributos em barras de progresso (HP, Attack, Defense, Special Attack, Special Defense, Speed e total)
- ➕ Cadastro, ✏️ edição e 🗑️ exclusão pela API, com as alterações salvas no MongoDB
- ⚠️ Mensagens para carregamento, erro de conexão, lista vazia e erros de validação

**Desafios opcionais**

- 🧬 Consulta de Pokémon por tipo pela API
- 🧑‍🚀 Treinadores salvos no MongoDB (coleção `trainers`)
- 🔗 Relação entre treinadores e Pokémon: tela de treinadores com o time de cada um e, nos detalhes do Pokémon, os treinadores que o possuem
- 🔎 Busca por nome através da API
- Extras da Atividade 03 mantidos: ordenação por qualquer atributo, Pokémon aleatório, tema escuro e layout responsivo

---

## 🧰 Tecnologias

| Camada | Tecnologias |
| --- | --- |
| Frontend | React 19, Vite 8, CSS puro |
| Backend | Java 17+, Spring Boot 3.5, Spring Web, Spring Data MongoDB, Bean Validation |
| Banco | MongoDB (Atlas ou local) |

---

## 📁 Organização

```text
pokedex/
├── backend/                          # API REST Spring Boot
│   ├── src/main/java/br/com/pokedex/
│   │   ├── controller/               # PokemonController, PokemonTypeController, TrainerController
│   │   ├── service/                  # regras de negócio (validação de tipos, IDs, nomes...)
│   │   ├── repository/               # interfaces MongoRepository
│   │   ├── model/                    # documentos: Pokemon, PokemonType, Trainer
│   │   ├── dto/                      # PokemonRequest (entrada), TrainerResponse (saída)
│   │   ├── seed/                     # leitura do Script_Pokedex.sql e carga inicial do MongoDB
│   │   ├── exception/                # erros da API em JSON (404, 400, 409)
│   │   └── config/                   # CORS
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── data/Script_Pokedex.sql   # cópia do script usada na carga inicial
│   ├── src/test/                     # testes do parser SQL e do controller
│   ├── api-requests.http             # exemplos de requisições
│   ├── .env.example                  # modelo das variáveis de ambiente
│   ├── mvnw / mvnw.cmd               # Maven Wrapper (não precisa instalar o Maven)
│   └── pom.xml
│
├── frontend/                         # Pokédex React + Vite (Atividade 03 integrada)
│   ├── src/
│   │   ├── components/               # Header, SearchBar, TypeFilter, PokemonCard, PokemonDetails, PokemonForm...
│   │   ├── css/                      # estilos de cada componente
│   │   ├── services/api.js           # todas as chamadas à API REST
│   │   ├── hooks/                    # useDebounce, useTheme
│   │   ├── utils/pokemon.js          # cores dos tipos, imagens, ordenação
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── .env.example
│   └── package.json
│
├── docs/                             # capturas de tela
├── docker-compose.yml                # (opcional) MongoDB local
├── Script_Pokedex.sql
└── README.md
```

---

## 🗄️ Modelagem no MongoDB

O script SQL tem 5 tabelas. No MongoDB elas viraram 3 coleções:

| SQL | MongoDB | Como ficou |
| --- | --- | --- |
| `Pokemon` + `Rel_Pokemon_Type` + `Types` | `pokemons` | Os tipos ficam **embutidos** no Pokémon como lista de nomes. A aplicação sempre precisa deles juntos, então não há "join". |
| `Types` | `types` | Lista de tipos válidos, usada no filtro e para validar o cadastro. |
| `Trainers` + `Rel_Trainer_Pokemon` | `trainers` | O time vira uma lista de **referências** (`pokemonIds`). Assim, editar um Pokémon atualiza o time de todos os treinadores. |

Exemplos de documentos:

```json
// pokemons
{ "_id": 25, "name": "Pikachu", "hp": 35, "attack": 55, "defense": 30,
  "specialAttack": 50, "specialDefense": 40, "speed": 90, "types": ["Electric"] }

// types
{ "_id": 5, "name": "Electric" }

// trainers
{ "_id": 6, "name": "Koga", "badges": 5, "pokemonIds": [48, 48, 48, 49] }
```

Observações sobre os dados do script:

- O **Mew (#151)** não tem tipo em `Rel_Pokemon_Type`; na carga ele recebe o tipo `Typeless`, que existe na tabela `Types`.
- IDs repetidos em `Rel_Trainer_Pokemon` foram mantidos (o Koga tem três Venonat e o Lance tem dois Dragonite).
- Ao excluir um Pokémon, ele também sai do time dos treinadores.

### Como o script SQL é carregado

Não é preciso MySQL. Quando a API inicia, a classe `DatabaseSeeder`:

1. verifica se as coleções estão vazias;
2. lê `Script_Pokedex.sql` e interpreta os comandos `INSERT INTO` (`SqlInsertParser`);
3. converte as tabelas para documentos (`PokedexSeedData`) e grava no MongoDB.

Se as coleções já tiverem dados, nada é sobrescrito. Para voltar aos dados originais, rode uma vez com `SEED_RESET=true`.

---

## 🔐 Configuração do MongoDB

As credenciais **não ficam no código**. A API lê a variável de ambiente `MONGODB_URI`, ou o arquivo `backend/.env`, que está no `.gitignore`.

### Opção A — MongoDB Atlas (recomendado)

1. Crie uma conta e um cluster gratuito (M0) em <https://www.mongodb.com/cloud/atlas>.
2. Em **Database Access**, crie um usuário com senha.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` para testes).
4. Em **Database → Connect → Drivers**, copie a *connection string*.
5. Crie o arquivo de configuração:

   ```bash
   cd backend
   cp .env.example .env        # Windows: copy .env.example .env
   ```

6. Edite `backend/.env`:

   ```properties
   MONGODB_URI=mongodb+srv://usuario:senha@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority
   MONGODB_DATABASE=pokedex
   ```

   > Caracteres especiais na senha precisam ser codificados (ex.: `@` → `%40`, `#` → `%23`).

O arquivo `.env` é lido quando a API é iniciada **de dentro da pasta `backend/`**. Se a sua IDE iniciar a aplicação a partir de outra pasta, configure `MONGODB_URI` como variável de ambiente na configuração de execução da IDE.

### Opção B — MongoDB local

Sem `MONGODB_URI`, a API usa `mongodb://localhost:27017/pokedex`. Para subir um MongoDB local com Docker:

```bash
docker compose up -d
```

(ou instale o [MongoDB Community Server](https://www.mongodb.com/try/download/community)).

### Variáveis disponíveis

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `MONGODB_URI` | `mongodb://localhost:27017/pokedex` | String de conexão |
| `MONGODB_DATABASE` | `pokedex` | Nome do banco |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` | Origens do frontend liberadas |
| `SEED_ENABLED` | `true` | Carrega o script SQL quando as coleções estão vazias |
| `SEED_RESET` | `false` | Apaga as coleções e recarrega o script ao iniciar |
| `PORT` | `8080` | Porta da API |

---

## ▶️ Como executar

Pré-requisitos: **Java 17+** (JDK), **Node.js 20.19+** (ou 22.12+) e um MongoDB (Atlas ou local).

### 1. Backend (Spring Boot)

```bash
cd backend
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Na primeira execução o log mostra a carga do script:

```text
18 tipos inseridos na coleção types
151 Pokémon inseridos na coleção pokemons
12 treinadores inseridos na coleção trainers
```

Teste no navegador: <http://localhost:8080/api/pokemons/25>

Para rodar os testes: `./mvnw test`

### 2. Frontend (React + Vite)

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

Acesse <http://localhost:5173>.

Se a API estiver em outro endereço, crie `frontend/.env` a partir do `.env.example`:

```properties
VITE_API_URL=http://localhost:8080/api
```

---

## 🌐 API REST

Base: `http://localhost:8080/api`

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `GET` | `/pokemons` | Lista todos os Pokémon (ordenados pelo número) |
| `GET` | `/pokemons?search=char` | Busca por parte do nome, ou pelo número exato se for numérico |
| `GET` | `/pokemons?type=Fire` | Filtra por tipo (pode ser combinado com `search`) |
| `GET` | `/pokemons/{id}` | Busca um Pokémon pelo ID |
| `POST` | `/pokemons` | Cadastra um Pokémon |
| `PUT` | `/pokemons/{id}` | Atualiza um Pokémon |
| `DELETE` | `/pokemons/{id}` | Remove um Pokémon (e o tira dos times dos treinadores) |
| `GET` | `/pokemons/{id}/trainers` | Treinadores que possuem o Pokémon |
| `GET` | `/types` | Lista os tipos |
| `GET` | `/trainers` | Lista os treinadores com os Pokémon de cada um |
| `GET` | `/trainers/{id}` | Busca um treinador |

### Corpo do `POST` / `PUT`

```json
{
  "id": 152,
  "name": "Chikorita",
  "hp": 45,
  "attack": 49,
  "defense": 65,
  "specialAttack": 49,
  "specialDefense": 65,
  "speed": 45,
  "types": ["Grass"],
  "imageUrl": null
}
```

- `id` é opcional no `POST`: sem ele, a API usa o próximo número livre. No `PUT` o ID vem da URL.
- `name` é obrigatório e não pode repetir o nome de outro Pokémon.
- Os atributos vão de **1 a 255**.
- `types` precisa ter 1 ou 2 tipos que existam na coleção `types` (maiúsculas e minúsculas não importam).
- `imageUrl` é opcional. Sem ela, o frontend usa a imagem oficial da PokéAPI.

### Respostas de erro

| Status | Quando |
| --- | --- |
| `400 Bad Request` | Dados inválidos (campo vazio, atributo fora do intervalo, tipo desconhecido) |
| `404 Not Found` | Pokémon ou treinador inexistente |
| `409 Conflict` | ID ou nome já cadastrado |

```json
{
  "timestamp": "2026-12-01T19:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Dados inválidos",
  "path": "/api/pokemons",
  "details": ["O nome é obrigatório", "HP deve estar entre 1 e 255"]
}
```

O arquivo [`backend/api-requests.http`](backend/api-requests.http) tem exemplos prontos para o VS Code (extensão REST Client) ou IntelliJ. As mesmas requisições podem ser feitas no Postman, Insomnia ou Thunder Client.

---

## ⚛️ O que mudou no frontend em relação à Atividade 03

- O `pokedex-data.json` foi removido. Todas as leituras e gravações passam por `src/services/api.js`.
- A pesquisa e o filtro por tipo são enviados para a API (`?search=` e `?type=`), com *debounce* de 300 ms para não fazer uma requisição por tecla.
- Os detalhes buscam o Pokémon atualizado e os treinadores dele na API.
- Novo formulário (modal) para cadastrar e editar, com validação antes do envio e exibição dos erros devolvidos pela API.
- Botão de exclusão com confirmação.
- A ordenação continua no navegador, sobre a lista que veio da API.

---

## 🖼️ Imagens

As imagens dos Pokémon são as artes oficiais do repositório [PokeAPI/sprites](https://github.com/PokeAPI/sprites), carregadas pelo número do Pokémon (`.../sprites/pokemon/other/official-artwork/{id}.png`). Para números sem imagem, ou se a imagem falhar, aparece uma Pokébola. Pokémon cadastrados podem ter a própria `imageUrl`.

---

## 👥 Dupla

| Nome | GitHub |
| --- | --- |
| _Arthur Gabriel de Oliveira_ | _@arturity7_ |
| _Pedro Felipe Bastos_ | _@PedroFelipeBastos_ |

Desenvolvido em *Pair Programming*.
