package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import mx.tecnm.knaplab.Solucion;

/**
 * Prueba de estrés de la Parte P1: 8 hilos arrancan a la vez y el hilo h propone, en orden, los
 * valores v = 8k + h para k = 1..10 000, cada uno con la selección {@code List.of((int) v)}. Al
 * final, el valor debe ser 80 007, el mayor propuesto, y la selección {@code List.of(80007)}.
 *
 * <p>Además de la señal de salida, un segundo {@code CountDownLatch} hace que el hilo principal
 * espere a que los 8 hilos estén listos antes de dar la salida, para que arranquen lo más juntos
 * posible.
 *
 * <p>La versión original tiene los defectos, así que su prueba falla y no corre en {@code mvn
 * verify}. Para verla fallar:
 * {@code mvn -pl knaplab-core test -Dtest=IncumbenteEstresTest -Destres.original=true}. Las
 * repeticiones se cambian con {@code -Destres.repeticiones=1000}.
 */
class IncumbenteEstresTest {

    private static final int HILOS = 8;
    private static final int PROPUESTAS = 10_000;
    private static final long MAYOR = 8L * PROPUESTAS + (HILOS - 1);
    private static final int REPETICIONES = Integer.getInteger("estres.repeticiones", 200);

    /** Lo único que la receta necesita de cada versión. */
    interface Incumbente {
        void proponer(long valor);

        long valor();

        List<Integer> seleccion();
    }

    @Test
    @Timeout(60)
    @EnabledIfSystemProperty(named = "estres.original", matches = "true")
    void claseOriginal() throws InterruptedException {
        estresar(() -> {
            IncumbenteOriginal original = new IncumbenteOriginal();
            return new Incumbente() {
                public void proponer(long v) { original.proponer(v, List.of((int) v)); }
                public long valor() { return original.valor(); }
                public List<Integer> seleccion() { return original.seleccion(); }
            };
        });
    }

    @Test
    @Timeout(60)
    void incumbenteCompartidoSinCandados() throws InterruptedException {
        estresar(() -> {
            IncumbenteCompartido incumbente = new IncumbenteCompartido(new Solucion(List.of(), 0, 0));
            return new Incumbente() {
                public void proponer(long v) { incumbente.proponer(new Solucion(List.of((int) v), v, 0)); }
                public long valor() { return incumbente.valor(); }
                public List<Integer> seleccion() { return incumbente.actual().seleccionados(); }
            };
        });
    }

    @Test
    @Timeout(60)
    void incumbenteSincronizado() throws InterruptedException {
        estresar(() -> {
            IncumbenteSincronizado incumbente = new IncumbenteSincronizado(new Solucion(List.of(), 0, 0));
            return new Incumbente() {
                public void proponer(long v) { incumbente.proponer(new Solucion(List.of((int) v), v, 0)); }
                public long valor() { return incumbente.valor(); }
                public List<Integer> seleccion() { return incumbente.actual().seleccionados(); }
            };
        });
    }

    private static void estresar(Supplier<Incumbente> nuevo) throws InterruptedException {
        for (int repeticion = 1; repeticion <= REPETICIONES; repeticion++) {
            Incumbente incumbente = nuevo.get();
            CountDownLatch listos = new CountDownLatch(HILOS);
            CountDownLatch salida = new CountDownLatch(1);
            List<Thread> hilos = new ArrayList<>();
            for (int h = 0; h < HILOS; h++) {
                int hilo = h;
                Thread t = new Thread(() -> {
                    listos.countDown();
                    try {
                        salida.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    for (int k = 1; k <= PROPUESTAS; k++) {
                        incumbente.proponer(8L * k + hilo);
                    }
                });
                t.start();
                hilos.add(t);
            }
            listos.await();
            salida.countDown();
            for (Thread t : hilos) {
                t.join();
            }

            if (incumbente.valor() != MAYOR) {
                fail("repetición " + repeticion + " de " + REPETICIONES + ": el valor final es "
                        + incumbente.valor() + " y debía ser " + MAYOR + " (se perdió una actualización)");
            }
            if (!incumbente.seleccion().equals(List.of((int) MAYOR))) {
                fail("repetición " + repeticion + " de " + REPETICIONES + ": la selección final es "
                        + incumbente.seleccion() + " y no corresponde al valor " + incumbente.valor());
            }
        }
    }
}
