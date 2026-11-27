package mx.edu.backendacademico.service;

import mx.edu.backendacademico.domain.ClaveIdempotenciaAlumno;
import mx.edu.backendacademico.repository.ClaveIdempotenciaAlumnoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CreacionAlumnoIdempotenteService {

    private final ClaveIdempotenciaAlumnoRepository claveRepository;
    private final AtomicLong secuenciaLocalRespaldo = new AtomicLong(1);

    public CreacionAlumnoIdempotenteService(ClaveIdempotenciaAlumnoRepository claveRepository) {
        this.claveRepository = claveRepository;
    }

    public record ResultadoCreacion(Long alumnoId, int statusCode, String responseBody) {
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ResultadoCreacion crearAlumno(
            String idempotencyKey,
            String solicitante,
            String matricula,
            String nombre,
            String correo
    ) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta la clave de idempotencia");
        }

        String hashActual = calcularHuellaContenido(matricula, nombre, correo);

        Optional<ClaveIdempotenciaAlumno> existente =
                claveRepository.findBySolicitanteAndIdempotencyKey(solicitante, idempotencyKey);

        if (existente.isPresent()) {
            return resolverExistente(existente.get(), hashActual);
        }

        // Si ya tienes tu entidad Alumno y AlumnoRepository, guárdalo aquí y toma su id real:
        // Alumno guardado = alumnoRepository.save(new Alumno(matricula, nombre, correo));
        // Long alumnoId = guardado.getId();
        Long alumnoId = secuenciaLocalRespaldo.getAndIncrement();

        String cuerpoJson = """
                {"id":%d,"matricula":"%s","nombre":"%s","correo":"%s"}
                """.formatted(alumnoId, escaparJson(matricula), escaparJson(nombre), escaparJson(correo)).trim();

        ClaveIdempotenciaAlumno nuevoRegistro = new ClaveIdempotenciaAlumno(
                solicitante,
                idempotencyKey,
                hashActual,
                alumnoId,
                HttpStatus.CREATED.value(),
                cuerpoJson,
                OffsetDateTime.now()
        );

        try {
            ClaveIdempotenciaAlumno persistido = claveRepository.saveAndFlush(nuevoRegistro);
            return new ResultadoCreacion(
                    persistido.getAlumnoId(),
                    persistido.getStatusCode(),
                    persistido.getResponseBody()
            );
        } catch (DataIntegrityViolationException ex) {
            // Dos solicitudes simultáneas compitieron por la restricción UNIQUE:
            // la perdedora lee el registro ya insertado en BD y evalúa huella/repetición.
            ClaveIdempotenciaAlumno ganador = claveRepository
                    .findBySolicitanteAndIdempotencyKey(solicitante, idempotencyKey)
                    .orElseThrow(() -> ex);
            return resolverExistente(ganador, hashActual);
        }
    }

    private ResultadoCreacion resolverExistente(ClaveIdempotenciaAlumno registro, String hashActual) {
        if (!registro.getRequestHash().equals(hashActual)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La clave de idempotencia ya fue utilizada con un contenido distinto"
            );
        }
        return new ResultadoCreacion(
                registro.getAlumnoId(),
                registro.getStatusCode(),
                registro.getResponseBody()
        );
    }

    public static String calcularHuellaContenido(String matricula, String nombre, String correo) {
        String canonico = "matricula=" + normalizar(matricula)
                + "|nombre=" + normalizar(nombre)
                + "|correo=" + normalizar(correo);
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(canonico.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        }
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private static String escaparJson(String valor) {
        return valor == null ? "" : valor.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public long contarRegistrosIdempotencia() {
        return claveRepository.count();
    }
}