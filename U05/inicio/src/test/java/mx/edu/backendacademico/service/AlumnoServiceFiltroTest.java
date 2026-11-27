package mx.edu.backendacademico.service;

import static org.assertj.core.api.Assertions.assertThat;

import mx.edu.backendacademico.controller.AlumnoController;
import mx.edu.backendacademico.domain.Alumno;
import mx.edu.backendacademico.domain.EstatusAlumno;
import mx.edu.backendacademico.dto.AlumnoResponse;
import mx.edu.backendacademico.repository.AlumnoRepositoryEnMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AlumnoServiceFiltroTest {
    private AlumnoRepositoryEnMemoria repositorio;
    private AlumnoService service;

    @BeforeEach
    void preparar() {
        repositorio = new AlumnoRepositoryEnMemoria();
        service = new AlumnoService(repositorio);
        service.crear("A001", "Ada Lovelace", "ada@universidad.mx");
        service.crear("A002", "Alan Turing", "alan@universidad.mx");
        // La API no permite dar de baja, así que se siembra BAJA directo en el repositorio.
        repositorio.guardar(new Alumno(null, "A003", "Grace Hopper", "grace@universidad.mx", EstatusAlumno.BAJA));
    }

    @Test
    void sinFiltroConservaElContratoYDevuelveTodos() {
        assertThat(service.listar(null)).extracting(Alumno::matricula)
                .containsExactly("A001", "A002", "A003");
        assertThat(service.listar()).hasSize(3);
    }

    @Test
    void filtroActivoDevuelveSoloActivos() {
        assertThat(service.listar(EstatusAlumno.ACTIVO)).extracting(Alumno::matricula)
                .containsExactly("A001", "A002");
    }

    @Test
    void filtroBajaDevuelveSoloBajas() {
        assertThat(service.listar(EstatusAlumno.BAJA)).extracting(Alumno::matricula)
                .containsExactly("A003");
    }

    @Test
    void consultarNoModificaElRepositorio() {
        var antes = repositorio.buscarTodos();

        service.listar(null);
        service.listar(EstatusAlumno.ACTIVO);
        service.listar(EstatusAlumno.BAJA);

        assertThat(repositorio.buscarTodos()).isEqualTo(antes).hasSize(3);
    }

    @Test
    void filtroSinCoincidenciasDevuelveListaVacia() {
        var vacio = new AlumnoService(new AlumnoRepositoryEnMemoria());
        assertThat(vacio.listar(EstatusAlumno.BAJA)).isEmpty();
    }

    @Test
    void controladorPublicaDtoFiltrado() {
        var controlador = new AlumnoController(service);

        assertThat(controlador.listar(null)).hasSize(3);
        assertThat(controlador.listar(EstatusAlumno.ACTIVO)).hasSize(2);
        assertThat(controlador.listar(EstatusAlumno.BAJA))
                .extracting(AlumnoResponse::estatus)
                .containsExactly(EstatusAlumno.BAJA);
    }
}