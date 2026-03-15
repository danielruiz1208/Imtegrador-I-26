# Sistema Bancario - Proyecto Integrador

Sistema de gestión bancaria desarrollado con **Spring Boot** siguiendo el patrón de arquitectura **MVC (Modelo-Vista-Controlador)**.

## Requisitos Previos

- **Java 21** o superior
- **Maven**
- **MySQL 8.0** o superior
- La base de datos **ProyInt** debe existir

---

## Configuración de la Base de Datos

### 1. Crear las Tablas desde el Prompt de MySQL

Primero, accede a MySQL con el usuario root:

```bash
mysql -u root -p
```

Cuando te solicite la contraseña, ingresa: **73015164**

Luego, selecciona la base de datos y ejecuta los siguientes comandos SQL:

```sql
USE ProyInt;

-- Eliminar tablas si existen (opcional, solo si necesitas recrearlas)
DROP TABLE IF EXISTS movimientos_bancarios;
DROP TABLE IF EXISTS usuarios;

-- Tabla de Usuarios
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido_paterno VARCHAR(100) NOT NULL,
    apellido_materno VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    fecha_nacimiento DATE NOT NULL,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    tipo_usuario VARCHAR(20) NOT NULL DEFAULT 'usuario',
    contrasena VARCHAR(255) NOT NULL,
    saldo DECIMAL(10, 2) NOT NULL DEFAULT 0.00
);

-- Tabla de Movimientos Bancarios
CREATE TABLE movimientos_bancarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    monto DECIMAL(10, 2) NOT NULL,
    fecha_movimiento DATETIME NOT NULL,
    saldo_anterior DECIMAL(10, 2) NOT NULL,
    saldo_nuevo DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- Insertar un usuario administrador de prueba
INSERT INTO usuarios (nombre, apellido_paterno, apellido_materno, telefono, correo, fecha_nacimiento, usuario, tipo_usuario, contrasena, saldo)
VALUES ('Admin', 'Sistema', 'Principal', '0000000000', 'admin@sistema.com', '1990-01-01', 'admin', 'administrador', 'admin123', 1000.00);
```

Para verificar que las tablas se crearon correctamente:

```sql
SHOW TABLES;
DESCRIBE usuarios;
DESCRIBE movimientos_bancarios;
```

---

## Ejecutar el Proyecto

### 1. Compilar el Proyecto

Desde la raíz del proyecto, ejecuta:

```bash
mvn clean install
```

### 2. Ejecutar la Aplicación

```bash
mvn spring-boot:run
```

O si prefieres ejecutar el archivo JAR generado:

```bash
java -jar target/proyecto_integrador-0.0.1-SNAPSHOT.jar
```

### 3. Acceder a la Aplicación

Abre tu navegador web y accede a:

```
http://localhost:8080
```

---

## Credenciales de Acceso

Para iniciar sesión utiliza el usuario de prueba creado:

- **Usuario:** admin
- **Contraseña:** admin123

---

## Funcionalidades del Sistema

### 1. Login

- Sistema de autenticación simple sin Spring Security
- Validación de credenciales con **usuario y contraseña** contra la base de datos

### 2. Gestión de Usuarios (CRUD Completo)

- **Crear:** Registrar nuevos usuarios con validación de edad (mayores de 18 años)
- **Listar:** Ver todos los usuarios registrados
- **Editar:** Modificar información de usuarios existentes
- **Eliminar:** Eliminar usuarios del sistema

**Información de cada usuario:**

- Nombre
- Apellido paterno
- Apellido materno
- Teléfono
- Correo electrónico
- Fecha de nacimiento
- Usuario (único)
- Tipo de usuario (administrador o usuario)
- Contraseña
- Saldo actual

### 3. Tipos de Usuario

El sistema maneja dos tipos de usuarios con diferentes niveles de acceso:

- **administrador:**
  - Puede ver todos los usuarios del sistema
  - Puede acceder a los movimientos bancarios de cualquier usuario
  - Puede crear, editar y eliminar usuarios de cualquier tipo

- **usuario:**
  - Solo puede ver su propia información
  - Solo puede acceder a sus propios movimientos bancarios
  - No puede acceder a la información de otros usuarios

Al crear o editar un usuario, se puede seleccionar el tipo desde un menú desplegable. Por defecto, los nuevos usuarios se crean con tipo usuario.

### 4. Gestión de Movimientos Bancarios

- **Ver saldo:** Consultar el saldo disponible de cada usuario
- **Realizar depósitos:** Agregar dinero a la cuenta
- **Realizar retiros:** Retirar dinero de la cuenta (con validación de saldo suficiente)
- **Historial:** Ver todos los movimientos bancarios realizados con:
  - Fecha y hora del movimiento
  - Tipo de operación (Depósito/Retiro)
  - Monto
  - Saldo anterior
  - Saldo nuevo

---

## Estructura del Proyecto

```
src/main/java/com/usalesiana/proyecto_integrador/
├── model/
│   ├── Usuario.java
│   └── MovimientoBancario.java
├── repository/
│   ├── UsuarioRepository.java
│   └── MovimientoRepository.java
├── service/
│   ├── UsuarioService.java
│   └── MovimientoService.java
├── controller/
│   ├── LoginController.java
│   ├── UsuarioController.java
│   └── MovimientoController.java
└── ProyectoIntegradorApplication.java

src/main/resources/
├── templates/
│   ├── login.html
│   ├── usuarios.html
│   ├── usuario-form.html
│   ├── movimientos.html
│   └── movimientos-usuario.html
└── application.properties
```

---

## Tecnologías Utilizadas

- **Spring Boot 4.0.3**
- **Spring Data JPA** (para acceso a datos)
- **Spring Web MVC** (para el desarrollo web)
- **Thymeleaf** (motor de plantillas para las vistas)
- **MySQL** (base de datos)
- **Maven** (gestión de dependencias)

---

## Características Técnicas

- **Arquitectura MVC:** Separación clara de responsabilidades
- **Validaciones:**
  - Edad mínima de 18 años para usuarios
  - Saldo suficiente para retiros
  - Correo único por usuario
  - Usuario único por usuario
- **Roles de usuario:** Sistema de tipos con administrador y usuario con diferentes permisos
- **Transaccionalidad:** Las operaciones bancarias garantizan consistencia de datos
- **Sesiones:** Gestión de sesiones de usuario sin Spring Security
- **Sin archivos .sql:** Las tablas se crean manualmente desde MySQL
- **Sin Spring Security:** Login implementado con lógica básica

---

## Notas Importantes

1. La contraseña de MySQL configurada es: **73015164**
2. Las tablas NO se crean automáticamente al ejecutar el proyecto
3. Debes crear las tablas manualmente desde el prompt de MySQL antes de ejecutar la aplicación
4. El puerto por defecto es **8080**
5. Asegúrate de que MySQL esté ejecutándose antes de iniciar la aplicación

---

## Solución de Problemas

### Error de Conexión a MySQL

- Verifica que MySQL esté ejecutándose
- Confirma que la contraseña sea correcta: **73015164**
- Asegúrate de que la base de datos **ProyInt** exista

### Las tablas no existen

- Ejecuta los comandos SQL del apartado "Configuración de la Base de Datos"
- Verifica que las tablas se hayan creado con: `SHOW TABLES;`

### Puerto 8080 en uso

- Cambia el puerto en `application.properties` agregando:
  ```properties
  server.port=8081
  ```

---

## Contacto

Desarrollado como proyecto integrador universitario.
