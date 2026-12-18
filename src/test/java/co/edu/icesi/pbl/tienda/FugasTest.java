package co.edu.icesi.pbl.tienda;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

/** Llama cada método 20 veces y cuenta las conexiones que quedan sin cerrar. */
class FugasTest {

    private static final int VECES = 20;

    private static ContadorDeConexiones contador;
    private static Reportes reportes;

    @BeforeAll
    static void preparar() {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL("jdbc:postgresql://localhost:5432/tienda");
        dataSource.setUser("pbl");
        dataSource.setPassword("pbl");
        contador = new ContadorDeConexiones(dataSource);
        reportes = new Reportes(contador.dataSource());
    }

    @Test
    void masVendidos() throws Exception {
        sinFugas(() -> reportes.masVendidos(3));
    }

    @Test
    void unidadesDeUnClienteSinPedidos() throws Exception {
        sinFugas(() -> assertThrows(DataAccessException.class, () -> reportes.unidadesDe("3003")));
    }

    @Test
    void stockBajo() throws Exception {
        sinFugas(() -> reportes.stockBajo(1));
    }

    @Test
    void clientesRegistrados() throws Exception {
        sinFugas(() -> reportes.clientesRegistrados());
    }

    interface Accion {
        void ejecutar() throws Exception;
    }

    private static void sinFugas(Accion accion) throws Exception {
        int antes = contador.abiertas();
        for (int i = 0; i < VECES; i++) {
            accion.ejecutar();
        }
        int fugas = contador.abiertas() - antes;
        assertEquals(0, fugas, fugas + " conexiones quedaron abiertas");
    }
}
