package mx.edu.backendacademico.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class AlumnoTest {
    @Test void bajaConservaIdentidadSinModificarElOriginal() {
        var alumno = new Alumno(1L, " a001 ", "Ada", "ada@u.mx", EstatusAlumno.ACTIVO);
        var baja = alumno.darDeBaja();
        // Comprueba tanto el resultado como la ausencia de efectos laterales.
        assertEquals("A001", baja.matricula());
        assertEquals(alumno.id(), baja.id());
        assertEquals(EstatusAlumno.BAJA, baja.estatus());
        assertEquals(EstatusAlumno.ACTIVO, alumno.estatus());
    }

    @Test void rechazaMatriculaVacia() {
        assertThrows(IllegalArgumentException.class, () ->
                new Alumno(null, " ", "Ada", "ada@u.mx", EstatusAlumno.ACTIVO));
    }

    @Test void materiaRechazaCreditosNoPositivos() {
        assertThrows(IllegalArgumentException.class, () -> new Materia(null, "M1", "Análisis", 0));
    }

    // Reto final: prueba que demuestra la transición BAJA -> ACTIVO conservando el original
    @Test void reactivarTransicionDeBajaAActivo() {
        var alumno = new Alumno(1L, "A001", "Ada", "ada@u.mx", EstatusAlumno.ACTIVO);
        var baja = alumno.darDeBaja();
        var reactivado = baja.reactivar();

        assertEquals(EstatusAlumno.ACTIVO, reactivado.estatus());
        assertEquals(EstatusAlumno.BAJA, baja.estatus());
        assertEquals(EstatusAlumno.ACTIVO, alumno.estatus());
    }

    // Reto final: compara dos valores con el mismo id y distinto correo
    @Test void compararValoresMismoIdDistintoCorreo() {
        var alumno1 = new Alumno(1L, "A001", "Ada", "ada@u.mx", EstatusAlumno.ACTIVO);
        var alumno2 = new Alumno(1L, "A001", "Ada", "nuevo_correo@u.mx", EstatusAlumno.ACTIVO);

        // La igualdad de records (equals) compara todos los campos, por lo que son estructuralmente diferentes.
        assertNotEquals(alumno1, alumno2);

        // Sin embargo, comparten la misma identidad académica basada en el id.
        assertEquals(alumno1.id(), alumno2.id());
    }
}