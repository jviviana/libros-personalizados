-- Datos iniciales de libros_db. ON CONFLICT evita duplicados cuando el contenedor se reinicia.

INSERT INTO estilos_ilustracion (id, nombre, descripcion) VALUES
  (1, 'Acuarela', 'Colores suaves y bordes difusos'),
  (2, 'Caricatura', 'Trazos gruesos y colores vivos'),
  (3, 'Lápiz', 'Dibujo en blanco y negro')
ON CONFLICT (id) DO NOTHING;

INSERT INTO plantillas (id, nombre, genero, descripcion) VALUES
  (1, 'Aventura del héroe', 'Aventura', 'El protagonista enfrenta un reto y regresa cambiado'),
  (2, 'Cuento con moraleja', 'Infantil', 'Historia corta que termina con un aprendizaje')
ON CONFLICT (id) DO NOTHING;

INSERT INTO secciones_plantilla (id, plantilla_id, orden, titulo, guia) VALUES
  (1, 1, 1, 'El comienzo', '{protagonista} vivía tranquilo hasta que apareció algo inesperado sobre {tema}.'),
  (2, 1, 2, 'La llamada', 'Con un tono {tono}, {protagonista} decide enfrentar lo que ocurre con {tema}.'),
  (3, 1, 3, 'El camino', '{protagonista} conoce aliados y supera las primeras pruebas.'),
  (4, 1, 4, 'El gran reto', 'Llega el momento más difícil de la historia de {protagonista}.'),
  (5, 1, 5, 'La solución', '{protagonista} usa lo aprendido para resolver el reto sobre {tema}.'),
  (6, 1, 6, 'El regreso', '{protagonista} vuelve a casa y cuenta lo que aprendió.'),
  (7, 2, 1, 'Había una vez', 'Había una vez {protagonista}, que pensaba mucho en {tema}.'),
  (8, 2, 2, 'El problema', 'Un día, {protagonista} cometió un error relacionado con {tema}.'),
  (9, 2, 3, 'La consecuencia', 'En un tono {tono}, {protagonista} descubre lo que causó su error.'),
  (10, 2, 4, 'La moraleja', '{protagonista} aprende la lección y la comparte con sus amigos.')
ON CONFLICT (id) DO NOTHING;

-- Ajusta las secuencias para que los nuevos registros no choquen con los ids de arriba
SELECT setval(pg_get_serial_sequence('plantillas', 'id'), (SELECT MAX(id) FROM plantillas));
SELECT setval(pg_get_serial_sequence('estilos_ilustracion', 'id'), (SELECT MAX(id) FROM estilos_ilustracion));
SELECT setval(pg_get_serial_sequence('secciones_plantilla', 'id'), (SELECT MAX(id) FROM secciones_plantilla));
