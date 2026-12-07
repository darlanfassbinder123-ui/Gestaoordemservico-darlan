package gestao_os.service;

import gestao_os.model.*;
import gestao_os.repository.Repositorio;
import java.time.LocalDateTime;

/**
 * Regras de negócio da OS, independentes da tela JavaFX.
 * Apenas três entidades persistentes: Cliente, Funcionario e OrdemServico.
 */
public class OrdemServicoService {
    private final Repositorio<OrdemServico> repositorio = new Repositorio<>(OrdemServico.class);

    /**
     * Atualiza o ciclo de vida: ABERTA -> EM_OPERACAO -> CONCLUIDA.
     * Para manter o histórico temporal coerente, não permitimos retroceder o status.
     */
    public void prepararStatus(OrdemServico os, StatusOS destino, LocalDateTime agora) {
        StatusOS atual = os.getStatus();
        if (atual == StatusOS.ABERTA && destino == StatusOS.CONCLUIDA)
            throw new IllegalArgumentException("Inicie a OS (Em operação) antes de concluí-la.");
        if (atual == StatusOS.CONCLUIDA && destino != StatusOS.CONCLUIDA)
            throw new IllegalArgumentException("Uma OS concluída não pode voltar a outro status.");
        if (atual == StatusOS.EM_OPERACAO && destino == StatusOS.ABERTA)
            throw new IllegalArgumentException("Uma OS iniciada não pode voltar para Aberta.");
        if (destino == StatusOS.CONCLUIDA && (os.getDescricaoServico() == null || os.getDescricaoServico().isBlank()))
            throw new IllegalArgumentException("Informe o serviço executado antes de concluir a OS.");
        if (destino != StatusOS.ABERTA && os.getInicioTrabalho() == null)
            os.setInicioTrabalho(agora);
        if (destino == StatusOS.CONCLUIDA && os.getFimTrabalho() == null)
            os.setFimTrabalho(agora);
        if (os.getInicioTrabalho() != null && os.getFimTrabalho() != null
                && os.getFimTrabalho().isBefore(os.getInicioTrabalho()))
            throw new IllegalArgumentException("A conclusão não pode ser anterior ao início.");
        os.setStatus(destino);
    }

    public void salvar(OrdemServico os) {
        if (os.getCliente() == null || os.getFuncionario() == null)
            throw new IllegalArgumentException("Selecione um cliente e um funcionário.");
        if (os.getProblema() == null || os.getProblema().isBlank())
            throw new IllegalArgumentException("Informe a descrição do problema.");
        // A transação de commit/rollback é implementada pelo Repositorio.
        repositorio.salvar(os);
    }
}
