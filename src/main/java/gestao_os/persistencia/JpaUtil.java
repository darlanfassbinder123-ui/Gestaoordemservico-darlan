package gestao_os.persistencia;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/** Factory única durante toda a execução; EntityManager nasce por operação. */
public final class JpaUtil {
    private static final EntityManagerFactory FABRICA = Persistence.createEntityManagerFactory("osPU");
    private JpaUtil() {}
    public static EntityManager novoEntityManager() { return FABRICA.createEntityManager(); }
    public static void fechar() { if (FABRICA.isOpen()) FABRICA.close(); }
}
