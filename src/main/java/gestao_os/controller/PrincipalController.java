package gestao_os.controller;

import gestao_os.model.*;
import gestao_os.repository.Repositorio;
import gestao_os.service.OrdemServicoService;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDateTime;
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
    @FXML private TableColumn<OrdemServico, Long> colunaOSId;
    @FXML private TableColumn<OrdemServico, String> colunaOSCliente, colunaOSFuncionario;
    @FXML private TableColumn<OrdemServico, StatusOS> colunaOSStatus;
    @FXML private ComboBox<Cliente> comboCliente;
    @FXML private ComboBox<Funcionario> comboFuncionario;
    @FXML private ComboBox<StatusOS> comboStatus;
    @FXML private TextArea campoProblema, campoDescricaoServico;
    @FXML private TextField campoNumeroReferencia, campoLocalAtendimento;
    @FXML private DatePicker campoDataAgendada;
    @FXML private Label labelAbertura, labelInicio, labelFim;
    @FXML private TableColumn<OrdemServico, String> colunaOSReferencia, colunaOSAgendamento;
    @FXML private TextField buscaOS;
    @FXML private Label totalOS;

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
        colunaOSReferencia.setCellValueFactory(new PropertyValueFactory<>("numeroReferencia"));
        colunaOSAgendamento.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataAgendada() == null ? "" : c.getValue().getDataAgendada().toString()));

        // Para colunas calculadas, uma lambda transforma cada OS no nome relacionado.
        colunaOSCliente.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCliente().getNome()));
        colunaOSFuncionario.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFuncionario().getNome()));

        // FilteredList é uma visualização filtrada, sem alterar os dados originais.
        FilteredList<Cliente> clientesVisiveis = new FilteredList<>(clientes, c -> true);
        FilteredList<Funcionario> funcionariosVisiveis = new FilteredList<>(funcionarios, f -> true);
        FilteredList<OrdemServico> osVisiveis = new FilteredList<>(ordens, os -> true);
        tabelaClientes.setItems(clientesVisiveis);
        tabelaFuncionarios.setItems(funcionariosVisiveis);
        tabelaOS.setItems(osVisiveis);

        buscaCliente.textProperty().addListener((obs, anterior, novo) ->
                clientesVisiveis.setPredicate(c -> contem(c.getNome(), novo) || contem(c.getCpf(), novo) || contem(c.getCidade(), novo)));
        buscaFuncionario.textProperty().addListener((obs, anterior, novo) ->
                funcionariosVisiveis.setPredicate(f -> contem(f.getNome(), novo) || contem(f.getCargo(), novo)));
        buscaOS.textProperty().addListener((obs, anterior, novo) ->
                osVisiveis.setPredicate(o -> contem(o.getProblema(), novo) ||
                        contem(o.getCliente().getNome(), novo) || contem(o.getNumeroReferencia(), novo) ||
                        contem(o.getFuncionario().getNome(), novo) || contem(String.valueOf(o.getId()), novo)));

        // Bindings mantém os rótulos atualizados automaticamente após inserção/exclusão.
        totalClientes.textProperty().bind(Bindings.size(clientesVisiveis).asString("Clientes exibidos: %d"));
        totalOS.textProperty().bind(Bindings.size(osVisiveis).asString("Ordens exibidas: %d"));
        comboCliente.setItems(clientes);
        comboFuncionario.setItems(funcionarios);
        comboStatus.setItems(FXCollections.observableArrayList(StatusOS.values()));
        comboStatus.setValue(StatusOS.ABERTA);

        // Listeners preenchem o formulário quando o usuário seleciona uma linha.
        tabelaClientes.getSelectionModel().selectedItemProperty().addListener((o, a, c) -> {
            if (c != null) {
                campoClienteNome.setText(c.getNome()); campoClienteTelefone.setText(c.getTelefone());
                preencher(campoClienteCpf, c.getCpf()); preencher(campoClienteEmail, c.getEmail());
                preencher(campoClienteCep, c.getCep()); preencher(campoClienteLogradouro, c.getLogradouro());
                preencher(campoClienteNumero, c.getNumero()); preencher(campoClienteBairro, c.getBairro());
                preencher(campoClienteCidade, c.getCidade()); preencher(campoClienteUf, c.getUf());
                preencher(campoClienteComplemento, c.getComplemento()); preencher(campoClienteReferencia, c.getPontoReferencia());
            }
        });
        tabelaFuncionarios.getSelectionModel().selectedItemProperty().addListener((o, a, f) -> {
            if (f != null) {
                campoFuncionarioNome.setText(f.getNome()); campoFuncionarioCargo.setText(f.getCargo());
                preencher(campoFuncionarioTelefone, f.getTelefone()); preencher(campoFuncionarioEmail, f.getEmail());
            }
        });
        tabelaOS.getSelectionModel().selectedItemProperty().addListener((o, a, os) -> {
            if (os != null) {
                selecionarPorId(comboCliente, os.getCliente().getId(), Cliente::getId);
                selecionarPorId(comboFuncionario, os.getFuncionario().getId(), Funcionario::getId);
                comboStatus.setValue(os.getStatus()); campoProblema.setText(os.getProblema());
                preencher(campoNumeroReferencia, os.getNumeroReferencia());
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
        labelFim.setText("Conclusao: " + (os.getFimTrabalho() == null ? "Nao concluido" : os.getFimTrabalho().format(FORMATO_DATA)));
    }
    private static boolean contem(String texto, String termo) {
        String a = texto == null ? "" : texto.toLowerCase(Locale.ROOT);
        String b = termo == null ? "" : termo.toLowerCase(Locale.ROOT).trim();
        return a.contains(b);
    }
    private static <T> void selecionarPorId(ComboBox<T> combo, Long id, java.util.function.Function<T,Long> extrairId) {
        combo.getItems().stream().filter(x -> extrairId.apply(x).equals(id)).findFirst().ifPresent(combo::setValue);
    }
    private void atualizarTudo() {
        clientes.setAll(clientesRepo.listar());
        funcionarios.setAll(funcionariosRepo.listar());
        ordens.setAll(osRepo.listar());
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
        return "Verifique os dados e os vínculos existentes. Detalhe técnico: " + erro.getClass().getSimpleName();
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
        if (!cpf.isEmpty() && !cpf.matches("\\d{11}")) throw new IllegalArgumentException("CPF deve ter 11 digitos.");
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
        if (confirmar()) { clientesRepo.excluir(c.getId()); atualizarTudo(); limparCliente(); }
        return null;
    }); }
    @FXML private void limparCliente() {
        tabelaClientes.getSelectionModel().clearSelection();
        for (TextField f : new TextField[]{campoClienteNome, campoClienteTelefone, campoClienteCpf,
                campoClienteEmail, campoClienteCep, campoClienteLogradouro, campoClienteNumero,
                campoClienteBairro, campoClienteCidade, campoClienteUf, campoClienteComplemento, campoClienteReferencia}) f.clear();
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
        if (confirmar()) { funcionariosRepo.excluir(f.getId()); atualizarTudo(); limparFuncionario(); }
        return null;
    }); }
    @FXML private void limparFuncionario() {
        tabelaFuncionarios.getSelectionModel().clearSelection();
        campoFuncionarioNome.clear(); campoFuncionarioCargo.clear();
        campoFuncionarioTelefone.clear(); campoFuncionarioEmail.clear();
    }

    @FXML private void salvarOS() { executar(() -> {
        String problema = obrigatorio(campoProblema, "descrição do problema");
        Cliente c = comboCliente.getValue(); Funcionario f = comboFuncionario.getValue();
        if (c == null || f == null) throw new IllegalArgumentException("Cadastre e selecione um cliente e um funcionário.");
        OrdemServico os = tabelaOS.getSelectionModel().getSelectedItem();
        if (os == null) os = new OrdemServico(c, f, problema);
        else { os.setCliente(c); os.setFuncionario(f); os.setProblema(problema); }
        String referencia = texto(campoNumeroReferencia);
        String local = texto(campoLocalAtendimento);
        String descricao = texto(campoDescricaoServico);
        validarTamanho(referencia, "Numero de referencia", 20);
        validarTamanho(local, "Local de atendimento", 250);
        validarTamanho(problema, "Problema", 1000);
        validarTamanho(descricao, "Descricao do servico", 2000);
        os.setNumeroReferencia(referencia); os.setLocalAtendimento(local);
        os.setDescricaoServico(descricao); os.setDataAgendada(campoDataAgendada.getValue());
        StatusOS novoStatus = comboStatus.getValue() == null ? StatusOS.ABERTA : comboStatus.getValue();
        // Regras de ciclo de vida: nao se pode concluir sem registrar o inicio.
        LocalDateTime agora = LocalDateTime.now();
        if (novoStatus != StatusOS.ABERTA && os.getInicioTrabalho() == null) os.setInicioTrabalho(agora);
        if (novoStatus == StatusOS.CONCLUIDA && os.getFimTrabalho() == null) os.setFimTrabalho(agora);
        if (novoStatus == StatusOS.EM_OPERACAO) os.setFimTrabalho(null);
        if (novoStatus == StatusOS.ABERTA) { os.setInicioTrabalho(null); os.setFimTrabalho(null); }
        os.setStatus(novoStatus);
        osService.salvar(os); atualizarTudo(); limparOS();
        aviso(Alert.AlertType.INFORMATION, "Ordem salva", "Ordem de serviço gravada com sucesso."); return null;
    }); }
    @FXML private void excluirOS() { executar(() -> {
        OrdemServico os = tabelaOS.getSelectionModel().getSelectedItem();
        if (os == null) throw new IllegalArgumentException("Selecione uma ordem de serviço.");
        if (confirmar()) { osRepo.excluir(os.getId()); atualizarTudo(); limparOS(); }
        return null;
    }); }
    @FXML private void limparOS() {
        tabelaOS.getSelectionModel().clearSelection(); comboCliente.setValue(null); comboFuncionario.setValue(null);
        comboStatus.setValue(StatusOS.ABERTA); campoProblema.clear();
        campoNumeroReferencia.clear(); campoLocalAtendimento.clear(); campoDescricaoServico.clear();
        campoDataAgendada.setValue(null);
        labelAbertura.setText("Abertura: na criacao");
        labelInicio.setText("Inicio: nao iniciado"); labelFim.setText("Conclusao: nao concluido");
    }
}
