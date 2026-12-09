-- Script de apoyo para pruebas del módulo JDBC SIGL-SS (PostgreSQL)

CREATE TABLE IF NOT EXISTS producto (
    producto_id SERIAL PRIMARY KEY,
    codigo_interno VARCHAR(40) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    unidad_medida VARCHAR(30) NOT NULL,
    requiere_registro_sanitario BOOLEAN NOT NULL DEFAULT TRUE,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
);

CREATE TABLE IF NOT EXISTS lote (
    lote_id SERIAL PRIMARY KEY,
    producto_id INT NOT NULL REFERENCES producto(producto_id),
    numero_lote VARCHAR(50) NOT NULL,
    fecha_fabricacion DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT uq_lote_producto_numero UNIQUE (producto_id, numero_lote),
    CONSTRAINT chk_lote_fechas CHECK (fecha_vencimiento >= fecha_fabricacion)
);

CREATE TABLE IF NOT EXISTS existencia (
    bodega_id INT NOT NULL,
    lote_id INT NOT NULL REFERENCES lote(lote_id),
    cantidad INT NOT NULL DEFAULT 0,
    CONSTRAINT pk_existencia PRIMARY KEY (bodega_id, lote_id),
    CONSTRAINT chk_existencia_no_negativa CHECK (cantidad >= 0)
);

-- Datos de referencia para pruebas iniciales
INSERT INTO producto (codigo_interno, nombre, unidad_medida, requiere_registro_sanitario, estado)
VALUES
    ('SIGL-PROD-101', 'Jeringa estéril descartable 5 mL', 'UNIDAD', TRUE, 'ACTIVO'),
    ('SIGL-PROD-102', 'Gasa quirúrgica estéril paquete', 'PAQUETE', TRUE, 'ACTIVO')
ON CONFLICT (codigo_interno) DO NOTHING;

INSERT INTO lote (producto_id, numero_lote, fecha_fabricacion, fecha_vencimiento, estado)
SELECT producto_id, 'LOTE-FEFO-01', CURRENT_DATE - INTERVAL '30 days', CURRENT_DATE + INTERVAL '90 days', 'ACTIVO'
FROM producto
WHERE codigo_interno = 'SIGL-PROD-101'
ON CONFLICT (producto_id, numero_lote) DO NOTHING;

INSERT INTO existencia (bodega_id, lote_id, cantidad)
SELECT 1, l.lote_id, 120
FROM lote l
JOIN producto p ON p.producto_id = l.producto_id
WHERE p.codigo_interno = 'SIGL-PROD-101' AND l.numero_lote = 'LOTE-FEFO-01'
ON CONFLICT (bodega_id, lote_id) DO NOTHING;

-- Consulta de verificación con criterio FEFO y existencia por bodega
SELECT
    p.codigo_interno,
    p.nombre,
    l.numero_lote,
    l.fecha_vencimiento,
    l.estado AS estado_lote,
    e.bodega_id,
    e.cantidad
FROM existencia e
JOIN lote l ON l.lote_id = e.lote_id
JOIN producto p ON p.producto_id = l.producto_id
WHERE l.estado = 'ACTIVO'
  AND l.fecha_vencimiento >= CURRENT_DATE
ORDER BY l.fecha_vencimiento ASC, p.codigo_interno ASC;