package gestao_os.model;

/** Enum evita erros de digitação nos possíveis estados de uma ordem. */
public enum StatusOS {
    ABERTA("Aberta"), EM_OPERACAO("Em operação"), CONCLUIDA("Concluída");
    private final String descricao;
    StatusOS(String descricao) { this.descricao = descricao; }
    @Override public String toString() { return descricao; }
}
