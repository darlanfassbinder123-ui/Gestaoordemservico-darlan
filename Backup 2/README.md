# Gestão de Ordens de Serviço — LP III

## 1. Problema e objetivo
Aplicação **desktop independente** para cadastrar clientes e funcionários e registrar ordens de serviço, associando cada OS ao cliente e ao profissional responsável.

O tema é inspirado em um estudo anterior de banco de dados, **mas este é um novo projeto**, implementado para atender aos objetivos de Linguagem de Programação III. Não depende de nenhum arquivo, banco ou aplicação anterior.

## 2. Integrantes
Preencher com nome(s) e turma antes da entrega.

## 3. Funcionalidades
- **Clientes:** incluir, listar, pesquisar, editar e excluir.
- **Funcionários:** incluir, listar, pesquisar, editar e excluir.
- **Ordens:** abrir, listar, pesquisar, editar, mudar status e excluir.
- Validação dos campos obrigatórios; confirmações antes de excluir; mensagens de erro e sucesso.
- Não permite excluir cliente ou funcionário enquanto houver OS vinculadas.
- **SQLite**: dados permanecem após fechar e reabrir a aplicação.

**Regra simplificadora desta etapa:** cada OS pertence a um cliente e tem um funcionário responsável. Várias OS podem apontar para o mesmo cliente ou funcionário. A associação N:N de múltiplos responsáveis poderá ser implementada em outra etapa.

## 4. Tecnologias
Java (código compatível com Java 17), Maven, JavaFX 21, FXML, CSS, JPA/Hibernate 6.6 e SQLite. As bibliotecas estão declaradas no `pom.xml`.

## 5. Executar no NetBeans (como no FoodTruck)
1. Use um NetBeans configurado com **JDK 21** (a mesma recomendação do exemplo FoodTruck). O Java 8 não é suficiente.
2. Extraia o ZIP. No NetBeans, vá a **Arquivo > Abrir projeto** e selecione a pasta `Gestao_OS` que contém `pom.xml`.
3. Aguarde o NetBeans carregar o projeto Maven e baixar as dependências na primeira execução (internet necessária).
4. Clique em **Executar projeto (F6)**. O arquivo `nbactions.xml` já configura o comando `clean javafx:run` dentro do NetBeans.
5. Cadastre primeiro um cliente e um funcionário; depois crie uma ordem de serviço.

**Não é preciso instalar o Maven separadamente para abrir pelo NetBeans que já oferece integração com Maven.** Entretanto, a IDE precisa ter um JDK compatível configurado. O `pom.xml` compila o código usando linguagem Java 17; as bibliotecas JavaFX 21 devem ser executadas com JDK 21 ou compatível.

**Alternativa pelo terminal:** com JDK e Maven instalados, dentro da pasta do `pom.xml`, execute `mvn clean javafx:run`.

O arquivo `ordens_servico.sqlite` será criado automaticamente na pasta de execução. Não envie o banco de testes ao GitHub.

## 6. Estrutura
```text
src/main/java/gestao_os/
  App.java                  -> inicia a interface
  model/                   -> entidades e enum de status
  controller/              -> eventos, tabelas, filtros e vinculações
  repository/              -> consultas e transações genéricas
  service/                 -> regras de negócio da OS
  persistencia/            -> fábrica de EntityManager
src/main/resources/
  META-INF/persistence.xml -> configura o SQLite/Hibernate
  view/principal.fxml      -> tela com três abas
  view/estilo.css          -> aparência visual
```

## 7. Banco e relações
- Cliente `1:N` OrdemServico (`@ManyToOne` no lado de OS)
- Funcionario `1:N` OrdemServico (`@ManyToOne` no lado de OS)
- IDs gerados por `@GeneratedValue`; status guardado como texto via `@Enumerated(EnumType.STRING)`.
- Toda gravação/exclusão usa `EntityTransaction`; em erro ocorre `rollback`.
- O driver SQLite é usado **pelo Hibernate**. O código da aplicação não utiliza JDBC diretamente.

## 8. Conceitos da disciplina e onde encontrá-los
| Conceito | Local | Evidência |
|---|---|---|
| Entidades JPA | `model/` | `@Entity`, `@Id`, `@ManyToOne` |
| CRUD e transações | `repository/Repositorio.java` | `merge`, `remove`, `commit`, `rollback` |
| JavaFX/FXML | `view/principal.fxml` | TableView, ComboBox, abas, TextField, TextArea, Alert |
| ObservableList | `PrincipalController` | listas ligadas a tabelas/combos |
| Binding | `PrincipalController.initialize()` | contadores atualizados automaticamente |
| Listener | `PrincipalController.initialize()` | seleção de linha e pesquisa |
| Lambda / Streams | `PrincipalController` | filtros, `anyMatch`, `filter/findFirst` |
| Camada service | `OrdemServicoService` | valida o fluxo de abertura/edição da OS |

## 9. Roteiro rápido de teste manual
1. Salve um cliente; edite-o selecionando a linha; pesquise pelo nome.
2. Cadastre um funcionário; edite cargo; pesquise.
3. Crie uma OS escolhendo ambos nos ComboBoxes; altere o status para concluída.
4. Tente excluir um cliente com OS: a operação deve ser bloqueada.
5. Exclua a OS; depois exclua o cliente e funcionário, confirmando nos Alerts.
6. Feche e reabra a aplicação para conferir os registros persistidos.
7. Tente salvar campos vazios e observe a validação.

## 10. Documentação pendente para entrega final
- [ ] Inserir nomes dos integrantes.
- [ ] Fazer captura das telas reais em `docs/imagens/`.
- [ ] Criar imagem final do diagrama de classes em `docs/diagrama-classes.png`.
- [ ] Subir repositório com commits genuínos de desenvolvimento (não fabricar histórico).
- [ ] Gravar vídeo com até 5 minutos, publicar como não listado e adicionar link aqui.
- [ ] Informar URL do GitHub no Moodle.

## 11. Notas técnicas
Esta é uma **primeira versão de estudo**. Não inclui login, anexos, veículos, endereço nem alocação de múltiplos técnicos. A persistência usa `hibernate.hbm2ddl.auto=update`, adequada ao exercício, não a um ambiente de produção.
