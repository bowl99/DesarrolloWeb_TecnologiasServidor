package mx.edu.backendacademico.repository;

import mx.edu.backendacademico.domain.ClaveIdempotenciaAlumno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClaveIdempotenciaAlumnoRepository extends JpaRepository<ClaveIdempotenciaAlumno, Long> {

    Optional<ClaveIdempotenciaAlumno> findBySolicitanteAndIdempotencyKey(
            String solicitante,
            String idempotencyKey
    );
}