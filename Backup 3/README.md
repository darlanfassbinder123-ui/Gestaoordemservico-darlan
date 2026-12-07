# Gestao_OS — Gerenciamento de Ordens de Serviço

Aplicação desktop desenvolvida para a disciplina de **Linguagem de Programação III**, utilizando JavaFX, FXML, JPA/Hibernate e SQLite.

> **Situação:** versão funcional inicial, com três entidades. Os testes de cadastro de cliente, cadastro de funcionário, criação e alteração de status de ordem de serviço, exclusão de registros e persistência após reiniciar foram realizados com sucesso no NetBeans. A documentação e o empacotamento para entrega final ainda estão em desenvolvimento.

## 1. Problema e objetivo

Organizar o cadastro de clientes e funcionários e o acompanhamento das ordens de serviço em uma aplicação desktop. O sistema permite registrar um problema, vincular um cliente a um funcionário responsável e acompanhar o status do atendimento.

O **tema** foi reaproveitado de um trabalho acadêmico anterior de Banco de Dados, mas **este projeto é independente**, com implementação própria em JavaFX e persistência em SQLite. Não depende de arquivos nem de um banco do trabalho anterior.

## 2. Integrantes

- **Aluno(a):** [PREENCHER NOME]
- **Turma:** [PREENCHER TURMA]
- **Instituição:** [PREENCHER INSTITUIÇÃO]

## 3. Funcionalidades implementadas

| Área | Funcionalidades |
| --- | --- |
| Clientes | Cadastrar, listar, pesquisar, editar e excluir |
| Funcionários | Cadastrar, listar, pesquisar, editar e excluir |
| Ordens de serviço | Abrir, listar, pesquisar, editar, alterar o status e excluir |
| Relacionamentos | Associar cada ordem a um cliente e a um funcionário responsável |
| Validações | Verificar dados obrigatórios e vínculos necessários |
| Mensagens | Informar sucesso, erros e solicitar confirmação para exclusão |
| Persistência | Salvar dados no SQLite para reutilização ao reabrir o aplicativo |

**Regra do modelo atual:** cada ordem de serviço pertence a **um cliente** e possui **um funcionário responsável**. Um mesmo cliente ou funcionário pode aparecer em várias ordens de serviço. O sistema impede a exclusão de clientes ou funcionários que estejam vinculados a alguma OS.

## 4. Tecnologias utilizadas

- **Java:** compilação configurada para Java 17 (`maven.compiler.release=17`); para executar a configuração atual, recomenda-se **JDK 21**.
- **JavaFX 21.0.6:** interface gráfica.
- **FXML e CSS:** organização e aparência das telas.
- **Apache Maven:** gerenciamento de dependências e execução pelo NetBeans.
- **JPA / Hibernate 6.6.15.Final:** mapeamento e persistência das entidades.
- **SQLite:** banco de dados local.
- **Git e GitHub:** versionamento e publicação do código-fonte.

As versões das bibliotecas podem ser conferidas no arquivo [`pom.xml`](pom.xml).

## 5. Como abrir e executar no NetBeans (Windows)

**Pré-requisitos:** Apache NetBeans com suporte a projetos Maven, um **JDK 21** configurado na IDE e conexão com a internet na primeira execução para baixar as dependências. Não é necessário instalar o Maven separadamente se o NetBeans já disponibiliza sua integração Maven.

1. Baixe o projeto pelo GitHub (opção **Code > Download ZIP**) ou clone o repositório.
2. Extraia o ZIP, se necessário.
3. No NetBeans, selecione **Arquivo > Abrir Projeto**.
4. Escolha a pasta `Gestao_OS` que contém o arquivo `pom.xml`.
5. Aguarde a importação e o download das dependências.
6. Use **Executar Projeto (F6)**. O arquivo [`nbactions.xml`](nbactions.xml) configura a execução por `clean javafx:run`.
7. Cadastre um cliente e um funcionário antes de criar uma ordem de serviço.

**Execução alternativa pelo terminal**, caso o JDK 21 e o Maven estejam instalados e configurados:

```bash
mvn clean javafx:run
```

> **Observação:** o projeto foi testado executando diretamente no NetBeans. A geração de Fat JAR e instalador nativo para Windows **ainda não foi implementada nem validada** nesta versão.

## 6. Banco de dados

O banco de dados utiliza **SQLite** e é configurado em [`src/main/resources/META-INF/persistence.xml`](src/main/resources/META-INF/persistence.xml).

- **Arquivo criado automaticamente:** `ordens_servico.sqlite`.
- **Local:** diretório de trabalho utilizado durante a execução.
- **Configuração de estrutura:** `hibernate.hbm2ddl.auto=update` (adequada a este exercício acadêmico).
- **Persistência:** Hibernate/JPA; o código da aplicação não acessa o banco por JDBC diretamente.
- **Transações:** as operações de gravação e exclusão usam `EntityTransaction`, com `commit` e `rollback` quando necessário.

O arquivo de banco de dados usado nos testes **não deve ser enviado ao GitHub**. O `.gitignore` já ignora arquivos SQLite e pastas geradas durante a compilação.

## 7. Estrutura do projeto

```text
Gestao_OS/
├── pom.xml                              # Dependências e configurações Maven
├── nbactions.xml                        # Execução por F6 no NetBeans
├── .gitignore                           # Arquivos excluídos do Git
├── README.md                            # Esta documentação
├── docs/
│   ├── diagrama-classes.mmd             # Diagrama de classes em Mermaid (fonte)
│   └── LEIA-ME.txt
└── src/main/
    ├── java/gestao_os/
    │   ├── App.java                     # Inicialização do JavaFX
    │   ├── controller/
    │   │   └── PrincipalController.java # Ações de interface, tabelas e filtros
    │   ├── model/
    │   │   ├── Cliente.java             # Entidade Cliente
    │   │   ├── Funcionario.java         # Entidade Funcionário
    │   │   ├── OrdemServico.java        # Entidade Ordem de Serviço
    │   │   └── StatusOS.java            # Enumeração de status
    │   ├── persistencia/
    │   │   └── JpaUtil.java             # Fábrica de EntityManager
    │   ├── repository/
    │   │   └── Repositorio.java         # CRUD e transações com JPA
    │   └── service/
    │       └── OrdemServicoService.java # Regras de negócio das ordens
    └── resources/
        ├── META-INF/persistence.xml     # Conexão com SQLite/Hibernate
        └── view/
            ├── principal.fxml          # Interface com abas
            └── estilo.css              # Estilos
```

## 8. Entidades e relacionamentos

O sistema possui **três entidades persistentes**: `Cliente`, `Funcionario` e `OrdemServico`. O status da OS é representado por `StatusOS`, um `enum`, **não** uma quarta entidade.

- **Cliente 1:N OrdemServico**: um cliente pode ter várias ordens de serviço.
- **Funcionario 1:N OrdemServico**: um funcionário pode ser responsável por várias ordens de serviço.
- **OrdemServico N:1 Cliente** e **OrdemServico N:1 Funcionario**: relacionamentos declarados com `@ManyToOne` e `@JoinColumn`.

### Diagrama de classes (modelo atual)

```mermaid
classDiagram
    class Cliente {
        Long id
        String nome
        String telefone
    }
    class Funcionario {
        Long id
        String nome
        String cargo
    }
    class OrdemServico {
        Long id
        LocalDate dataAbertura
        String problema
        StatusOS status
    }
    class StatusOS {
        <<enumeration>>
        ABERTA
        EM_OPERACAO
        CONCLUIDA
    }
    Cliente "1" --> "0..*" OrdemServico : solicita
    Funcionario "1" --> "0..*" OrdemServico : responsavel
    OrdemServico --> StatusOS : status
```

A versão final da disciplina também deverá conter um diagrama exportado para **`docs/diagrama-classes.png`**. O arquivo `docs/diagrama-classes.mmd` é a fonte editável do diagrama.

## 9. Conceitos de Linguagem de Programação III aplicados

| Conceito exigido | Onde aparece |
| --- | --- |
| Orientação a objetos | Classes de `model`, `controller`, `repository`, `service` |
| JavaFX e FXML | `principal.fxml` e `PrincipalController.java` |
| `TableView` e `ComboBox` | Interface de cadastros e ordens de serviço |
| `ObservableList` | Listas de clientes, funcionários e OS no controller |
| `FilteredList` e listeners | Pesquisa dinâmica nas tabelas |
| Bindings | Contadores automáticos de clientes e ordens exibidos |
| Lambdas e Streams | Filtros, pesquisa em coleções e verificação de vínculos |
| JPA/Hibernate | Entidades com `@Entity`, `@Id`, `@GeneratedValue`, `@ManyToOne` |
| Repositório genérico | `Repositorio.java` |
| Transações e rollback | Operações de persistência em `Repositorio.java` |
| Regras de negócio | `OrdemServicoService.java` |
| Tratamento de erros | Validações e mensagens com `Alert` |

O código contém comentários didáticos nos pontos principais para facilitar o estudo e a explicação durante a apresentação.

## 10. Testes manuais realizados

- [x] Cadastrar um cliente.
- [x] Cadastrar um funcionário.
- [x] Criar uma ordem de serviço associando cliente e funcionário.
- [x] Alterar o status de uma ordem de serviço.
- [x] Excluir registros.
- [x] Fechar e abrir novamente o programa, mantendo os registros salvos.

**Testes adicionais recomendados antes da entrega final:** validar os formulários com campos vazios, conferir edição e pesquisa nas três abas e testar a tentativa de excluir clientes ou funcionários com OS vinculada.

## 11. Capturas de tela

**Pendente:** capturar imagens reais da aplicação e adicioná-las em `docs/imagens/`. Sugestão de arquivos:

- `docs/imagens/clientes.png`
- `docs/imagens/funcionarios.png`
- `docs/imagens/ordens-servico.png`

As imagens serão incorporadas a esta seção após serem capturadas no NetBeans.

## 12. Vídeo de apresentação

**Pendente:** gravar um vídeo de até **5 minutos**, publicar no YouTube como **não listado** e inserir aqui o link.

**Link:** [INSERIR LINK DO VÍDEO]

## 13. Pendências para a entrega final

- [ ] Preencher nomes dos integrantes e dados acadêmicos.
- [ ] Adicionar capturas reais das telas ao README.
- [ ] Exportar o diagrama de classes como `docs/diagrama-classes.png`.
- [ ] Revisar validações e realizar testes adicionais.
- [ ] Configurar e testar o Fat JAR / empacotamento Windows, se adotado.
- [ ] Criar histórico real e progressivo de commits no GitHub.
- [ ] Publicar o vídeo de apresentação e adicionar o link.
- [ ] Conferir o README e o repositório antes de entregar o link no Moodle.

> **Entrega prevista pela disciplina:** enviar **somente o link do repositório GitHub** no Moodle. O código-fonte completo, o `pom.xml`, o README, o diagrama e os demais materiais deverão estar no repositório.

## Atualizacao: fichas completas (versao 1.1)

Esta versao continua com **apenas tres entidades JPA**: `Cliente`, `Funcionario` e `OrdemServico`.
Os dados de endereco foram adicionados como **atributos do Cliente**, sem novas tabelas.

### Cadastro de clientes

- Nome (obrigatorio), telefone, CPF e e-mail.
- CEP, logradouro, numero, bairro, cidade, UF, complemento e ponto de referencia.
- Pesquisa por nome, CPF ou cidade.
- CPF e CEP sao guardados apenas com digitos. Ha verificacao de quantidade de digitos,
  mas **nao ha validacao dos digitos verificadores do CPF** nesta versao.

### Cadastro de funcionarios

- Nome e cargo (obrigatorios), telefone e e-mail opcionais.
- Pesquisa por nome ou cargo.

### Ordem de servico

- Cliente e funcionario responsavel, status, referencia externa opcional e data agendada.
- Local do atendimento como texto livre (pode diferir do endereco do cliente).
- Descricao do problema (obrigatoria) e relato do servico realizado.
- Data de abertura preenchida na criacao e marcacoes automaticas de inicio e conclusao
  quando o status passa a Em operacao ou Concluida.
- Ao voltar a Aberta, as marcacoes de inicio e conclusao sao limpas; ao voltar a
  Em operacao, a conclusao e limpa. **Nao existe historico de alteracoes de status.**
- Pesquisa por ID, referencia, cliente, funcionario ou problema.

### Atualizacao do banco existente

A configuracao `hibernate.hbm2ddl.auto=update` tenta acrescentar as colunas novas
na primeira execucao. **Antes de abrir esta versao, faca uma copia de seguranca do
arquivo `ordens_servico.sqlite` se possuir dados importantes.** O arquivo e criado
no diretorio de trabalho da aplicacao; confira no NetBeans a pasta utilizada.

Nao execute novamente o script PostgreSQL do projeto antigo: esta aplicacao utiliza
somente SQLite, atraves de JPA/Hibernate.

### Como testar esta versao

1. Abra o projeto no NetBeans e execute (F6).
2. Cadastre um cliente com CPF, telefone e endereco; edite-o e confira os campos.
3. Cadastre um funcionario com telefone e e-mail; edite-o e confira os campos.
4. Crie uma OS com cliente, funcionario, referencia, agendamento e problema.
5. Altere o status para Em operacao e Concluida; confira as datas registradas.
6. Feche e reabra o sistema; confirme que os novos campos permanecem salvos.
7. Confirme que a exclusao de um cliente ou funcionario vinculado a uma OS e bloqueada.

> Esta atualizacao ainda precisa de validacao pratica no NetBeans. Nao ha pacote
> de instalacao Windows nem Fat JAR nesta entrega.
