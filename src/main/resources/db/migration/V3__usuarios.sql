-- HU-08: usuarios del sistema con rol (ADMINISTRADOR | VENTAS | ALMACEN).
-- La clave se guarda siempre como hash BCrypt, nunca en texto plano.

CREATE TABLE usuario (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(40)  NOT NULL,
    clave_hash  VARCHAR(100) NOT NULL,
    nombre      VARCHAR(100) NOT NULL,
    rol         VARCHAR(15)  NOT NULL,              -- ADMINISTRADOR | VENTAS | ALMACEN
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_usuario_username UNIQUE (username)
);
