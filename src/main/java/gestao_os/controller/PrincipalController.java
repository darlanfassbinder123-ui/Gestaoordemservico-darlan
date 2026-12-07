package gestao_os.controller;

import gestao_os.model.*;
import gestao_os.repository.Repositorio;
import gestao_os.service.OrdemServicoService;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.StringConverter;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.print.PrinterJob;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.layout.VBox;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Controlador das três abas. FXML define os componentes e este arquivo define ações.
 * Os métodos @FXML são disparados por botões ou ao carregar a interface.
 */
public class PrincipalController {
    private final Repositorio<Cliente> clientesRepo = new Repositorio<>(Cliente.class);
    private final Repositorio<Funcionario> funcionariosRepo = new Repositorio<>(Funcionario.class);
    private final Repositorio<OrdemServico> osRepo = new Repositorio<>(OrdemServico.class);
    private final OrdemServicoService osService = new OrdemServicoService();

    // ObservableList avisa às TableViews/ComboBoxes quando os itens são trocados.
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private final ObservableList<Funcionario> funcionarios = FXCollections.observableArrayList();
    private final ObservableList<OrdemServico> ordens = FXCollections.observableArrayList();

    @FXML private TableView<Cliente> tabelaClientes;
    @FXML private TableColumn<Cliente, Long> colunaClienteId;
    @FXML private TableColumn<Cliente, String> colunaClienteNome, colunaClienteTelefone;
    @FXML private TextField campoClienteNome, campoClienteTelefone, buscaCliente;
    @FXML private Label totalClientes;
    @FXML private TextField campoClienteCpf, campoClienteEmail, campoClienteCep;
    @FXML private TextField campoClienteLogradouro, campoClienteNumero, campoClienteBairro;
    @FXML private TextField campoClienteCidade, campoClienteUf, campoClienteComplemento, campoClienteReferencia;

    @FXML private TableView<Funcionario> tabelaFuncionarios;
    @FXML private TableColumn<Funcionario, Long> colunaFuncionarioId;
    @FXML private TableColumn<Funcionario, String> colunaFuncionarioNome, colunaFuncionarioCargo;
    @FXML private TextField campoFuncionarioNome, campoFuncionarioCargo, buscaFuncionario;
    @FXML private TextField campoFuncionarioTelefone, campoFuncionarioEmail;

    @FXML private TableView<OrdemServico> tabelaOS;
    // Formulario recolhivel: permite visualizar mais ordens sem perder a opcao de editar.
    @FXML private TitledPane painelFormularioOS;
    @FXML private TableColumn<OrdemServico, Long> colunaOSId;
    @FXML private TableColumn<OrdemServico, String> colunaOSCliente, colunaOSFuncionario;
    @FXML private TableColumn<OrdemServico, StatusOS> colunaOSStatus;
    @FXML private ComboBox<Cliente> comboCliente;
    @FXML private ComboBox<Funcionario> comboFuncionario;
    @FXML private ComboBox<StatusOS> comboStatus;
    @FXML private TextArea campoProblema, campoDescricaoServico;
    @FXML private TextField campoLocalAtendimento;
    @FXML private DatePicker campoDataAgendada;
    @FXML private Label labelAbertura, labelInicio, labelFim;
    @FXML private TableColumn<OrdemServico, String> colunaOSAgendamento, colunaOSDuracao;
    @FXML private TextField buscaOS;
    @FXML private Label totalOS, labelDuracao;
    @FXML private Label painelTotal, painelAbertas, painelOperacao, painelConcluidas;
    @FXML private Label painelTaxa, labelClienteOS, labelFuncionarioOS;
    @FXML private TableView<OrdemServico> tabelaRecentes;
    @FXML private TableColumn<OrdemServico, String> colunaRecenteId, colunaRecenteCliente, colunaRecenteStatus;
    @FXML private Button botaoExcluirCliente, botaoExcluirFuncionario, botaoExcluirOS;
    @FXML private ComboBox<StatusOS> filtroStatusOS;
    @FXML private ComboBox<Funcionario> filtroFuncionarioOS;
    @FXML private DatePicker filtroInicioOS, filtroFimOS;
    private FilteredList<OrdemServico> osFiltradas;
    @FXML private Button botaoDetalhesOS;
    private final ObservableList<OrdemServico> recentes = FXCollections.observableArrayList();
    // Listas filtradas SOMENTE para os seletores de uma Ordem de Servico.
    private FilteredList<Cliente> clientesParaOS;
    private FilteredList<Funcionario> funcionariosParaOS;

    @FXML private void initialize() {
        // PropertyValueFactory usa o getter correspondente (ex.: nome -> getNome()).
        colunaClienteId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaClienteNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaClienteTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colunaFuncionarioId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaFuncionarioNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaFuncionarioCargo.setCellValueFactory(new PropertyValueFactory<>("cargo"));
        colunaOSId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaOSStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        // A OS já tem ID automático; não utilizamos referência externa.
        colunaOSDuracao.setCellValueFactory(c -> new SimpleStringProperty(duracao(c.getValue())));
        colunaRecenteId.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getId()));
        colunaRecenteCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNome()));
        colunaRecenteStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().toString()));
        tabelaRecentes.setItems(recentes);
        colunaOSAgendamento.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataAgendada() == null ? "" : c.getValue().getDataAgendada().toString()));

        // Para colunas calculadas, uma lambda transforma cada OS no nome relacionado.
        colunaOSCliente.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCliente().getNome()));
        colunaOSFuncionario.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFuncionario().getNome()));

        // FilteredList é uma visualização filtrada, sem alterar os dados originais.
        FilteredList<Cliente> clientesVisiveis = new FilteredList<>(clientes, c -> true);
        FilteredList<Funcionario> funcionariosVisiveis = new FilteredList<>(funcionarios, f -> true);
        osFiltradas = new FilteredList<>(ordens, os -> true);
        tabelaClientes.setItems(clientesVisiveis);
        tabelaFuncionarios.setItems(funcionariosVisiveis);
        tabelaOS.setItems(osFiltradas);
        // Um duplo clique sobre uma ordem abre o formulario para edicao.
        // Um clique simples continua selecionando a OS para detalhes e impressao.
        tabelaOS.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2 && tabelaOS.getSelectionModel().getSelectedItem() != null) {
                painelFormularioOS.setExpanded(true);
            }
        });

        buscaCliente.textProperty().addListener((obs, anterior, novo) ->
                clientesVisiveis.setPredicate(c -> contem(c.getNome(), novo) || contem(c.getCpf(), novo) || contem(c.getCidade(), novo)));
        buscaFuncionario.textProperty().addListener((obs, anterior, novo) ->
                funcionariosVisiveis.setPredicate(f -> contem(f.getNome(), novo) || contem(f.getCargo(), novo)));
        // A pesquisa agora combina texto, status, responsavel e periodo de abertura.
        // Os quatro filtros devem ser verdadeiros para a OS aparecer na tabela.
        filtroFuncionarioOS.setItems(funcionarios);
        Runnable atualizarFiltro = this::atualizarFiltrosOS;
        buscaOS.textProperty().addListener((obs, anterior, novo) -> atualizarFiltro.run());
        filtroStatusOS.valueProperty().addListener((obs, anterior, novo) -> atualizarFiltro.run());
        filtroFuncionarioOS.valueProperty().addListener((obs, anterior, novo) -> atualizarFiltro.run());
        filtroInicioOS.valueProperty().addListener((obs, anterior, novo) -> atualizarFiltro.run());
        filtroFimOS.valueProperty().addListener((obs, anterior, novo) -> atualizarFiltro.run());
        // Bindings mantém os rótulos atualizados automaticamente após inserção/exclusão.
        totalClientes.textProperty().bind(Bindings.size(clientesVisiveis).asString("Clientes exibidos: %d"));
        totalOS.textProperty().bind(Bindings.size(osFiltradas).asString("Ordens exibidas: %d"));
        // Ao digitar, os ComboBoxes mostram apenas os cadastros correspondentes.
        // O valor salvo continua sendo a entidade selecionada, nunca um nome digitado.
        clientesParaOS = configurarPesquisa(comboCliente, clientes, Cliente::getNome);
        funcionariosParaOS = configurarPesquisa(comboFuncionario, funcionarios, Funcionario::getNome);
        comboStatus.setItems(FXCollections.observableArrayList(StatusOS.values()));
        comboStatus.setValue(StatusOS.ABERTA);
        filtroStatusOS.getItems().setAll(StatusOS.values());
        // O binding impede uma exclusão sem registro selecionado.
        botaoExcluirCliente.disableProperty().bind(tabelaClientes.getSelectionModel().selectedItemProperty().isNull());
        botaoExcluirFuncionario.disableProperty().bind(tabelaFuncionarios.getSelectionModel().selectedItemProperty().isNull());
        botaoExcluirOS.disableProperty().bind(tabelaOS.getSelectionModel().selectedItemProperty().isNull());
        botaoDetalhesOS.disableProperty().bind(tabelaOS.getSelectionModel().selectedItemProperty().isNull());

        // Listeners preenchem o formulário quando o usuário seleciona uma linha.
        tabelaClientes.getSelectionModel().selectedItemProperty().addListener((o, a, c) -> {
            if (c != null) {
                campoClienteNome.setText(c.getNome()); campoClienteTelefone.setText(c.getTelefone());
                preencher(campoClienteCpf, c.getCpf()); preencher(campoClienteEmail, c.getEmail());
                preencher(campoClienteCep, c.getCep()); preencher(campoClienteLogradouro, c.getLogradouro());
                preencher(campoClienteNumero, c.getNumero()); preencher(campoClienteBairro, c.getBairro());
                preencher(campoClienteCidade, c.getCidade()); preencher(campoClienteUf, c.getUf());
                preencher(campoClienteComplemento, c.getComplemento()); preencher(campoClienteReferencia, c.getPontoReferencia());
                labelClienteOS.setText("Ordens deste cliente: " + ordens.stream()
                        .filter(os -> os.getCliente().getId().equals(c.getId())).count());
            }
        });
        tabelaFuncionarios.getSelectionModel().selectedItemProperty().addListener((o, a, f) -> {
            if (f != null) {
                campoFuncionarioNome.setText(f.getNome()); campoFuncionarioCargo.setText(f.getCargo());
                preencher(campoFuncionarioTelefone, f.getTelefone()); preencher(campoFuncionarioEmail, f.getEmail());
                long total = ordens.stream().filter(os -> os.getFuncionario().getId().equals(f.getId())).count();
                long concluidas = ordens.stream().filter(os -> os.getFuncionario().getId().equals(f.getId()))
                        .filter(os -> os.getStatus() == StatusOS.CONCLUIDA).count();
                labelFuncionarioOS.setText("OS atribuídas: " + total + " | Concluídas: " + concluidas);
            }
        });
        tabelaOS.getSelectionModel().selectedItemProperty().addListener((o, a, os) -> {
            if (os != null) {
                // Restaura a lista antes de selecionar um registro que pode estar oculto pelo filtro.
                clientesParaOS.setPredicate(c -> true);
                funcionariosParaOS.setPredicate(f -> true);
                selecionarPorId(comboCliente, os.getCliente().getId(), Cliente::getId);
                selecionarPorId(comboFuncionario, os.getFuncionario().getId(), Funcionario::getId);
                comboStatus.setValue(os.getStatus()); campoProblema.setText(os.getProblema());
                preencher(campoLocalAtendimento, os.getLocalAtendimento());
                campoDescricaoServico.setText(os.getDescricaoServico() == null ? "" : os.getDescricaoServico());
                campoDataAgendada.setValue(os.getDataAgendada());
                apresentarDatas(os);
            }
        });
        limparOS();
        executar(() -> { atualizarTudo(); return null; });
    }

    /** Campos opcionais podem ser nulos no banco; no formulario exibimos texto vazio. */
    private static void preencher(TextField campo, String valor) { campo.setText(valor == null ? "" : valor); }
    private static String texto(TextInputControl campo) { return campo.getText() == null ? "" : campo.getText().trim(); }
    private static String digitos(String entrada) { return entrada.replaceAll("\\D", ""); }
    private static void validarTamanho(String valor, String campo, int limite) {
        if (valor.length() > limite) throw new IllegalArgumentException(campo + " aceita ate " + limite + " caracteres.");
    }
    private static void validarTelefone(String valor) {
        if (!valor.isBlank() && !digitos(valor).matches("\\d{10,11}"))
            throw new IllegalArgumentException("Telefone deve conter 10 ou 11 digitos (com DDD).");
    }
    private static void validarEmail(String email) {
        if (!email.isBlank() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Informe um e-mail valido.");
    }
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private void apresentarDatas(OrdemServico os) {
        labelAbertura.setText("Abertura: " + os.getDataAbertura());
        labelInicio.setText("Inicio: " + (os.getInicioTrabalho() == null ? "Nao iniciado" : os.getInicioTrabalho().format(FORMATO_DATA)));
        labelFim.setText("Conclusão: " + (os.getFimTrabalho() == null ? "não concluída" : os.getFimTrabalho().format(FORMATO_DATA)));
        labelDuracao.setText("Duração: " + duracao(os));
    }
    /** Calcula horas e minutos sem criar uma entidade extra. */
    private static String duracao(OrdemServico os) {
        if (os.getInicioTrabalho() == null) return "Não iniciada";
        LocalDateTime fim = os.getFimTrabalho() == null ? LocalDateTime.now() : os.getFimTrabalho();
        long minutos = Math.max(0, Duration.between(os.getInicioTrabalho(), fim).toMinutes());
        return String.format("%dh %02dmin%s", minutos / 60, minutos % 60,
                os.getFimTrabalho() == null ? " (em curso)" : "");
    }
    private static boolean cpfValido(String cpf) {
        if (!cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1) return false;
        int soma = 0;
        for (int i = 0; i < 9; i++) soma += Character.digit(cpf.charAt(i), 10) * (10 - i);
        int resto = (soma * 10) % 11;
        int primeiro = resto == 10 ? 0 : resto;
        if (primeiro != Character.digit(cpf.charAt(9), 10)) return false;
        soma = 0;
        for (int i = 0; i < 10; i++) soma += Character.digit(cpf.charAt(i), 10) * (11 - i);
        resto = (soma * 10) % 11;
        return (resto == 10 ? 0 : resto) == Character.digit(cpf.charAt(10), 10);
    }
    private static boolean contem(String texto, String termo) {
        String a = texto == null ? "" : texto.toLowerCase(Locale.ROOT);
        String b = termo == null ? "" : termo.toLowerCase(Locale.ROOT).trim();
        return a.contains(b);
    }
    /**
     * Torna um ComboBox pesquisavel sem criar novos registros.
     * KEY_RELEASED executa o filtro somente quando o usuario digita;
     * assim, escolher um item com o mouse nao dispara outra pesquisa.
     */
    private static <T> FilteredList<T> configurarPesquisa(
            ComboBox<T> combo, ObservableList<T> origem, Function<T, String> obterNome) {
        FilteredList<T> filtrados = new FilteredList<>(origem, item -> true);
        combo.setEditable(true);
        combo.setItems(filtrados);
        combo.setConverter(new StringConverter<>() {
            @Override public String toString(T item) {
                return item == null ? "" : obterNome.apply(item);
            }
            @Override public T fromString(String texto) {
                // Texto digitado nao cadastra nem identifica sozinho uma entidade.
                // So aceita um nome EXATO e unico da lista original.
                var encontrados = origem.stream()
                        .filter(item -> obterNome.apply(item).equalsIgnoreCase(texto.trim()))
                        .limit(2).toList();
                return encontrados.size() == 1 ? encontrados.get(0) : null;
            }
        });
        combo.getEditor().addEventFilter(KeyEvent.KEY_RELEASED, evento -> {
            KeyCode tecla = evento.getCode();
            if (tecla == KeyCode.UP || tecla == KeyCode.DOWN || tecla == KeyCode.ENTER
                    || tecla == KeyCode.ESCAPE || tecla == KeyCode.TAB) return;
            String digitado = combo.getEditor().getText();
            filtrados.setPredicate(item -> contem(obterNome.apply(item), digitado));
            if (!digitado.isBlank() && !combo.isShowing()) combo.show();
        });
        return filtrados;
    }

    private static <T> void selecionarPorId(ComboBox<T> combo, Long id, java.util.function.Function<T,Long> extrairId) {
        combo.getItems().stream().filter(x -> extrairId.apply(x).equals(id)).findFirst().ifPresent(combo::setValue);
    }
    private void atualizarTudo() {
        clientes.setAll(clientesRepo.listar());
        funcionarios.setAll(funcionariosRepo.listar());
        ordens.setAll(osRepo.listar());
        atualizarPainel();
    }
    /** Streams: agrega os mesmos registros que alimentam as tabelas. */
    private void atualizarPainel() {
        long abertas = ordens.stream().filter(o -> o.getStatus() == StatusOS.ABERTA).count();
        long operacao = ordens.stream().filter(o -> o.getStatus() == StatusOS.EM_OPERACAO).count();
        long concluidas = ordens.stream().filter(o -> o.getStatus() == StatusOS.CONCLUIDA).count();
        painelTotal.setText(String.valueOf(ordens.size()));
        painelAbertas.setText(String.valueOf(abertas));
        painelOperacao.setText(String.valueOf(operacao));
        painelConcluidas.setText(String.valueOf(concluidas));
        painelTaxa.setText(ordens.isEmpty() ? "0% concluídas"
                : String.format(Locale.forLanguageTag("pt-BR"), "%.0f%% concluídas", 100.0 * concluidas / ordens.size()));
        recentes.setAll(ordens.stream().sorted((a, b) -> b.getId().compareTo(a.getId())).limit(8).toList());
        // Atualiza também os totais relacionados à seleção atual.
        Cliente cliente = tabelaClientes.getSelectionModel().getSelectedItem();
        if (cliente != null) labelClienteOS.setText("Ordens deste cliente: " + ordens.stream()
                .filter(o -> o.getCliente().getId().equals(cliente.getId())).count());
        Funcionario funcionario = tabelaFuncionarios.getSelectionModel().getSelectedItem();
        if (funcionario != null) {
            long total = ordens.stream().filter(o -> o.getFuncionario().getId().equals(funcionario.getId())).count();
            long concluidasFuncionario = ordens.stream().filter(o -> o.getFuncionario().getId().equals(funcionario.getId()))
                    .filter(o -> o.getStatus() == StatusOS.CONCLUIDA).count();
            labelFuncionarioOS.setText("OS atribuídas: " + total + " | Concluídas: " + concluidasFuncionario);
        }
    }
    /** Aplica filtros combinados sem alterar a lista que representa o banco. */
    private void atualizarFiltrosOS() {
        LocalDate inicio = filtroInicioOS.getValue();
        LocalDate fim = filtroFimOS.getValue();
        Funcionario responsavel = filtroFuncionarioOS.getValue();
        StatusOS status = filtroStatusOS.getValue();
        String termo = buscaOS.getText();
        osFiltradas.setPredicate(o ->
                (contem(o.getProblema(), termo)
                    || contem(o.getCliente().getNome(), termo)
                    || contem(o.getFuncionario().getNome(), termo)
                    || contem(String.valueOf(o.getId()), termo))
                && (status == null || o.getStatus() == status)
                && (responsavel == null || o.getFuncionario().getId().equals(responsavel.getId()))
                && (inicio == null || !o.getDataAbertura().isBefore(inicio))
                && (fim == null || !o.getDataAbertura().isAfter(fim)));
    }
    @FXML private void limparFiltrosOS() {
        buscaOS.clear(); filtroStatusOS.setValue(null);
        filtroFuncionarioOS.setValue(null); filtroInicioOS.setValue(null); filtroFimOS.setValue(null);
    }

    /** Exporta SOMENTE as ordens que estao visiveis apos aplicar os filtros. */
    @FXML private void exportarCSV() { executar(() -> {
        List<OrdemServico> visiveis = List.copyOf(osFiltradas);
        if (visiveis.isEmpty()) throw new IllegalArgumentException("Não há ordens para exportar.");
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Salvar relatório de ordens de serviço");
        seletor.setInitialFileName("ordens_servico.csv");
        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter("Planilha CSV", "*.csv"));
        java.io.File destino = seletor.showSaveDialog(tabelaOS.getScene().getWindow());
        if (destino == null) return null; // Cancelar nao e erro.
        StringBuilder csv = new StringBuilder("OS;Cliente;Funcionário;Status;Abertura;Agendamento;Início;Conclusão;Duração;Local;Problema;Serviço executado\r\n");
        for (OrdemServico os : visiveis) {
            for (String campo : new String[]{String.valueOf(os.getId()), os.getCliente().getNome(),
                    os.getFuncionario().getNome(), String.valueOf(os.getStatus()),
                    String.valueOf(os.getDataAbertura()), dataCSV(os.getDataAgendada()),
                    dataCSV(os.getInicioTrabalho()), dataCSV(os.getFimTrabalho()), duracao(os),
                    os.getLocalAtendimento(), os.getProblema(), os.getDescricaoServico()}) {
                csv.append(csvCampo(campo)).append(';');
            }
            csv.setLength(csv.length() - 1);
            csv.append("\r\n");
        }
        try {
            // BOM UTF-8 facilita a abertura de acentos no Excel para Windows.
            Files.writeString(destino.toPath(), "\uFEFF" + csv, StandardCharsets.UTF_8);
        } catch (IOException erro) {
            throw new IllegalStateException("Falha ao gravar arquivo CSV: " + erro.getMessage(), erro);
        }
        aviso(Alert.AlertType.INFORMATION, "Exportação concluída", visiveis.size() + " ordens exportadas para " + destino.getName());
        return null;
    }); }
    private static String dataCSV(Object valor) { return valor == null ? "" : String.valueOf(valor); }
    /** Aspas protegem ponto-e-virgula e quebras de linha; evita formula de planilha. */
    private static String csvCampo(String valor) {
        String texto = valor == null ? "" : valor.replace("\r", " ").replace("\n", " ");
        if (!texto.isEmpty() && "=+-@".indexOf(texto.charAt(0)) >= 0) texto = "'" + texto;
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    /** Janela com todos os dados da OS, disponivel tambem para impressao. */
    @FXML private void visualizarOS() { executar(() -> {
        OrdemServico os = tabelaOS.getSelectionModel().getSelectedItem();
        if (os == null) throw new IllegalArgumentException("Selecione uma OS na tabela.");
        String relatorio = montarRelatorioOS(os);
        TextArea conteudo = new TextArea(relatorio);
        conteudo.setEditable(false); conteudo.setWrapText(true);
        conteudo.setPrefRowCount(22); conteudo.setPrefColumnCount(75);
        ButtonType imprimir = new ButtonType("Imprimir", ButtonBar.ButtonData.OTHER);
        Alert janela = new Alert(Alert.AlertType.NONE);
        janela.setTitle("Detalhes da OS #" + os.getId());
        janela.setHeaderText("Ordem de Serviço #" + os.getId());
        janela.getDialogPane().setContent(conteudo);
        janela.getButtonTypes().setAll(imprimir, ButtonType.CLOSE);
        if (janela.showAndWait().orElse(ButtonType.CLOSE) == imprimir) imprimirOS(relatorio);
        return null;
    }); }
    private static String montarRelatorioOS(OrdemServico os) {
        Cliente c = os.getCliente();
        Funcionario f = os.getFuncionario();
        String endereco = String.join(", ", java.util.stream.Stream.of(c.getLogradouro(), c.getNumero(),
                c.getBairro(), c.getCidade(), c.getUf()).filter(x -> x != null && !x.isBlank()).toList());
        return "GESTAO_OS - ORDEM DE SERVIÇO #" + os.getId()
                + "\n============================================"
                + "\nSTATUS: " + os.getStatus()
                + "\nABERTURA: " + os.getDataAbertura()
                + "\nAGENDAMENTO: " + dataCSV(os.getDataAgendada())
                + "\nINÍCIO: " + dataCSV(os.getInicioTrabalho())
                + "\nCONCLUSÃO: " + dataCSV(os.getFimTrabalho())
                + "\nDURAÇÃO: " + duracao(os)
                + "\n\nCLIENTE: " + c.getNome()
                + "\nCPF: " + dataCSV(c.getCpf())
                + "\nTELEFONE: " + dataCSV(c.getTelefone())
                + "\nENDEREÇO CADASTRADO: " + endereco
                + "\nLOCAL DO ATENDIMENTO: " + dataCSV(os.getLocalAtendimento())
                + "\n\nFUNCIONÁRIO RESPONSÁVEL: " + f.getNome()
                + "\nCARGO: " + dataCSV(f.getCargo())
                + "\n\nPROBLEMA RELATADO:\n" + os.getProblema()
                + "\n\nSERVIÇO EXECUTADO / OBSERVAÇÕES:\n" + dataCSV(os.getDescricaoServico());
    }
    /** Usa a impressora do sistema operacional e divide textos longos em paginas. */
    private void imprimirOS(String relatorio) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            aviso(Alert.AlertType.ERROR, "Impressora indisponível", "Nenhuma impressora foi encontrada.");
            return;
        }
        if (!job.showPrintDialog(tabelaOS.getScene().getWindow())) return;
        // Uma pagina suporta aproximadamente 55 linhas com fonte monoespacada de 10pt.
        // Quebra cada linha longa para evitar corte horizontal.
        List<String> linhas = new ArrayList<>();
        for (String linha : relatorio.split("\n", -1)) {
            if (linha.isEmpty()) { linhas.add(""); continue; }
            for (int i = 0; i < linha.length(); i += 85)
                linhas.add(linha.substring(i, Math.min(linha.length(), i + 85)));
        }
        boolean sucesso = true;
        for (int i = 0; i < linhas.size(); i += 55) {
            Text pagina = new Text(String.join("\n", linhas.subList(i, Math.min(i + 55, linhas.size()))));
            pagina.setFont(Font.font("Monospaced", 10));
            if (!job.printPage(pagina)) { sucesso = false; break; }
        }
        if (sucesso) job.endJob(); else job.cancelJob();
    }

    private static String obrigatorio(TextInputControl campo, String nome) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isBlank()) throw new IllegalArgumentException("Preencha: " + nome);
        return texto;
    }
    /** Executa uma ação protegida; erros esperados aparecem em Alerts, não no console. */
    private void executar(Supplier<Void> acao) {
        try { acao.get(); }
        catch (Exception erro) { aviso(Alert.AlertType.ERROR, "Não foi possível concluir a operação", mensagem(erro)); }
    }
    private String mensagem(Throwable erro) {
        if (erro instanceof IllegalArgumentException) return erro.getMessage();
        return erro instanceof IllegalStateException ? erro.getMessage() : "Verifique os dados e os vínculos existentes. Detalhe técnico: " + erro.getClass().getSimpleName();
    }
    private void aviso(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo, mensagem, ButtonType.OK);
        alerta.setTitle("Ordens de Serviço"); alerta.setHeaderText(titulo); alerta.showAndWait();
    }
    private boolean confirmar() {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, "Deseja realmente excluir o registro selecionado?", ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText("Confirmação de exclusão");
        return alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    @FXML private void salvarCliente() { executar(() -> {
        String nome = obrigatorio(campoClienteNome, "nome do cliente");
        String telefone = texto(campoClienteTelefone);
        String cpf = digitos(texto(campoClienteCpf));
        String cep = digitos(texto(campoClienteCep));
        String email = texto(campoClienteEmail);
        validarTamanho(nome, "Nome", 100);
        validarTelefone(telefone); validarEmail(email);
        if (!cpf.isEmpty() && !cpfValido(cpf)) throw new IllegalArgumentException("Informe um CPF válido (incluindo os dígitos verificadores).");
        if (!cep.isEmpty() && !cep.matches("\\d{8}")) throw new IllegalArgumentException("CEP deve ter 8 digitos.");
        if (!texto(campoClienteUf).isBlank() && !texto(campoClienteUf).matches("(?i)[a-z]{2}"))
            throw new IllegalArgumentException("UF deve conter duas letras, como RS ou SP.");
        Cliente c = tabelaClientes.getSelectionModel().getSelectedItem();
        Long idEmEdicao = c == null ? -1L : c.getId();
        if (!cpf.isEmpty() && clientes.stream().anyMatch(outro -> !outro.getId().equals(idEmEdicao) && cpf.equals(outro.getCpf())))
            throw new IllegalArgumentException("Ja existe um cliente com esse CPF.");
        if (c == null) c = new Cliente(nome, telefone);
        c.setNome(nome); c.setTelefone(telefone); c.setCpf(cpf); c.setEmail(email);
        c.setCep(cep); c.setLogradouro(texto(campoClienteLogradouro));
        c.setNumero(texto(campoClienteNumero)); c.setBairro(texto(campoClienteBairro));
        c.setCidade(texto(campoClienteCidade)); c.setUf(texto(campoClienteUf).toUpperCase(Locale.ROOT));
        c.setComplemento(texto(campoClienteComplemento)); c.setPontoReferencia(texto(campoClienteReferencia));
        validarTamanho(c.getLogradouro(), "Logradouro", 100);
        validarTamanho(c.getNumero(), "Numero", 10);
        validarTamanho(c.getBairro(), "Bairro", 60);
        validarTamanho(c.getCidade(), "Cidade", 60);
        validarTamanho(c.getComplemento(), "Complemento", 100);
        validarTamanho(c.getPontoReferencia(), "Referencia", 160);
        clientesRepo.salvar(c); atualizarTudo(); limparCliente();
        aviso(Alert.AlertType.INFORMATION, "Cliente salvo", "Dados gravados com sucesso."); return null;
    }); }
    @FXML private void excluirCliente() { executar(() -> {
        Cliente c = tabelaClientes.getSelectionModel().getSelectedItem();
        if (c == null) throw new IllegalArgumentException("Selecione um cliente.");
        if (ordens.stream().anyMatch(o -> o.getCliente().getId().equals(c.getId())))
            throw new IllegalArgumentException("O cliente possui ordens de serviço. Exclua ou realoque as ordens antes.");
        if (confirmar()) { clientesRepo.excluir(c.getId()); atualizarTudo(); limparCliente();
            aviso(Alert.AlertType.INFORMATION, "Cliente excluído", "Registro excluído com sucesso."); }
        return null;
    }); }
    @FXML private void limparCliente() {
        tabelaClientes.getSelectionModel().clearSelection();
        for (TextField f : new TextField[]{campoClienteNome, campoClienteTelefone, campoClienteCpf,
                campoClienteEmail, campoClienteCep, campoClienteLogradouro, campoClienteNumero,
                campoClienteBairro, campoClienteCidade, campoClienteUf, campoClienteComplemento, campoClienteReferencia}) f.clear();
        labelClienteOS.setText("Selecione um cliente para consultar suas OS.");
    }

    @FXML private void salvarFuncionario() { executar(() -> {
        String nome = obrigatorio(campoFuncionarioNome, "nome do funcionário");
        String cargo = obrigatorio(campoFuncionarioCargo, "cargo");
        String telefone = texto(campoFuncionarioTelefone);
        String email = texto(campoFuncionarioEmail);
        validarTamanho(nome, "Nome", 100); validarTamanho(cargo, "Cargo", 60);
        validarTelefone(telefone); validarEmail(email);
        Funcionario f = tabelaFuncionarios.getSelectionModel().getSelectedItem();
        if (f == null) f = new Funcionario(nome, cargo);
        f.setNome(nome); f.setCargo(cargo); f.setTelefone(telefone); f.setEmail(email);
        funcionariosRepo.salvar(f); atualizarTudo(); limparFuncionario();
        aviso(Alert.AlertType.INFORMATION, "Funcionário salvo", "Dados gravados com sucesso."); return null;
    }); }
    @FXML private void excluirFuncionario() { executar(() -> {
        Funcionario f = tabelaFuncionarios.getSelectionModel().getSelectedItem();
        if (f == null) throw new IllegalArgumentException("Selecione um funcionário.");
        if (ordens.stream().anyMatch(o -> o.getFuncionario().getId().equals(f.getId())))
            throw new IllegalArgumentException("O funcionário está vinculado a uma OS. Reatribua a OS antes.");
        if (confirmar()) { funcionariosRepo.excluir(f.getId()); atualizarTudo(); limparFuncionario();
            aviso(Alert.AlertType.INFORMATION, "Funcionário excluído", "Registro excluído com sucesso."); }
        return null;
    }); }
    @FXML private void limparFuncionario() {
        tabelaFuncionarios.getSelectionModel().clearSelection();
        campoFuncionarioNome.clear(); campoFuncionarioCargo.clear();
        campoFuncionarioTelefone.clear(); campoFuncionarioEmail.clear();
        labelFuncionarioOS.setText("Selecione um funcionário para consultar suas OS.");
    }

    @FXML private void salvarOS() { executar(() -> {
        String problema = obrigatorio(campoProblema, "descrição do problema");
        Cliente cliente = comboCliente.getValue();
        Funcionario funcionario = comboFuncionario.getValue();
        // Impede gravar nomes digitados livremente sem selecionar cadastro valido.
        if (cliente == null || !clientes.contains(cliente)
                || !cliente.getNome().equals(comboCliente.getEditor().getText())
                || funcionario == null || !funcionarios.contains(funcionario)
                || !funcionario.getNome().equals(comboFuncionario.getEditor().getText()))
            throw new IllegalArgumentException("Selecione cliente e funcionário na lista de resultados da pesquisa.");
        String local = texto(campoLocalAtendimento);
        String descricao = texto(campoDescricaoServico);
        validarTamanho(problema, "Problema", 1000);
        validarTamanho(local, "Local de atendimento", 250);
        validarTamanho(descricao, "Serviço executado", 2000);
        StatusOS novoStatus = comboStatus.getValue() == null ? StatusOS.ABERTA : comboStatus.getValue();
        OrdemServico selecionada = tabelaOS.getSelectionModel().getSelectedItem();
        // Cria uma cópia para edição: falha de validação não altera o objeto exibido.
        OrdemServico os = selecionada == null
                ? new OrdemServico(cliente, funcionario, problema) : copiarOS(selecionada);
        os.setCliente(cliente);
        os.setFuncionario(funcionario);
        os.setProblema(problema);
        os.setLocalAtendimento(local);
        os.setDescricaoServico(descricao);
        os.setDataAgendada(campoDataAgendada.getValue());
        // Todas as regras de ciclo de vida ficam na camada de serviço.
        osService.prepararStatus(os, novoStatus, LocalDateTime.now());
        osService.salvar(os);
        atualizarTudo(); limparOS();
        aviso(Alert.AlertType.INFORMATION, "Ordem salva", "Ordem de serviço gravada com sucesso.");
        return null;
    }); }
    /** Cópia de edição evita mudanças na tabela antes do commit. */
    private static OrdemServico copiarOS(OrdemServico original) {
        OrdemServico copia = new OrdemServico(original.getCliente(), original.getFuncionario(), original.getProblema());
        copia.setId(original.getId());
        copia.setDataAbertura(original.getDataAbertura());
        copia.setStatus(original.getStatus());
        copia.setInicioTrabalho(original.getInicioTrabalho());
        copia.setFimTrabalho(original.getFimTrabalho());
        copia.setDataAgendada(original.getDataAgendada());
        copia.setLocalAtendimento(original.getLocalAtendimento());
        copia.setDescricaoServico(original.getDescricaoServico());
        return copia;
    }
    @FXML private void excluirOS() { executar(() -> {
        OrdemServico os = tabelaOS.getSelectionModel().getSelectedItem();
        if (os == null) throw new IllegalArgumentException("Selecione uma ordem de serviço.");
        if (confirmar()) { osRepo.excluir(os.getId()); atualizarTudo(); limparOS();
            aviso(Alert.AlertType.INFORMATION, "OS excluída", "Ordem de serviço excluída com sucesso."); }
        return null;
    }); }
    @FXML private void limparOS() {
        tabelaOS.getSelectionModel().clearSelection();
        clientesParaOS.setPredicate(c -> true);
        funcionariosParaOS.setPredicate(f -> true);
        comboCliente.setValue(null); comboFuncionario.setValue(null);
        comboCliente.getEditor().clear(); comboFuncionario.getEditor().clear();
        comboStatus.setValue(StatusOS.ABERTA); campoProblema.clear();
        campoLocalAtendimento.clear(); campoDescricaoServico.clear();
        campoDataAgendada.setValue(null);
        labelAbertura.setText("Abertura: na criacao");
        labelInicio.setText("Início: não iniciado"); labelFim.setText("Conclusão: não concluída");
        labelDuracao.setText("Duração: não iniciada");
    }
}
