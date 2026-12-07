package gestao_os.model;

import jakarta.persistence.*;

/**
 * Representa o cliente atendido. Os dados de endereco ficam nesta classe:
 * isto permite uma ficha mais completa SEM criar uma quarta entidade JPA.
 */
@Entity
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100) private String nome;
    @Column(length = 20) private String telefone;
    @Column(length = 11) private String cpf;
    @Column(length = 120) private String email;
    @Column(length = 8) private String cep;
    @Column(length = 100) private String logradouro;
    @Column(length = 10) private String numero;
    @Column(length = 60) private String bairro;
    @Column(length = 60) private String cidade;
    @Column(length = 2) private String uf;
    @Column(length = 100) private String complemento;
    @Column(length = 160) private String pontoReferencia;

    public Cliente() {} // JPA precisa de construtor sem argumentos.
    public Cliente(String nome, String telefone) { this.nome = nome; this.telefone = telefone; }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }
    public String getLogradouro() { return logradouro; }
    public void setLogradouro(String logradouro) { this.logradouro = logradouro; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }
    public String getComplemento() { return complemento; }
    public void setComplemento(String complemento) { this.complemento = complemento; }
    public String getPontoReferencia() { return pontoReferencia; }
    public void setPontoReferencia(String pontoReferencia) { this.pontoReferencia = pontoReferencia; }
    @Override public String toString() { return nome; }
}
