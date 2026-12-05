-- Tabla de usuarios. La contraseña nunca se guarda: solo su hash PBKDF2 y la sal.
CREATE TABLE usuarios (
    id                       BIGINT       NOT NULL AUTO_INCREMENT,
    nombre                   VARCHAR(60)  NOT NULL,
    correo                   VARCHAR(80)  NOT NULL,
    rol                      VARCHAR(20)  NOT NULL,
    hash_contrasena          VARCHAR(100) NOT NULL,
    sal                      VARCHAR(40)  NOT NULL,
    codigo_recuperacion      VARCHAR(6),
    vencimiento_recuperacion DATETIME,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_correo UNIQUE (correo)
);
