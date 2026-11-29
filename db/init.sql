-- Se ejecuta solo la primera vez que arranca el contenedor de PostgreSQL
-- (cuando el volumen pgdata está vacío). Crea una base por microservicio.
CREATE DATABASE usuarios_db;
CREATE DATABASE libros_db;
