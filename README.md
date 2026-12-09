                Gestão OS - Gestão de Ordens de Serviço

Obs: Não sei se é por estar habilitada tradução automática no navegador, mas o texto é exibido diferente na visualização do README.md, em comparação quando abro para edição.

Muitos autônomos ou empresas de prestação de serviços de pequeno porte não tem nenhum controle sobre trabalhos executas ou agendados. O programa Gestão OS vem para resolver esse problema com um programa simples e de fácil utilização. O objetivo do projeto será implementar cadastro de funcionários para um empresa, bem como seus clientes. Serão geradas ordens de serviço com intuito de controlar das demandas.

O trabalho foi desenvolvido por Darlan Ariel Fassbinder

Funcionalidades   

O programa conta com 3 entidades e um dashboard para visualização de todas as ordens criadas. As entidades são: Clientes, funcionários e ordens de serviço. O projeto possui três CRUDs completos, com cadastro, consulta, edição e exclusão. 

Painel geral:
- Total de ordens cadastradas.
- Quantidade de ordens abertas, em operação e concluídas.
- Atualização dos indicadores após inclusões, alterações e exclusões.
O painel considera o conjunto completo de ordens carregadas. Os filtros da aba de consulta afetam a listagem e a exportação dessa aba.

Clientes:
- Cadastro, consulta, edição e exclusão.
- Nome, telefone, CPF e e-mail.
- Endereço com CEP, logradouro, número, bairro, cidade, UF, complemento e ponto de referência.
- Pesquisa por nome, CPF ou cidade.
- Exibição da quantidade de ordens vinculadas ao cliente selecionado.
- Bloqueio da exclusão de clientes que possuem ordens vinculadas.

 Funcionários:
- Cadastro, consulta, edição e exclusão.
- Nome, cargo, telefone e e-mail.
- Pesquisa por nome ou cargo.
- Exibição da quantidade de ordens atribuídas e concluídas para o funcionário selecionado.
- Bloqueio da exclusão de funcionários vinculados a ordens de serviço.

Ordens de serviço:
- Número da OS gerado automaticamente pelo banco.
- Seleção de cliente e funcionário responsável já cadastrados, com pesquisa por digitação do nome.
- Registro de problema relatado, serviço executado, local de atendimento e data agendada.
- Data de abertura e registros automáticos de início e conclusão conforme a mudança de status.
- Cálculo da duração entre início e conclusão; para ordens em andamento, cálculo até o momento da consulta.
- Cadastro, consulta, edição e exclusão com confirmação.
- Formulário recolhível para ampliar a área da tabela.
- Duplo clique em uma ordem para expandir o formulário e editar os dados da seleção.

Filtros e pesquisas:
- Pesquisa da OS por ID, nome do cliente, nome do responsável (funcionário) ou descrição do problema. 
- Restringe a consulta à abertas, em operação ou concluídas. 
- Limpar filtros restaura a consulta.
- Exportação de dados em CSV de ordens presentes no filtro de pesquisa.

O fluxo das ordens será:
- Abertura: Identificar cliente, funcionário, descrever um relato do problema e agendar uma data, quando possível.
- Aberta -> Em Operação: Inicia a contagem do tempo do início da operação
- Em operação -> Conclusão: Obrigatoriedade de registrar a atividade realizada no campo Serviço executado. Registra a duração da atividade.
- Ainda é possível editar OS após a conclusão

Tecnologias

Tecnologias utilizadas correspondentes ao Pom.xml:
- Netbeans IDE utilizada no desenvolvimento;
- Java 17 para compilação do código;
- JDK para execução da Mavene compilação;
- Fava FX e FXML para componentes visuais e Layout;
- FXML e CSS na estrutura e identidade visual da interface;
- Hibernate para implementação de JPA e persistence, bem como o banco de dados em SQLite.
- Github como repositório para publicação do código.

Apresenta Layout editável em principal.fxml;

Banco de dados:
- Configurado em persistence.fxml;
- Transação local;
- Provedor: org.hibernate.jpa.HibernatePersistenceProvider 
- URL: jdbc:sqlite:ordens_servico.sqlite 
- Driver: org.sqlite.JDBC 
- Dialeto: org.hibernate.community.dialect.SQLiteDialect 
- Estrutura: hibernate.hbm2ddl.auto=update 
O arquivo ordens_servico.sqlite é criado no diretório de trabalho da execução. Ao executar o comando Maven na raiz do projeto, o banco fica nessa pasta. Abrir o programa a partir de outra pasta pode produzir outro banco, inicialmente vazio. O Hibernate cria ou atualiza a estrutura conforme o mapeamento das entidades.

Estrutura geral do projeto

//Obs: A estrutura do projeto aparece formatada se abrir o arquivo para edição.//


Gestao_OS/
├── pom.xml                              # Dependências e configurações Maven
├── nbactions.xml                        # Execução por F6 no NetBeans
├── .gitignore                           # Arquivos excluídos do versionamento
├── README.md                            # Documentação completa do projeto
├── docs/
│   ├── diagrama-classes.png             # Diagrama de classes em imagem
│   ├── diagrama-classes.mmd             # Fonte do diagrama em Mermaid
│   ├── diagrama-classes.dot             # Fonte Graphviz utilizada para gerar o PNG
│   ├── LEIA-ME.txt
│   └── imagens/
│       ├── tela-inicial.png             # Painel geral e indicadores das ordens
│       ├── clientes.png                 # Cadastro e consulta de clientes
│       ├── funcionarios.png            # Cadastro e consulta de funcionários
│       ├── ordens-listagem.png          # Listagem de ordens e filtros
│       ├── ordem-formulario.png         # Formulário de cadastro e edição da OS
│       └── ordem-detalhes.png           # Ficha da OS e opção de impressão
└── src/main/
    ├── java/gestao_os/
    │   ├── App.java                     # Inicialização da aplicação JavaFX
    │   ├── controller/
    │   │   └── PrincipalController.java # Interface, cadastros, filtros e relatórios
    │   ├── model/
    │   │   ├── Cliente.java             # Entidade Cliente
    │   │   ├── Funcionario.java         # Entidade Funcionário
    │   │   ├── OrdemServico.java        # Entidade Ordem de Serviço
    │   │   └── StatusOS.java            # Enumeração dos status da OS
    │   ├── persistencia/
    │   │   └── JpaUtil.java             # Criação e fechamento da fábrica JPA
    │   ├── repository/
    │   │   └── Repositorio.java         # CRUD e controle de transações com JPA
    │   └── service/
    │       └── OrdemServicoService.java # Regras de negócio e transições de status
    └── resources/
        ├── META-INF/
        │   └── persistence.xml          # Configuração do JPA, Hibernate e SQLite
        └── view/
            ├── principal.fxml           # Interface com abas e componentes JavaFX
            └── estilo.css               # Estilos e identidade visual
            ├── principal.fxml          # Interface com abas
            └── estilo.css              # Estilos

Link para vídeo de apresentação: https://youtu.be/pd6yKqboh7g  



