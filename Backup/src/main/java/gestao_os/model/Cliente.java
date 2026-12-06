package gestao_os.model;

import jakarta.persistence.*;

/** Cliente é persistente: cada objeto corresponde a uma linha da tabela cliente. */
@Entity
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String nome;
    @Column(length = 20)
    private String telefone;

    public Cliente() {} // Construtor sem argumentos exigido pela JPA.
    public Cliente(String nome, String telefone) { this.nome = nome; this.telefone = telefone; }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    @Override public String toString() { return nome; } // Texto exibido no ComboBox.
}
