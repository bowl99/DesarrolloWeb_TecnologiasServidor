package mx.edu.backendacademico.concurrencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import mx.edu.backendacademico.domain.Alumno;
import mx.edu.backendacademico.domain.EstatusAlumno;
import mx.edu.backendacademico.exception.MatriculaDuplicadaException;
import mx.edu.backendacademico.repository.AlumnoRepositoryEnMemoria;

class ConcurrenciaTest {

    @Test
    void matriculaDuplicada() throws Exception {
        var repository = new AlumnoRepositoryEnMemoria();
        var listos = new CountDownLatch(2);      // ambos hilos llegaron a la salida
        var salida = new CountDownLatch(1);      // señal de arranque
        var terminados = new CountDownLatch(2);  // ambos hilos terminaron
        var registros = new AtomicInteger();
        var conflictos = new AtomicInteger();

        Runnable tarea = () -> {
            try {
                listos.countDown();
                salida.await();
                repository.guardar(new Alumno(null, "A001", "Ana", "ana@mail.com",
                        EstatusAlumno.ACTIVO));
                registros.incrementAndGet();
            } catch (MatriculaDuplicadaException e) {
                conflictos.incrementAndGet();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                terminados.countDown();
            }
        };

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            pool.submit(tarea);
            pool.submit(tarea);
            assertTrue(listos.await(5, TimeUnit.SECONDS));
            salida.countDown();
            assertTrue(terminados.await(5, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }

        System.out.println("Registros: " + registros.get() + ", Conflictos: " + conflictos.get());
        assertEquals(1, registros.get());
        assertEquals(1, conflictos.get());

    }
}