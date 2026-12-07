package gestao_os.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Uma ordem pertence a um Cliente e a um Funcionario responsavel.
 * @ManyToOne permite varias ordens para o mesmo cliente ou funcionario.
 * Datas de inicio e fim registram as transicoes de status automaticamente.
 */
@Entity
public class OrdemServico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private LocalDate dataAbertura;
    @Column(nullable = false, length = 1000) private String problema;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private StatusOS status;
    @Column(length = 20) private String numeroReferencia;
    @Column(length = 2000) private String descricaoServico;
    @Column(length = 250) private String localAtendimento;
    private LocalDate dataAgendada;
    private LocalDateTime inicioTrabalho;
    private LocalDateTime fimTrabalho;

    @ManyToOne(optional = false) @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    @ManyToOne(optional = false) @JoinColumn(name = "funcionario_id", nullable = false)
    private Funcionario funcionario;

    public OrdemServico() {}
    public OrdemServico(Cliente cliente, Funcionario funcionario, String problema) {
        this.cliente = cliente;
        this.funcionario = funcionario;
        this.problema = problema;
        this.dataAbertura = LocalDate.now();
        this.status = StatusOS.ABERTA;
    }
    public Long getId() { return id; }
    public LocalDate getDataAbertura() { return dataAbertura; }
    public String getProblema() { return problema; }
    public void setProblema(String problema) { this.problema = problema; }
    public StatusOS getStatus() { return status; }
    public void setStatus(StatusOS status) { this.status = status; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Funcionario getFuncionario() { return funcionario; }
    public void setFuncionario(Funcionario funcionario) { this.funcionario = funcionario; }
    public String getNumeroReferencia() { return numeroReferencia; }
    public void setNumeroReferencia(String numeroReferencia) { this.numeroReferencia = numeroReferencia; }
    public String getDescricaoServico() { return descricaoServico; }
    public void setDescricaoServico(String descricaoServico) { this.descricaoServico = descricaoServico; }
    public String getLocalAtendimento() { return localAtendimento; }
    public void setLocalAtendimento(String localAtendimento) { this.localAtendimento = localAtendimento; }
    public LocalDate getDataAgendada() { return dataAgendada; }
    public void setDataAgendada(LocalDate dataAgendada) { this.dataAgendada = dataAgendada; }
    public LocalDateTime getInicioTrabalho() { return inicioTrabalho; }
    public void setInicioTrabalho(LocalDateTime inicioTrabalho) { this.inicioTrabalho = inicioTrabalho; }
    public LocalDateTime getFimTrabalho() { return fimTrabalho; }
    public void setFimTrabalho(LocalDateTime fimTrabalho) { this.fimTrabalho = fimTrabalho; }
}
