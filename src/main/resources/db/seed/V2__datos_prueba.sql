-- DATOS DE PRUEBA (perfil dev). No son datos reales de Envaplas.
-- Productos con id explícito para que el código coincida con el formato BOT-0001 / TAP-0003.

INSERT INTO producto (id, codigo, tipo, capacidad_ml, material, color_tapa) VALUES
    (1, 'BOT-0001', 'BOTELLA',  450, 'PET', NULL),
    (2, 'BOT-0002', 'BOTELLA',  500, 'PET', NULL),
    (3, 'BOT-0003', 'BOTELLA',  620, 'PET', NULL),
    (4, 'BOT-0004', 'BOTELLA',  800, 'PET', NULL),
    (5, 'BOT-0005', 'BOTELLA',  900, 'PET', NULL),
    (6, 'BOT-0006', 'BOTELLA', 1000, 'PET', NULL),
    (7, 'TAP-0001', 'TAPA',    NULL, 'Polipropileno', 'Rojo'),
    (8, 'TAP-0002', 'TAPA',    NULL, 'Polipropileno', 'Azul');

INSERT INTO presentacion (producto_id, tipo, equivalencia_unidades) VALUES
    -- Botellas 450, 500, 620 ml -> PAQUETE de 250 unidades
    (1, 'UNIDAD', 1), (1, 'PAQUETE', 250), (1, 'MILLAR', 1000),
    (2, 'UNIDAD', 1), (2, 'PAQUETE', 250), (2, 'MILLAR', 1000),
    (3, 'UNIDAD', 1), (3, 'PAQUETE', 250), (3, 'MILLAR', 1000),
    -- Botellas 800, 900, 1000 ml -> PAQUETE de 200 unidades
    (4, 'UNIDAD', 1), (4, 'PAQUETE', 200), (4, 'MILLAR', 1000),
    (5, 'UNIDAD', 1), (5, 'PAQUETE', 200), (5, 'MILLAR', 1000),
    (6, 'UNIDAD', 1), (6, 'PAQUETE', 200), (6, 'MILLAR', 1000),
    -- Tapas
    (7, 'UNIDAD', 1), (7, 'PAQUETE', 100), (7, 'MILLAR', 1000),
    (8, 'UNIDAD', 1), (8, 'PAQUETE', 100), (8, 'MILLAR', 1000);

INSERT INTO cliente (tipo_documento, numero_documento, nombre, telefono, direccion) VALUES
    ('RUC', '20000000001', 'Distribuidora Ejemplo S.A.C.', '999111222', 'Av. Ejemplo 123, Arequipa'),
    ('RUC', '20000000002', 'Bodega Modelo E.I.R.L.',       '999333444', 'Calle Modelo 45, Arequipa'),
    ('DNI', '12345678',    'Cliente de Prueba',            '999555666', NULL);
