package co.edu.icesi.pbl.tienda;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;

/** Envuelve un DataSource y lleva la cuenta de las conexiones que se piden y no se cierran. */
final class ContadorDeConexiones {

    private final AtomicInteger abiertas = new AtomicInteger();
    private final DataSource dataSource;

    ContadorDeConexiones(DataSource real) {
        dataSource = (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
                new Class<?>[] { DataSource.class }, (proxy, metodo, args) -> {
                    Object resultado = invocar(metodo, real, args);
                    if (metodo.getName().equals("getConnection")) {
                        abiertas.incrementAndGet();
                        return contar((Connection) resultado);
                    }
                    return resultado;
                });
    }

    DataSource dataSource() {
        return dataSource;
    }

    int abiertas() {
        return abiertas.get();
    }

    private Connection contar(Connection real) {
        AtomicBoolean cerrada = new AtomicBoolean();
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[] { Connection.class }, (proxy, metodo, args) -> {
                    if (metodo.getName().equals("close") && cerrada.compareAndSet(false, true)) {
                        abiertas.decrementAndGet();
                    }
                    return invocar(metodo, real, args);
                });
    }

    private static Object invocar(Method metodo, Object destino, Object[] args) throws Throwable {
        try {
            return metodo.invoke(destino, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
