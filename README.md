Primeiro Commit para o Git Hub.
Trabalho sendio executado individualmente.

O tema está sendo reaproveitado de um trabalho de Banco de Dados I, para ter um problema solução real. Este projeto está sendo totalmente independente.

O objetivo do projeto será implementar cadastro de funcionários para um empresa, bem como seus clientes. Serão geradas ordens de serviço com intuito de haver controle das demandas.

Projeto sendo desenvolvido no NetBeans configurado para Java 17 com Maven.

Projeto foi iniciado com 3 entidades: Cliente, Funcionário e Ordem de Serviço.
- Estão funcionando cadastros, edição e exclusão de todas entidades

//Obs: A estrutura do projeto aparece foramtada se abriri o arquivo para edição.//
Estrutura do projeto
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

Testes manuais executados para verificar funcionamento de cadastros, edições, banco de dados.

Testes manuais executados para verificar funcionamento de cadastros, edições, banco de dados.
