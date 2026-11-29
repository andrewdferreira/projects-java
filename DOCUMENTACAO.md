# Documentação do Sistema de Projetos

## 1. Descrição do sistema

O **Sistema de Projetos** é uma aplicação de gerenciamento de portfólio de projetos desenvolvida em **Java 21** com Maven, como projeto acadêmico do curso de Análise e Desenvolvimento de Sistemas. Ele permite cadastrar, consultar, editar, excluir, filtrar e visualizar estatísticas de projetos, cada um com **nome, descrição, categoria e status**.

O sistema é composto por três partes que compartilham os mesmos dados:

| Parte | Tecnologia | Função |
| ----- | ---------- | ------ |
| **Aplicação desktop** | Java Swing + FlatLaf | Interface gráfica com formulário, tabela, filtros e telas de gráficos (pizza e barras). |
| **API REST** | Javalin + Jackson (porta `7070`) | Expõe os endpoints `/api/projetos`, `/api/categorias`, `/api/status` e `/api/login`. |
| **Interface web** | HTML, CSS e JavaScript puro (pasta `web/`) | Consome a API e oferece as mesmas operações do desktop, com dashboard de KPIs e gráficos em canvas. |

### Arquitetura em camadas

| Pacote | Responsabilidade |
| ------ | ---------------- |
| `model` | Entidade `Projeto` (id, nome, descrição, categoria, status). |
| `dao` | Persistência em arquivo CSV (`src/dao/projetos.csv`). |
| `service` | Regras de negócio sobre os projetos (`ProjetoService`). |
| `api` | Rotas HTTP, interceptadores de log e tratamento global de exceções. |
| `view` | Telas Swing: login, projetos e gráficos. |
| `util` | Logs estruturados (`LogConfig`) e autenticação (`Autenticacao`). |

### Fluxo de uso

1. Ao executar `Main`, são iniciados os logs, a API REST e a interface Swing.
2. **Desktop:** abre-se primeiro a janela de login. Com a senha correta, a tela de projetos é exibida; ao cancelar ou fechar o login, a aplicação encerra.
3. **Web:** ao abrir `web/index.html`, uma tela de login cobre a página. A senha é validada pela API (`POST /api/login`) e, se correta, a lista de projetos é carregada. O botão **Sair** volta à tela de login.
4. Dentro do sistema, o usuário cadastra, edita, exclui e filtra projetos e abre os gráficos analíticos (KPIs, pizza por status e barras por categoria). Ambas as interfaces se atualizam automaticamente a cada poucos segundos.

### Login

- Acesso por **senha única, sem usuário e sem criptografia**, conforme o escopo acadêmico.
- Senha padrão: `admin123`, definida em `src/util/Autenticacao.java` (um único lugar, usado por desktop e web).
- Tentativas de login (sucesso ou falha) são registradas em `access.log`.
- **Limitação conhecida:** o login controla apenas o acesso às telas. Os endpoints de dados da API (`/api/projetos` etc.) continuam abertos, pois a proteção não exigia token nem criptografia.

### Logs

O sistema grava cinco tipos de log em `logs/`: `application.log` (ciclo de vida), `access.log` (acessos e logins), `audit.log` (criação, alteração e exclusão de projetos), `error.log` (falhas de validação e de CSV) e `api.log` (método, rota, status e latência das requisições).

---

## 2. Requisitos funcionais

| ID | Requisito |
| -- | --------- |
| **RF01** | **Autenticação por senha:** o sistema deve exigir uma senha na abertura das interfaces desktop e web, bloqueando o acesso às demais funcionalidades até que a senha correta seja informada, e permitir sair (logout) na web. |
| **RF02** | **Gerenciar projetos (CRUD):** o sistema deve permitir cadastrar, listar, buscar por ID, editar e excluir projetos, nas duas interfaces e via API REST. |
| **RF03** | **Filtrar e pesquisar:** o sistema deve permitir pesquisar projetos por texto (nome/descrição) e filtrar por categoria e por status, além de limpar os filtros aplicados. |
| **RF04** | **Dashboards e gráficos:** o sistema deve exibir indicadores (total, concluídos, ativos e cancelados), um gráfico de pizza por status e um gráfico de barras por categoria. |
| **RF05** | **Persistência e sincronização:** o sistema deve gravar os projetos em arquivo CSV e manter desktop e web atualizados com os mesmos dados, recarregando a lista periodicamente. |

---

## 3. Requisitos não funcionais

| ID | Requisito |
| -- | --------- |
| **RNF01** | **Portabilidade e tecnologia:** o sistema deve executar em qualquer máquina com JDK 21, utilizando Maven para dependências e dispensando banco de dados externo (dados em CSV). |
| **RNF02** | **Usabilidade:** as interfaces devem ter layout consistente (mesma paleta e fluxo nas versões desktop e web), mensagens de feedback claras (ex.: senha incorreta, nenhum projeto selecionado) e confirmação antes de exclusões. |
| **RNF03** | **Rastreabilidade:** toda operação relevante deve ser registrada em logs estruturados separados por tipo (aplicação, acesso, auditoria, erro e API), incluindo as tentativas de login. |
| **RNF04** | **Desempenho:** as operações de listagem, cadastro, edição e exclusão devem responder em tempo adequado para uso interativo (ordem de centenas de milissegundos para o volume de dados esperado), e a latência de cada requisição deve ser medida no `api.log`. |
| **RNF05** | **Interoperabilidade e manutenibilidade:** a comunicação deve usar API REST com JSON e CORS habilitado para o front-end web, e o código deve ser organizado em camadas (`model`, `dao`, `service`, `api`, `view`, `util`) para facilitar a evolução. |

---

## 4. Regras de negócio

| ID | Regra |
| -- | ----- |
| **RN01** | **Acesso por senha:** só é possível usar o sistema após informar a senha correta (`admin123` por padrão). Senha incorreta mantém o bloqueio e exibe aviso; cancelar o login no desktop encerra a aplicação. |
| **RN02** | **Nome obrigatório:** todo projeto deve ter um nome não vazio; cadastros e alterações com nome em branco são rejeitados (HTTP 400) e registrados no log de erros. |
| **RN03** | **Categorias e status predefinidos:** a categoria deve ser **Web, Software, Mobile, Desktop ou Outros**, e o status **Planejado, Em andamento, Concluído ou Cancelado**. |
| **RN04** | **Identificador automático:** o ID do projeto é gerado pelo sistema (maior ID existente + 1), é único e não pode ser informado nem alterado pelo usuário; IDs inexistentes resultam em erro 404 e IDs não numéricos em erro 400. |
| **RN05** | **Auditoria e confirmação de exclusão:** criação, alteração e exclusão de projetos devem ser registradas em `audit.log`, e a exclusão exige confirmação do usuário antes de ser executada. |

---

## 5. Como executar

1. Abra o projeto em uma IDE com JDK 21 e importe o `pom.xml`.
2. Execute a classe `Main`: a API sobe na porta `7070` e a janela de login Swing é exibida.
3. Para a interface web, abra `web/index.html` no navegador (com a API em execução) e informe a mesma senha.

## 6. Referência da API

| Método | Endpoint | Descrição |
| ------ | -------- | --------- |
| GET | `/` | Verificação de status da API. |
| POST | `/api/login` | Valida a senha (`{"senha": "..."}`); retorna 200 ou 401. |
| GET | `/api/projetos` | Lista os projetos. |
| GET | `/api/projetos/{id}` | Busca um projeto pelo ID. |
| POST | `/api/projetos` | Cadastra um projeto. |
| PUT | `/api/projetos/{id}` | Atualiza um projeto. |
| DELETE | `/api/projetos/{id}` | Exclui um projeto. |
| GET | `/api/categorias` | Lista as categorias disponíveis. |
| GET | `/api/status` | Lista os status disponíveis. |
