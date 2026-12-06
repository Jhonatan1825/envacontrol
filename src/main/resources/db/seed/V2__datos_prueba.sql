-- DATOS DE PRUEBA (perfil dev). No son datos reales de Envaplas.
-- Productos con id explícito para que el código coincida con el formato BOT-0001 / TAP-0003.

INSERT INTO producto (id, codigo, tipo, capacidad_ml, material, color_tapa) VALUES
    (1, 'BOT-0001', 'BOTELLA',  500, 'PET', NULL),
    (2, 'BOT-0002', 'BOTELLA', 1000, 'PET', NULL),
    (3, 'TAP-0003', 'TAPA',    NULL, 'Polipropileno', 'Rojo'),
    (4, 'TAP-0004', 'TAPA',    NULL, 'Polipropileno', 'Azul');

INSERT INTO presentacion (producto_id, tipo, equivalencia_unidades) VALUES
    (1, 'UNIDAD', 1), (1, 'PAQUETE',  50), (1, 'MILLAR', 1000),
    (2, 'UNIDAD', 1), (2, 'PAQUETE',  25), (2, 'MILLAR', 1000),
    (3, 'UNIDAD', 1), (3, 'PAQUETE', 100), (3, 'MILLAR', 1000),
    (4, 'UNIDAD', 1), (4, 'PAQUETE', 100), (4, 'MILLAR', 1000);

INSERT INTO cliente (tipo_documento, numero_documento, nombre, telefono, direccion) VALUES
    ('RUC', '20000000001', 'Distribuidora Ejemplo S.A.C.', '999111222', 'Av. Ejemplo 123, Arequipa'),
    ('RUC', '20000000002', 'Bodega Modelo E.I.R.L.',       '999333444', 'Calle Modelo 45, Arequipa'),
    ('DNI', '12345678',    'Cliente de Prueba',            '999555666', NULL);
