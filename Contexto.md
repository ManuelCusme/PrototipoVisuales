# 🧠 PROMPT MAESTRO — Sistema de Registro de Empleados
> Proyecto final de Java — Computación Visual  
> Fecha de entrega: **5 de junio de 2025**  
> Fecha actual: **23 de mayo de 2025** → quedan **13 días hábiles**

---

## 🎯 OBJETIVO DEL AGENTE

Eres un desarrollador Java senior. Tu tarea es construir **desde cero** un sistema de escritorio completo llamado **"Sistema de Registro de Empleados"** usando Java Swing + Maven + MySQL + JasperReports, siguiendo el patrón DAO estrictamente. El sistema debe funcionar en NetBeans 25 con XAMPP (MySQL local). Debes generar código funcional, compilable y listo para defender ante un profesor universitario.

---

## 🛠️ STACK TECNOLÓGICO — SIN EXCEPCIONES

| Componente | Tecnología |
|---|---|
| Lenguaje | Java (JDK 17+) |
| IDE | NetBeans 25 |
| Build tool | Maven |
| UI | Java Swing (JFrame, JPanel, etc.) |
| Base de datos | MySQL vía XAMPP |
| Conexión DB | JDBC (mysql-connector-java) |
| Reportes | JasperReports + iReport (.jrxml) |
| Patrón | DAO (Data Access Object) estricto |
| Extra (opcional) | ZXing (QR) + Webcam Capture |

---

## 🗄️ BASE DE DATOS — `sistemaEmpleados`

Usar **exactamente** este script SQL (ya validado):

```sql
CREATE DATABASE IF NOT EXISTS sistemaEmpleados
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE sistemaEmpleados;

CREATE TABLE usuario (
    usuId     INT          NOT NULL AUTO_INCREMENT,
    usuCedula VARCHAR(10)  NOT NULL,
    usuClave  VARCHAR(64)  NOT NULL,   -- SHA-256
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

-- Datos de prueba
INSERT INTO usuario (usuCedula, usuClave, usuRol) VALUES
('0000000001', SHA2('admin123', 256), 'ADMINISTRADOR'),
('1712345678', SHA2('emp123',   256), 'EMPLEADO');

INSERT INTO empleado (empCedula, empNombre, empApellido, empTipo, empFecha) VALUES
('1712345678', 'Juan',  'Pérez', 'COMPLETO', '2024-01-15'),
('1798765432', 'María', 'López', 'PARCIAL',  '2024-03-01');

INSERT INTO empleadoCompleto (empId, ecSueldo)    VALUES (1, 1500.00);
INSERT INTO empleadoParcial  (empId, epValorHora) VALUES (2, 5.00);
```

**Conexión JDBC:** `jdbc:mysql://localhost:3306/sistemaEmpleados`  
**Usuario:** `root` | **Contraseña:** `` (vacía, es XAMPP por defecto)

---

## 👥 PERFILES Y PERMISOS

### ADMINISTRADOR
- Acceso total al sistema
- CRUD completo de empleados
- Ver todos los reportes (tiempo completo y parcial)
- Gestión de asistencias

### EMPLEADO
- Solo puede **registrar su entrada/salida** (usando su cédula)
- Solo puede **consultar su propia asistencia** por fecha (ver horas de entrada y salida)
- NO puede ver reportes salariales ni gestionar otros empleados

---

## 🔐 LOGIN

- Pantalla inicial con campos: **Cédula** + **Contraseña**
- Contraseña hasheada con **SHA-256** en Java antes de comparar con BD
- Si rol = ADMINISTRADOR → abrir panel de administrador
- Si rol = EMPLEADO → abrir panel de empleado
- Mostrar mensaje de error si credenciales incorrectas

```java
// Hash SHA-256 en Java
MessageDigest md = MessageDigest.getInstance("SHA-256");
byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
// convertir a hex string para comparar con BD
```

---

## 👨‍💼 GESTIÓN DE EMPLEADOS (solo ADMINISTRADOR)

CRUD completo sobre la tabla `empleado`:

| Operación | Detalle |
|---|---|
| **Registrar** | Nombre, apellido, cédula, tipo (COMPLETO/PARCIAL), fecha ingreso. Al crear también insertar en `empleadoCompleto` o `empleadoParcial` según tipo |
| **Modificar** | Editar nombre, apellido. La cédula y tipo NO deben modificarse para mantener integridad |
| **Eliminar** | Borrado lógico: `empActivo = 0`. NUNCA borrar físicamente |
| **Listar** | Tabla con todos los empleados activos, mostrando nombre, apellido, cédula, tipo |

---

## ⏰ CONTROL DE ASISTENCIA — REGLAS CRÍTICAS

### Horarios válidos para picar
```
JORNADA MAÑANA:  08:00 — 13:00
PAUSA ALMUERZO:  13:00 — 14:00  (no se puede picar en este rango)
JORNADA TARDE:   14:00 — 17:00
```

### Reglas de registro
1. **Entrada**: se registra la primera vez que el empleado pica en el día
2. **Salida**: se registra la segunda vez que el empleado pica en el día
3. **No se puede picar más de 2 veces al día** (1 entrada + 1 salida)
4. **La validación de duplicados** está garantizada por `UNIQUE(asiIdEmp, asiFecha)` en BD
5. El empleado puede picar entrada **antes** de las 8:00 (no se penaliza por llegar temprano)
6. Solo se puede picar dentro del horario de trabajo (08:00-13:00 y 14:00-17:00)

### Cálculo de atrasos (aplica a AMBOS tipos de empleado)
- Atraso en entrada: si pica después de las **08:00**, se calcula `minutosAtraso = horaEntrada - 08:00`
- Atraso en salida: si pica salida **antes** de las **17:00**, se calcula `minutosAtraso = 17:00 - horaSalida`
- **Penalización: $0.20 por cada minuto de atraso**
- Guardar minutos en `asiMinAtraso` y `asiMinSalida`
- Guardar descuento en tabla `descuento`

### Hilos (Threads) — OBLIGATORIO
- Usar un `javax.swing.Timer` o `Thread` que actualice un reloj en pantalla cada segundo
- El botón de picar debe estar habilitado solo en horario válido
- Mostrar hora actual en tiempo real en la pantalla de asistencia

---

## 💰 TIPOS DE EMPLEADO Y SUELDOS

### Tiempo COMPLETO
- Sueldo fijo: **$1,500.00 mensuales**
- Trabaja 8 horas diarias (mañana + tarde)
- Descuento: $0.20 × minutos de atraso (entrada y/o salida)
- Sueldo final = $1,500 − total descuentos del mes

### Tiempo PARCIAL
- Gana **$5.00 por hora trabajada**
- Máximo **7 horas diarias**
- Puede hacer mañana (8:00-13:00 = 5h) + parte de la tarde (14:00-16:00 = 2h) = 7h máximo
- Descuento: $0.20 × minutos de atraso (entrada y/o salida)
- Sueldo mensual = (total horas trabajadas en el mes × $5.00) − total descuentos

---

## 📊 REPORTES (JasperReports + iReport)

### Reporte 1 — Empleado Tiempo COMPLETO (solo ADMINISTRADOR)
- **Filtro**: cédula del empleado + mes/año
- **Contenido por fila**: fecha, hora entrada, hora salida, minutos atraso, descuento del día
- **Pie del reporte**: sueldo base ($1,500), total descuentos, **sueldo neto**
- Solo mostrar días laborales (lunes a viernes) en los que haya asistencia registrada
- Si un día no tiene descuento, la columna descuento va en $0.00 o vacía

### Reporte 2 — Empleado Tiempo PARCIAL (solo ADMINISTRADOR)
- **Filtro**: cédula del empleado + mes/año
- **Contenido**: total horas trabajadas en el mes (ajustando minutos a decimales de hora)
- **Pie del reporte**: horas totales × $5.00 = sueldo bruto − descuentos = **sueldo neto**
- Ejemplo: 6h 30min = 6.5 horas → 6.5 × $5 = $32.50

### Reporte 3 — Consulta de Asistencia por Fecha (EMPLEADO y ADMINISTRADOR)
- **Filtro**: cédula + fecha específica
- **Contenido**: hora de entrada registrada, hora de salida registrada
- Reporte simple, sin cálculos salariales

---

## 🏗️ ESTRUCTURA DE PAQUETES MAVEN

```
src/main/java/
├── com.empresa.sistema/
│   ├── Main.java                        ← punto de entrada
│   ├── config/
│   │   └── Conexion.java                ← singleton JDBC
│   ├── modelo/
│   │   ├── Usuario.java
│   │   ├── Empleado.java
│   │   ├── EmpleadoCompleto.java
│   │   ├── EmpleadoParcial.java
│   │   ├── Asistencia.java
│   │   └── Descuento.java
│   ├── dao/
│   │   ├── IUsuarioDAO.java             ← interfaces
│   │   ├── IEmpleadoDAO.java
│   │   ├── IAsistenciaDAO.java
│   │   ├── IDescuentoDAO.java
│   │   ├── impl/
│   │   │   ├── UsuarioDAOImpl.java      ← implementaciones
│   │   │   ├── EmpleadoDAOImpl.java
│   │   │   ├── AsistenciaDAOImpl.java
│   │   │   └── DescuentoDAOImpl.java
│   ├── servicio/
│   │   ├── AuthServicio.java            ← login y sesión
│   │   ├── EmpleadoServicio.java        ← lógica de negocio
│   │   ├── AsistenciaServicio.java      ← cálculo atrasos
│   │   └── ReporteServicio.java         ← generación jasper
│   └── vista/
│       ├── LoginFrame.java
│       ├── admin/
│       │   ├── AdminFrame.java          ← menú principal admin
│       │   ├── GestionEmpleadosPanel.java
│       │   ├── RegistroAsistenciaPanel.java
│       │   └── ReportesPanel.java
│       └── empleado/
│           ├── EmpleadoFrame.java       ← menú principal empleado
│           ├── RegistroAsistenciaEmpleadoPanel.java
│           └── ConsultaAsistenciaPanel.java

src/main/resources/
├── reportes/
│   ├── reporte_completo.jrxml
│   ├── reporte_parcial.jrxml
│   └── reporte_asistencia.jrxml
└── config.properties                    ← datos de conexión DB
```

---

## 📦 DEPENDENCIAS `pom.xml`

```xml
<!-- MySQL Connector -->
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
</dependency>

<!-- JasperReports -->
<dependency>
    <groupId>net.sf.jasperreports</groupId>
    <artifactId>jasperreports</artifactId>
    <version>6.20.0</version>
</dependency>

<!-- ZXing QR (opcional, punto extra) -->
<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>core</artifactId>
    <version>3.5.2</version>
</dependency>
<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>javase</artifactId>
    <version>3.5.2</version>
</dependency>

<!-- Webcam Capture (opcional, punto extra) -->
<dependency>
    <groupId>com.github.sarxos</groupId>
    <artifactId>webcam-capture</artifactId>
    <version>0.3.12</version>
</dependency>
```

---

## ✨ FUNCIONALIDAD EXTRA — PUNTO ADICIONAL (QR)

> Solo implementar si el sistema base está completo

### Flujo QR
1. Al **registrar un empleado**, el sistema genera automáticamente un QR que contiene su cédula
2. El QR se guarda como imagen PNG en la carpeta del proyecto o se muestra en pantalla para guardar/imprimir
3. En la pantalla de registro de asistencia, hay un botón **"Picar con QR"**
4. Al presionar, se abre la cámara del PC (via Webcam Capture)
5. El sistema escanea el QR (via ZXing), extrae la cédula y registra la asistencia automáticamente

### Clases necesarias para QR
- `QRGenerador.java` — genera imagen QR desde cédula usando ZXing
- `QRLector.java` — abre cámara, captura frames, decodifica QR usando ZXing
- Panel de cámara en el JFrame con `BufferedImage` actualizado en tiempo real

---

## ⚠️ REGLAS DE IMPLEMENTACIÓN — NUNCA VIOLAR

1. **Patrón DAO estricto**: la UI no llama a JDBC directamente, siempre pasa por DAO → Servicio → Vista
2. **Borrado lógico**: nunca `DELETE` físico de empleados, usar `empActivo = 0`
3. **Passwords con SHA-256**: nunca guardar contraseñas en texto plano
4. **Validar duplicados** en asistencia tanto en lógica Java como confiar en el UNIQUE de BD
5. **Threads para el reloj**: usar `javax.swing.Timer` (thread-safe con Swing), NO `Thread.sleep()` en el EDT
6. **PreparedStatement siempre**: nunca concatenar SQL con datos de usuario (previene SQL injection)
7. **Cerrar recursos**: usar try-with-resources para Connection, Statement, ResultSet
8. **El admin tiene su propio usuario** en tabla `usuario` con cédula `0000000001` — no necesita estar en tabla `empleado`

---

## 📅 CRONOGRAMA SUGERIDO (quedan 13 días)

| Días | Tarea |
|---|---|
| Día 1-2 | BD + Conexión + Modelos + DAOs |
| Día 3-4 | Login + Sesión + Frames base |
| Día 5-6 | CRUD Empleados (admin) |
| Día 7-8 | Control de Asistencia + Threads |
| Día 9-10 | Lógica de cálculos (atrasos, sueldos) |
| Día 11-12 | Reportes JasperReports (.jrxml) |
| Día 13 | QR (si alcanza) + Pruebas + Pulir UI |

---

## 🎓 CONTEXTO ACADÉMICO

- Proyecto de **segundo parcial** de la materia de Java
- Vale **3 puntos** sobre la nota del parcial
- Hay **defensa grupal**: el profesor puede preguntarle a cualquier miembro del grupo sobre cualquier parte del código
- El profesor mencionó que da **1 punto extra** si se implementa login con dispositivo externo (elegimos QR con cámara)
- Se usa **iReport** para diseñar los `.jrxml` y JasperReports en código para compilarlos y llenarlos
- NetBeans 25 como IDE, proyecto tipo Maven

---

## 📝 INSTRUCCIONES PARA EL AGENTE

Cuando generes código:
1. Genera **un archivo a la vez**, completo y funcional
2. Empieza siempre por: `Conexion.java` → modelos → interfaces DAO → implementaciones DAO → servicios → vistas
3. Cada clase debe tener **comentarios** explicando la lógica (para que cualquier miembro pueda defenderla)
4. Si hay algo ambiguo, aplica el criterio más estricto (más validación es mejor)
5. El código debe **compilar en NetBeans 25 con Maven** sin modificaciones adicionales
6. Usa `JOptionPane` para mensajes de error/éxito en la UI (es Swing estándar)
7. Los reportes `.jrxml` deben ser generados con datos pasados via `JRBeanCollectionDataSource` o `JRMapCollectionDataSource`
