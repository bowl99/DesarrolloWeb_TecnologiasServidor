package mx.edu.backendacademico.service;

import mx.edu.backendacademico.repository.ClaveIdempotenciaAlumnoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class IdempotenciaAlumnoTest {

    @Autowired
    private CreacionAlumnoIdempotenteService servicio;

    @Autowired
    private ClaveIdempotenciaAlumnoRepository claveRepository;

    @BeforeEach
    void limpiarEstadoPrueba() {
        claveRepository.deleteAll();
    }

    @Test
    void dosSolicitudesSimultaneasConLaMismaClaveNoDuplicanElAlumno() throws Exception {
        String clave = "idem-simultanea-001";
        String solicitante = "docente";
        String matricula = "A001";
        String nombre = "Ada Lovelace";
        String correo = "ada@u.mx";

        int hilos = 2;
        CountDownLatch inicioListo = new CountDownLatch(hilos);
        CountDownLatch disparador = new CountDownLatch(1);

        Callable<CreacionAlumnoIdempotenteService.ResultadoCreacion> tarea = () -> {
            inicioListo.countDown();
            assertTrue(disparador.await(5, TimeUnit.SECONDS));
            return servicio.crearAlumno(clave, solicitante, matricula, nombre, correo);
        };

        Future<CreacionAlumnoIdempotenteService.ResultadoCreacion> f1;
        Future<CreacionAlumnoIdempotenteService.ResultadoCreacion> f2;
        try (ExecutorService executor = Executors.newFixedThreadPool(hilos)) {
            f1 = executor.submit(tarea);
            f2 = executor.submit(tarea);

            assertTrue(inicioListo.await(5, TimeUnit.SECONDS));
            disparador.countDown();

            var r1 = f1.get(5, TimeUnit.SECONDS);
            var r2 = f2.get(5, TimeUnit.SECONDS);

            assertEquals(r1.alumnoId(), r2.alumnoId());
            assertEquals(r1.responseBody(), r2.responseBody());
        }

        assertEquals(1, claveRepository.count());
    }

    @Test
    void mismaClaveConDistintoContenidoDebeRechazarse() {
        String clave = "idem-conflicto-002";
        String solicitante = "docente";

        var original = servicio.crearAlumno(
                clave, solicitante, "A002", "Grace Hopper", "grace@u.mx"
        );
        assertNotNull(original.alumnoId());

        assertThrows(ResponseStatusException.class, () ->
                servicio.crearAlumno(clave, solicitante, "A002", "Grace Hopper", "otro.correo@u.mx")
        );

        assertEquals(1, claveRepository.count());
    }
}