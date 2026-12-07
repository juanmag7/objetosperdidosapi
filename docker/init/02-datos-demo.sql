INSERT INTO public.usuarios
(nombre, correo, codigo_institucional, rol, activo, fecha_creacion)
VALUES
('Comunidad Docker', 'comunidad.docker@example.com', 'DOCKER001', 'COMUNIDAD', true, CURRENT_TIMESTAMP),
('Seguridad Docker', 'seguridad.docker@example.com', 'DOCKER002', 'SEGURIDAD', true, CURRENT_TIMESTAMP)
ON CONFLICT (correo) DO NOTHING;

INSERT INTO public.hallazgos
(registrado_por_id, titulo, categoria, descripcion_publica,
 lugar_hallazgo, fecha_hallazgo, estado, fecha_creacion, fecha_actualizacion)
SELECT id, 'Mochila Docker', 'Accesorios',
       'Mochila encontrada para pruebas de Docker',
       'Biblioteca', CURRENT_TIMESTAMP, 'PUBLICADO',
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM public.usuarios
WHERE correo = 'seguridad.docker@example.com';

INSERT INTO public.detalles_verificacion
(hallazgo_id, descripcion_verificacion_privada, fecha_actualizacion)
SELECT id, 'La mochila tiene un llavero azul', CURRENT_TIMESTAMP
FROM public.hallazgos
WHERE titulo = 'Mochila Docker';
