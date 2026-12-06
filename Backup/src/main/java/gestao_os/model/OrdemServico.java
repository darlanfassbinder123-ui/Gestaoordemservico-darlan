package gestao_os.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Uma OS pertence a um cliente e possui um funcionário responsável. */
@Entity
public class OrdemServico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDate dataAbertura;
    @Column(nullable = false, length = 1000)
    private String problema;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatusOS status;

    // ManyToOne: várias OS podem apontar para o mesmo cliente/funcionário.
    @ManyToOne(optional = false) @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    @ManyToOne(optional = false) @JoinColumn(name = "funcionario_id", nullable = false)
    private Funcionario funcionario;

    public OrdemServico() {}
    public OrdemServico(Cliente cliente, Funcionario funcionario, String problema) {
        this.cliente = cliente; this.funcionario = funcionario; this.problema = problema;
        this.dataAbertura = LocalDate.now(); this.status = StatusOS.ABERTA;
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
}
