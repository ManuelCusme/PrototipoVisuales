CREATE DATABASE IF NOT EXISTS sistemaEmpleados
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sistemaEmpleados;

CREATE TABLE usuario (
    usuId     INT          NOT NULL AUTO_INCREMENT,
    usuCedula VARCHAR(10)  NOT NULL,
    usuClave  VARCHAR(64)  NOT NULL,
    usuRol    ENUM('ADMINISTRADOR','EMPLEADO') NOT NULL,
    usuActivo TINYINT(1)   NOT NULL DEFAULT 1,
    CONSTRAINT pk_usuario   PRIMARY KEY (usuId),
    CONSTRAINT uk_usuCedula UNIQUE      (usuCedula)
);

CREATE TABLE empleado (
    empId       INT          NOT NULL AUTO_INCREMENT,
    empCedula   VARCHAR(10)  NOT NULL,
    empNombre   VARCHAR(100) NOT NULL,
    empApellido VARCHAR(100) NOT NULL,
    empTipo     ENUM('COMPLETO','PARCIAL') NOT NULL,
    empFecha    DATE         NOT NULL,
    empActivo   TINYINT(1)   NOT NULL DEFAULT 1,
    CONSTRAINT pk_empleado  PRIMARY KEY (empId),
    CONSTRAINT uk_empCedula UNIQUE      (empCedula)
);

CREATE TABLE empleadoCompleto (
    empId    INT          NOT NULL,
    ecSueldo DECIMAL(8,2) NOT NULL DEFAULT 1500.00,
    CONSTRAINT pk_empCompleto PRIMARY KEY (empId),
    CONSTRAINT fk_ecEmpId     FOREIGN KEY (empId) REFERENCES empleado(empId)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE empleadoParcial (
    empId       INT          NOT NULL,
    epValorHora DECIMAL(8,2) NOT NULL DEFAULT 5.00,
    CONSTRAINT pk_empParcial PRIMARY KEY (empId),
    CONSTRAINT fk_epEmpId    FOREIGN KEY (empId) REFERENCES empleado(empId)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE asistencia (
    asiId          INT      NOT NULL AUTO_INCREMENT,
    asiIdEmp       INT      NOT NULL,
    asiFecha       DATE     NOT NULL,
    asiHoraEntrada TIME     DEFAULT NULL,
    asiHoraSalida  TIME     DEFAULT NULL,
    asiMinAtraso   SMALLINT NOT NULL DEFAULT 0,
    asiMinSalida   SMALLINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_asistencia PRIMARY KEY (asiId),
    CONSTRAINT uk_empFecha   UNIQUE      (asiIdEmp, asiFecha),
    CONSTRAINT fk_asiIdEmp   FOREIGN KEY (asiIdEmp) REFERENCES empleado(empId)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE descuento (
    desId       INT           NOT NULL AUTO_INCREMENT,
    desIdAsi    INT           NOT NULL,
    desMonto    DECIMAL(8,2)  NOT NULL,
    desConcepto ENUM('ATRASO','SALIDA_ANTICIPADA') NOT NULL,
    CONSTRAINT pk_descuento PRIMARY KEY (desId),
    CONSTRAINT fk_desIdAsi  FOREIGN KEY (desIdAsi) REFERENCES asistencia(asiId)
        ON DELETE CASCADE ON UPDATE CASCADE
);

INSERT INTO usuario (usuCedula, usuClave, usuRol) VALUES
('0000000001', SHA2('admin123', 256), 'ADMINISTRADOR'),
('1712345678', SHA2('emp123',   256), 'EMPLEADO');

INSERT INTO empleado (empCedula, empNombre, empApellido, empTipo, empFecha) VALUES
('1712345678', 'Juan',  'Perez', 'COMPLETO', '2024-01-15'),
('1798765432', 'Maria', 'Lopez', 'PARCIAL',  '2024-03-01');

INSERT INTO empleadoCompleto (empId, ecSueldo)    VALUES (1, 1500.00);
INSERT INTO empleadoParcial  (empId, epValorHora) VALUES (2, 5.00);