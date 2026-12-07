# Gestao_OS — Gerenciamento de Ordens de Serviço

Aplicação desktop independente, desenvolvida para a disciplina de **Linguagem de Programação III** com **JavaFX, FXML, Hibernate/JPA e SQLite**. O tema foi inspirado em um trabalho anterior de Banco de Dados, mas a implementação Java é independente.

> **Versão atual:** dashboard, cadastros ampliados e ciclo de vida de ordens de serviço. O usuário já testou a versão anterior no NetBeans; **as alterações desta versão ainda precisam ser compiladas e testadas no NetBeans**.

## 1. Objetivo

Gerenciar clientes, funcionários e ordens de serviço em uma aplicação desktop local. Cada OS tem um cliente e um funcionário responsável e pode passar pelos estados **Aberta → Em operação → Concluída**.

## 2. Integrantes

- Integrante(s): **[PREENCHER]**
- Instituição e turma: **[PREENCHER]**

## 3. Funcionalidades

| Área | Recursos |
| --- | --- |
| Painel geral | Total de OS, abertas, em operação, concluídas, percentual concluído e últimas 8 ordens |
| Clientes | Cadastro, edição, pesquisa e exclusão; CPF validado por dígitos verificadores, contato e endereço; total de OS por cliente |
| Funcionários | Cadastro, edição, pesquisa e exclusão; nome, cargo, telefone e e-mail; total de OS e OS concluídas por funcionário |
| Ordens de serviço | Cadastro, edição, pesquisa e exclusão; número **ID automático**, cliente, funcionário, local, data agendada, problema e serviço realizado |
| Ciclo de vida da OS | Início automático ao passar para *Em operação*, conclusão automática ao passar para *Concluída* e cálculo de duração |
| Regras de negócio | Exige descrição do serviço antes da conclusão; impede retroceder o status; impede excluir cliente/funcionário associado a uma OS |
| Pesquisa e interface | Filtros de texto e status nas OS, `ObservableList`, `FilteredList`, bindings e listeners |
| Persistência | SQLite por meio de JPA/Hibernate, com transações e rollback em caso de falha de persistência |

**Escopo deliberado:** apenas **três entidades persistentes**, `Cliente`, `Funcionario` e `OrdemServico`. `StatusOS` é uma enumeração, não uma entidade. Não há tabela de endereços, serviços, veículos, imagens ou histórico de status.

**Campo removido:** não existe mais “número de referência externo”. O sistema usa somente o ID automático da OS. Se você já utilizou uma versão anterior, a coluna antiga pode permanecer no arquivo SQLite, sem ser usada pelo aplicativo, porque o modo `hibernate.hbm2ddl.auto=update` não remove colunas antigas.

## 4. Regras da ordem de serviço

1. Ao criar uma OS, são obrigatórios **cliente, funcionário e relato do problema**.
2. O número da OS é atribuído automaticamente pelo banco após salvar.
3. A data de abertura é preenchida automaticamente na criação. A data agendada é opcional.
4. O fluxo permitido é **Aberta → Em operação → Concluída**. Uma OS não pode saltar diretamente de Aberta para Concluída nem voltar para estados anteriores.
5. Ao entrar em *Em operação*, grava-se a primeira data/hora de início; ao entrar em *Concluída*, grava-se a data/hora de conclusão.
6. Para concluir, a descrição do serviço executado deve estar preenchida.
7. O sistema calcula a duração entre o início e o fim. Para OS em andamento, o valor exibido é calculado quando a tabela é atualizada; **não é um cronômetro em tempo real**.
8. Uma OS concluída pode ter seus dados descritivos corrigidos, mas não pode ser reaberta pelo fluxo atual.

## 5. Tecnologias

- Java com compilação configurada para **Java 17**, usando **JDK 21** recomendado para executar esta configuração.
- JavaFX 21.0.6, FXML e CSS.
- JPA / Hibernate 6.6.15.Final.
- SQLite JDBC 3.49.1.0, utilizado **indiretamente pelo Hibernate** (não há JDBC direto no código da aplicação).
- Maven, NetBeans, Git e GitHub.

As dependências e versões constam no [`pom.xml`](pom.xml).

## 6. Abrir e executar no NetBeans (Windows)

1. Instale ou configure um NetBeans com suporte a Maven e **JDK 21**.
2. Baixe/clone o repositório e abra no NetBeans a pasta que contém `pom.xml`.
3. Aguarde o Maven baixar as dependências (precisa de internet na primeira vez).
4. Use **Run Project / Executar projeto (F6)**. O arquivo `nbactions.xml` define `clean javafx:run`.
5. Cadastre um cliente, depois um funcionário, e só então abra uma OS.

No terminal, com Java e Maven disponíveis:

```bash
mvn clean javafx:run
```

**Banco:** `ordens_servico.sqlite` é criado no diretório de trabalho da execução. A configuração `hibernate.hbm2ddl.auto=update` cria/atualiza as tabelas neste exercício. **Faça backup do SQLite antes de substituir uma versão anterior.** O banco de testes não deve ser enviado ao GitHub.

**Empacotamento:** a geração de Fat JAR e instalador Windows ainda será realizada em etapa posterior; não afirmar que existe um `.exe` pronto.

## 7. Estrutura do projeto

```text
Gestao_OS/
├── .gitignore
├── nbactions.xml               # Execução F6 no NetBeans
├── pom.xml
├── README.md
├── docs/
│   ├── diagrama-classes.png     # Diagrama compatível com o modelo atual
│   └── diagrama-classes.mmd     # Fonte Mermaid do diagrama
└── src/main/
    ├── java/gestao_os/
    │   ├── App.java
    │   ├── controller/PrincipalController.java
    │   ├── model/Cliente.java
    │   ├── model/Funcionario.java
    │   ├── model/OrdemServico.java
    │   ├── model/StatusOS.java
    │   ├── persistencia/JpaUtil.java
    │   ├── repository/Repositorio.java
    │   └── service/OrdemServicoService.java
    └── resources/
        ├── META-INF/persistence.xml
        └── view/
            ├── principal.fxml
            └── estilo.css
```

## 8. Modelo de dados e diagrama

- `OrdemServico` usa `@ManyToOne` para associar-se a um `Cliente` e um `Funcionario`.
- Cada Cliente ou Funcionário pode estar associado a várias ordens.
- `@Entity`, `@Id`, `@GeneratedValue` e `@JoinColumn` realizam o mapeamento JPA.
- `Repositorio` executa operações via `EntityManager` e transações com `commit`/`rollback`.

![Diagrama de classes](docs/diagrama-classes.png)

## 9. Conceitos avaliados na disciplina

| Conceito | Onde está demonstrado |
| --- | --- |
| Classes e orientação a objetos | `model`, `repository`, `service`, `controller` |
| `TableView`, `ComboBox`, `DatePicker`, `TextArea` e `Alert` | `principal.fxml` e `PrincipalController` |
| `ObservableList` e `FilteredList` | Tabelas e pesquisas das três entidades |
| Bindings | Contadores de tabela e botões de exclusão desabilitados sem seleção |
| Listeners | Seleção da tabela preenche formulários; texto/status atualiza filtros |
| Streams | Indicadores do dashboard, última OS, OS por cliente/funcionário, pesquisa e vínculos |
| JPA e relacionamentos | `Cliente`, `Funcionario` e `OrdemServico` |
| Transações / rollback | `Repositorio.emTransacao` |
| Regras de negócio | `OrdemServicoService.prepararStatus` |
| Validação e mensagens | Campos, CPF, e-mail, telefone, datas/status e `Alert` |

Os comentários no código explicam especialmente a persistência, o uso de coleções e as regras de negócio.

## 10. Testes

**Realizados pelo usuário na versão anterior:** cadastrar cliente, cadastrar funcionário, criar OS, alterar status, excluir registros e reiniciar mantendo os dados.

**Repetir na versão atual (ainda pendente):**

- [ ] Compilar e iniciar no NetBeans sem erros.
- [ ] Verificar números reais do dashboard e atualização após inserir/excluir OS.
- [ ] Cadastrar/editar clientes com CPF válido e testar rejeição de CPF inválido/duplicado.
- [ ] Conferir total de OS ao selecionar cliente e funcionário.
- [ ] Criar uma OS e verificar ID automático e agendamento.
- [ ] Tentar concluir uma OS aberta (deve impedir).
- [ ] Colocar Em operação, depois tentar Concluída sem serviço executado (deve impedir).
- [ ] Preencher serviço executado, concluir e confirmar datas/duração.
- [ ] Tentar reabrir OS concluída (deve impedir).
- [ ] Testar pesquisa por texto e filtro por status combinados.
- [ ] Fechar/reabrir, conferir dados preservados e testar exclusão de registros vinculados.

## 11. Capturas de tela e vídeo

**Pendente:** adicionar imagens reais em `docs/imagens/` (painel, clientes, funcionários e ordens de serviço) e mostrar cada uma aqui no README.

**Pendente:** vídeo de apresentação de até cinco minutos, publicado no YouTube como **não listado**, com link inserido aqui: **[LINK DO VÍDEO]**.

## 12. Entrega

- Subir código completo, `pom.xml`, `.gitignore`, README, diagrama e imagens no GitHub.
- Não subir `target/`, `dist/`, arquivos `.sqlite` ou credenciais.
- Registrar commits reais das etapas do desenvolvimento; em dupla, cada integrante deve contribuir com commits relevantes e participar do vídeo.
- No Moodle, entregar **somente o link do repositório GitHub**.

## Pesquisa de cliente e funcionario na OS

Os campos Cliente e Funcionario responsavel aceitam digitacao e filtram a lista por nome. Para vincular uma OS, selecione um registro na lista; um texto sem cadastro correspondente nao e salvo. A implementacao usa `FilteredList`, eventos de teclado e `StringConverter` no `PrincipalController.java`.
