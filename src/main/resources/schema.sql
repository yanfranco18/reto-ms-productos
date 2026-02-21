CREATE TABLE producto (
    producto_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    descripcion VARCHAR(255),
    cantidad INT,
    precio DOUBLE,
    fecha_ingreso TIMESTAMP
);