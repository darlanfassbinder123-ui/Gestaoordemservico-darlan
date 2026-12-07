package gestao_os.model;

import jakarta.persistence.*;

/** Funcionarios podem ser responsaveis por diversas ordens de servico.
 * Nao ha senha: autenticacao nao faz parte do escopo atual da disciplina. */
@Entity
public class Funcionario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100) private String nome;
    @Column(nullable = false, length = 60) private String cargo;
    @Column(length = 20) private String telefone;
    @Column(length = 120) private String email;

    public Funcionario() {}
    public Funcionario(String nome, String cargo) { this.nome = nome; this.cargo = cargo; }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    @Override public String toString() { return nome; }
}
