-- Agrega una restricción para asegurar que el nombre no esté vacío
ALTER TABLE alumnos
    ADD CONSTRAINT ck_nombre_no_vacio CHECK (LENGTH(TRIM(nombre)) > 0);