package gestao_os.service;

import gestao_os.model.*;
import gestao_os.repository.Repositorio;

/** Regras que envolvem mais de uma entidade ficam fora do controlador visual. */
public class OrdemServicoService {
    private final Repositorio<OrdemServico> repositorio = new Repositorio<>(OrdemServico.class);

    public void salvar(OrdemServico os) {
        if (os.getCliente() == null || os.getFuncionario() == null)
            throw new IllegalArgumentException("Selecione um cliente e um funcionário.");
        if (os.getProblema() == null || os.getProblema().isBlank())
            throw new IllegalArgumentException("Informe a descrição do problema.");
        // Entidades já cadastradas são referenciadas pelo ID na mesma transação da OS.
        repositorio.salvar(os);
    }
}
