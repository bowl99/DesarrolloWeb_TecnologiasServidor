CREATE TABLE IF NOT EXISTS clave_idempotencia_alumnos (
                                                          id BIGSERIAL PRIMARY KEY,
                                                          solicitante VARCHAR(120) NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL,
    request_hash VARCHAR(64) NOT NULL,
    alumno_id BIGINT,
    status_code INTEGER NOT NULL,
    response_body TEXT NOT NULL,
    creado_en TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT uk_idempotencia_solicitante_clave UNIQUE (solicitante, idempotency_key)
    );