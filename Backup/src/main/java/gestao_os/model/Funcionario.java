package gestao_os.model;

import jakarta.persistence.*;

/** Dados básicos do funcionário; autenticação fica fora do escopo desta versão. */
@Entity
public class Funcionario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String nome;
    @Column(nullable = false, length = 60)
    private String cargo;

    public Funcionario() {}
    public Funcionario(String nome, String cargo) { this.nome = nome; this.cargo = cargo; }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    @Override public String toString() { return nome; }
}
