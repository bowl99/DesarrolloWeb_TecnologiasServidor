package mx.edu.backendacademico.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "clave_idempotencia_alumnos",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_idempotencia_solicitante_clave",
                columnNames = {"solicitante", "idempotency_key"}
        )
)
public class ClaveIdempotenciaAlumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String solicitante;

    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "alumno_id")
    private Long alumnoId;

    @Column(name = "status_code", nullable = false)
    private int statusCode;

    @Column(name = "response_body", nullable = false, columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "creado_en", nullable = false)
    private OffsetDateTime creadoEn;

    protected ClaveIdempotenciaAlumno() {
    }

    public ClaveIdempotenciaAlumno(
            String solicitante,
            String idempotencyKey,
            String requestHash,
            Long alumnoId,
            int statusCode,
            String responseBody,
            OffsetDateTime creadoEn
    ) {
        this.solicitante = solicitante;
        this.idempotencyKey = idempotencyKey;
        this.requestHash = requestHash;
        this.alumnoId = alumnoId;
        this.statusCode = statusCode;
        this.responseBody = responseBody;
        this.creadoEn = creadoEn;
    }

    public Long getId() {
        return id;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public Long getAlumnoId() {
        return alumnoId;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}