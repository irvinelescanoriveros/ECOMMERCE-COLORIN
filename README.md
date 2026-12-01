# Ferretería Colorín – E-commerce Web

Sistema web de comercio electrónico para Ferretería Colorín, desarrollado con Java y Spring Boot. Permite a los clientes consultar productos, administrar su cuenta y realizar pedidos en línea.

El proyecto está integrado con el sistema de escritorio de Ferretería Colorín mediante una base de datos MySQL compartida (`bd_colorin`). Ambos sistemas mantienen repositorios independientes.

## Funcionalidades principales

- Catálogo de productos con búsqueda y consulta de detalles.
- Carrito de compras y control de cantidades.
- Registro, inicio y cierre de sesión de clientes.
- Recuperación y cambio de contraseña.
- Administración del perfil y las direcciones de entrega.
- Registro y consulta del historial de pedidos.
- Selección de modalidad de entrega y tipo de comprobante.
- Simulación de aprobación y rechazo de pagos.
- Generación y descarga de boletas o facturas en PDF cuando el pago está confirmado.
- Integración de las ventas web con el inventario y el Kardex del sistema compartido.

**Importante:** los pagos, el despacho y la entrega son simulados. El proyecto no se conecta con una pasarela bancaria real.

## Tecnologías

| Área | Tecnologías |
|---|---|
| Frontend | HTML5, CSS3 y JavaScript |
| Backend | Java 21 y Spring Boot |
| Arquitectura | Controller, Service y DAO |
| Acceso a datos | Spring JDBC y JdbcTemplate |
| Base de datos | MySQL |
| Comunicación | API REST |
| PDF | OpenPDF |
| Pruebas | JUnit 5 y Maven |
| Seguridad y calidad | GitHub CodeQL, Dependabot y OWASP ZAP |
| Monitoreo | Spring Boot Actuator |

## Arquitectura

El backend utiliza una arquitectura por capas:

```text
Frontend (HTML, CSS y JavaScript)
              |
              v
       Controller
              |
              v
         Service
              |
              v
           DAO
              |
              v
           MySQL
```

El frontend se encuentra dentro de `src/main/resources/static`, por lo que Spring Boot puede servir las páginas web y atender las solicitudes de la API REST desde el mismo origen.

## Requisitos

- Java 21 o superior.
- MySQL.
- Maven Wrapper incluido en el repositorio.
- Base de datos `bd_colorin` configurada.

## Ejecución del proyecto

El proyecto puede iniciarse de dos maneras:

### Opción 1. Mediante PowerShell

Desde la carpeta donde se encuentran los proyectos, ejecutar el script de inicio:

```powershell
.\levantar-sistema.ps1
```

Este script permite preparar y levantar el entorno de trabajo de Ferretería Colorín.

### Opción 2. Mediante Maven

1. Clonar el repositorio:

```powershell
git clone https://github.com/irvinelescanoriveros/ECOMMERCE-COLORIN.git
```

2. Ingresar a la carpeta:

```powershell
cd ECOMMERCE-COLORIN
```

3. Configurar la conexión a MySQL en `application-local.properties`. Para utilizar esta configuración, habilitar las propiedades necesarias quitando el símbolo `#` y establecer las credenciales locales.

   También se pueden utilizar las variables de entorno correspondientes:

   - `DB_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`

   **No publicar contraseñas ni credenciales en el repositorio.**

4. Ejecutar el backend desde PowerShell:

```powershell
.\mvnw spring-boot:run
```

5. Abrir el sitio web:

```text
http://localhost:8080/
```

La base de datos debe estar disponible y correctamente configurada para utilizar las funcionalidades que requieren información persistente.

## Pruebas

El proyecto cuenta con **43 pruebas automáticas**, desarrolladas con JUnit 5.

Para ejecutarlas:

```powershell
.\mvnw test
```

El resultado documentado es `BUILD SUCCESS`, con cero fallos.

GitHub Actions ejecuta las pruebas Maven y CodeQL realiza análisis estático del código.

## Seguridad

El sistema incorpora controles para proteger las cuentas y las operaciones:

- Contraseñas protegidas mediante PBKDF2-HMAC-SHA256.
- Bloqueo temporal después de intentos fallidos de inicio de sesión.
- Recuperación de contraseña mediante código de un solo uso.
- Protección de cookies y sesiones.
- Validación de datos y consultas SQL parametrizadas.
- Cabeceras HTTP de seguridad.
- Límites para prevenir registros y pedidos abusivos.

La recuperación de contraseña es simulada: el código se registra en el backend y no se envía por correo electrónico.

## Documentación

La documentación técnica y de soporte está organizada en el directorio `docs/`.

**[Consultar índice de documentación](docs/README.md)**

Allí se encuentran:

- Informe de pruebas.
- Informe de seguridad y evidencias de OWASP ZAP.
- Monitoreo y mantenimiento del backend.

## Integración con el sistema de escritorio

El ecommerce comparte la base de datos `bd_colorin` con el sistema de escritorio, pero ambos proyectos se desarrollan y mantienen por separado.

- [Repositorio E-commerce Colorín](https://github.com/irvinelescanoriveros/ECOMMERCE-COLORIN)
- [Repositorio Sistema de Escritorio Colorín](https://github.com/irvinelescanoriveros/FERRETERIA-COLORIN)

La administración, el respaldo y la restauración de la base de datos se documentan en el repositorio de escritorio.

## Alcance

Este proyecto constituye un prototipo funcional de comercio electrónico para Ferretería Colorín. Permite demostrar el proceso de compra en línea y su integración con las operaciones de inventario y ventas.

La integración con entidades financieras, el procesamiento de pagos reales y la automatización logística quedan fuera del alcance actual.
