-- EC-02: modelo de datos inicial de EnvaControl (Sprint 2)
-- Cubre HU-01 (productos y presentaciones), HU-02 (clientes), HU-03/HU-04 (precios e historial)
-- y HU-05/HU-06 (movimientos de stock). El stock se guarda siempre en UNIDADES.

CREATE TABLE producto (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    codigo          VARCHAR(20)  NOT NULL,
    tipo            VARCHAR(10)  NOT NULL,              -- BOTELLA | TAPA
    capacidad_ml    INT          NULL,                  -- solo botellas
    material        VARCHAR(40)  NOT NULL,
    color_tapa      VARCHAR(30)  NULL,                  -- solo tapas
    stock_minimo    BIGINT       NOT NULL DEFAULT 0,    -- HU-07
    stock_unidades  BIGINT       NOT NULL DEFAULT 0,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_producto_codigo UNIQUE (codigo),
    CONSTRAINT ck_producto_stock CHECK (stock_unidades >= 0),
    CONSTRAINT ck_producto_minimo CHECK (stock_minimo >= 0)
);

CREATE TABLE presentacion (
    id                    BIGINT      NOT NULL AUTO_INCREMENT,
    producto_id           BIGINT      NOT NULL,
    tipo                  VARCHAR(10) NOT NULL,          -- UNIDAD | PAQUETE | MILLAR
    equivalencia_unidades INT         NOT NULL,          -- HU-01 CA3: entero > 0
    PRIMARY KEY (id),
    CONSTRAINT fk_presentacion_producto FOREIGN KEY (producto_id) REFERENCES producto (id),
    CONSTRAINT uq_presentacion UNIQUE (producto_id, tipo),
    CONSTRAINT ck_presentacion_equiv CHECK (equivalencia_unidades > 0)
);

CREATE TABLE cliente (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    tipo_documento    VARCHAR(3)   NOT NULL,             -- RUC | DNI
    numero_documento  VARCHAR(11)  NOT NULL,
    nombre            VARCHAR(150) NOT NULL,
    telefono          VARCHAR(20)  NOT NULL,
    direccion         VARCHAR(200) NULL,
    activo            BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_cliente_documento UNIQUE (numero_documento)
);

CREATE TABLE precio_cliente (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    cliente_id      BIGINT        NOT NULL,
    presentacion_id BIGINT        NOT NULL,
    precio          DECIMAL(10,2) NOT NULL,
    vigente_desde   DATE          NOT NULL,
    vigente_hasta   DATE          NULL,                  -- NULL = precio vigente; con fecha = historico (HU-03 CA2)
    creado_en       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_precio_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT fk_precio_presentacion FOREIGN KEY (presentacion_id) REFERENCES presentacion (id),
    CONSTRAINT ck_precio_positivo CHECK (precio > 0),
    INDEX ix_precio_vigente (cliente_id, presentacion_id, vigente_hasta)
);

CREATE TABLE movimiento_stock (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    producto_id      BIGINT       NOT NULL,
    presentacion_id  BIGINT       NOT NULL,
    tipo             VARCHAR(10)  NOT NULL,              -- INGRESO | SALIDA
    cantidad         INT          NOT NULL,              -- en la presentacion elegida
    unidades         BIGINT       NOT NULL,              -- cantidad x equivalencia
    stock_resultante BIGINT       NOT NULL,
    fecha_hora       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacion      VARCHAR(200) NULL,
    usuario          VARCHAR(60)  NULL,                  -- se completa con HU-08 (inicio de sesion)
    PRIMARY KEY (id),
    CONSTRAINT fk_mov_producto FOREIGN KEY (producto_id) REFERENCES producto (id),
    CONSTRAINT fk_mov_presentacion FOREIGN KEY (presentacion_id) REFERENCES presentacion (id),
    CONSTRAINT ck_mov_cantidad CHECK (cantidad > 0),
    INDEX ix_mov_producto_fecha (producto_id, fecha_hora)
);
