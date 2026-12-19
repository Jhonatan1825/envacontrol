-- USUARIOS DE PRUEBA (perfil dev). No usar en producción.
-- Claves (BCrypt): admin / admin123 · ventas / ventas123 · almacen / almacen123

INSERT INTO usuario (username, clave_hash, nombre, rol) VALUES
    ('admin',   '$2a$10$02gJHWzd4o9pwyN2EGEI.ulA0LK5Q2eytPrOHRFR67.g7vq2xFTAS', 'Administrador de prueba', 'ADMINISTRADOR'),
    ('ventas',  '$2a$10$uG5h0QYiUdupQE.nDW.mSOsqgz7CcBZm/vd8fhdTUmRxNAxY5/CBG', 'Usuario de Ventas',      'VENTAS'),
    ('almacen', '$2a$10$jODnoACZr8t6pFHvwBPRYeH9J9C3Y/RBuGIzK3Eaw4xswfyGc.Qh6', 'Usuario de Almacén',     'ALMACEN');
