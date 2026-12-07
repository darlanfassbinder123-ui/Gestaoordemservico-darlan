package gestao_os.repository;

import gestao_os.persistencia.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.function.Consumer;

/** Repositório genérico; a tela nunca precisa abrir transações ou escrever JPQL. */
public class Repositorio<T> {
    private final Class<T> tipo;
    public Repositorio(Class<T> tipo) { this.tipo = tipo; }

    public List<T> listar() {
        EntityManager em = JpaUtil.novoEntityManager();
        try {
            return em.createQuery("SELECT e FROM " + tipo.getSimpleName() + " e", tipo).getResultList();
        } finally { em.close(); }
    }

    public void salvar(T entidade) { emTransacao(em -> em.merge(entidade)); }

    public void excluir(Long id) {
        emTransacao(em -> {
            T encontrada = em.find(tipo, id);
            if (encontrada != null) em.remove(encontrada);
        });
    }

    /** commit ou rollback: nenhuma operação de escrita fica pela metade. */
    public static void emTransacao(Consumer<EntityManager> acao) {
        EntityManager em = JpaUtil.novoEntityManager();
        try {
            EntityTransaction transacao = em.getTransaction();
            try {
                transacao.begin();
                acao.accept(em);
                transacao.commit();
            } catch (RuntimeException erro) {
                if (transacao.isActive()) transacao.rollback();
                throw erro; // Quem chamou exibe a mensagem adequada.
            }
        } finally { em.close(); }
    }
}
