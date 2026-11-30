# Informe de Seguridad – Sistema Web de Ferretería Colorín

Proyecto: sitio web y backend (Spring Boot) de Ferretería Colorín
Repositorio: ECOMMERCE-COLORIN · Base de datos compartida con el sistema de escritorio: `bd_colorin`
Autor: Irvin Elescano Riveros · Curso: Integrador I: Sistemas Software

## 1. Objetivo y alcance

Identificar y corregir vulnerabilidades del sitio web y su API REST según OWASP Top 10, y dejar evidencia verificable. El informe cubre la aplicación web (frontend estático y backend Spring Boot). El sistema de escritorio tiene su propio informe en el repositorio FERRETERIA-COLORIN.

## 2. Metodología

1. Revisión manual del código (autenticación, sesiones, acceso a datos, validación de entradas).
2. Pruebas automatizadas JUnit de los controles implementados (43 pruebas, ver `docs/pruebas/informe_pruebas.md`).
3. Análisis estático con GitHub CodeQL (cada `push` y cada semana) y revisión de dependencias con Dependabot.
4. Análisis dinámico con OWASP ZAP 2.17.0 en cuatro momentos:
   - **Pasivo inicial** (28/11/2026): `zap-antes.html`.
   - **Activo sin sesión** (29/11/2026): `zap-ataque.html`.
   - **Activo con sesión iniciada, antes de corregir** (29/11/2026, 14:46): informe incluido en el historial de GitHub (commit `a63a6e8`).
   - **Activo con sesión iniciada, después de corregir** (29/11/2026, 17:35): `zap-ataque-despues.html`.

Las pruebas activas se ejecutaron contra una copia de la base de datos (`bd_colorin_prueba`, restaurada desde un respaldo), nunca contra la base real. La aplicación se arrancó contra esa copia con variables de entorno.

## 3. Controles implementados

| Área | Control |
|---|---|
| Contraseñas | PBKDF2-HMAC-SHA256, 210 000 iteraciones, sal aleatoria; formato `pbkdf2$210000$sal$hash`. Nunca se guardan en texto plano. |
| Inicio de sesión | Tras 5 intentos fallidos el correo se bloquea 15 minutos; mensajes de error genéricos (no revelan si el correo existe). |
| Sesión | Renovación del identificador al iniciar sesión (`changeSessionId`), caducidad a los 30 minutos, cookie `HttpOnly` y `SameSite=Lax`. |
| Recuperación de contraseña | Código de 6 dígitos generado con `SecureRandom`, vigente 10 minutos, de un solo uso, máximo 5 intentos, 30 segundos entre solicitudes. El código no se devuelve por HTTP; en este proyecto se escribe en el registro como `CORREO SIMULADO`. |
| Cambio de contraseña | Exige la contraseña actual; longitud de 8 a 100 caracteres. |
| Límites contra abuso | Máximo 5 cuentas nuevas por hora desde una misma IP y 5 pedidos pendientes de pago por cliente (configurables con `LIMITE_REGISTROS_HORA` y `LIMITE_PEDIDOS_PENDIENTES`). |
| Cabeceras HTTP | Filtro `CabecerasSeguridadFilter`: Content-Security-Policy, X-Frame-Options (DENY), X-Content-Type-Options (nosniff), Referrer-Policy y Permissions-Policy. |
| Integridad de recursos | Font Awesome se carga con atributo de integridad (SRI). |
| Entradas | Consultas SQL parametrizadas (JdbcTemplate); validación de formato (correo, DNI, RUC, fecha) y de largo de campos según las columnas de la base; los textos demasiado largos se rechazan con 400. |
| Salida | Los textos se escapan al dibujar el carrito (evita XSS). |
| Lógica de negocio | Precios, importes y stock se recalculan en el servidor; el total del navegador es solo informativo. |
| Comprobante PDF | Solo para pedidos propios con el pago confirmado (404 en otro caso); cabecera `Cache-Control: no-store`. |
| Errores | Sin mensajes internos ni trazas en las respuestas. |
| Credenciales | La contraseña de la base no está en el código ni en el repositorio: se recibe por variable de entorno o `application-local.properties` (excluido por `.gitignore`). La aplicación usa el usuario MySQL `colorin_app`, con permisos limitados (SELECT, INSERT, UPDATE, DELETE). |
| CORS | Orígenes permitidos configurables en `app.cors.allowed-origins` (`CorsConfig`). |

## 4. Hallazgos y acciones

| ID | Hallazgo | OWASP | Severidad | Estado |
|----|----------|-------|-----------|--------|
| WEB-01 | Cabeceras de seguridad ausentes (CSP, anti-clickjacking, nosniff) – ZAP pasivo inicial | A05 | Media | **Corregido**: `CabecerasSeguridadFilter`. |
| WEB-02 | Sin límite de intentos fallidos de inicio de sesión | A07 | Media | **Corregido**: bloqueo de 15 minutos tras 5 fallos. |
| WEB-03 | Sin recuperación ni cambio de contraseña seguros | A07 | Media | **Corregido**: código de un solo uso con caducidad e intentos limitados; cambio con contraseña actual. |
| WEB-04 | Identificador de sesión sin renovar y sin caducidad definida | A07 | Media | **Corregido**: `changeSessionId` y caducidad de 30 minutos. |
| WEB-05 | Creación masiva de cuentas y de pedidos pendientes sin tope | A04 | Media | **Corregido**: 5 cuentas por hora por IP y 5 pedidos pendientes por cliente. |
| WEB-06 | Texto del carrito sin escapar al dibujarlo | A03 | Media | **Corregido**: escape de los textos en `carro_de_compras.js`. |
| WEB-07 | Error 500 al enviar textos más largos que la columna (ZAP: alertas *Buffer Overflow* y *Format String Error*, 4 instancias cada una, en `PUT /api/clientes-web/perfil`) | A03 | Media | **Corregido**: validación de largo en perfil, direcciones y datos de entrega del pedido (`ValidacionCampos`). Las dos alertas ya no aparecen en el informe posterior. |
| WEB-08 | ZAP: *Ruta Transversal* (2 instancias, parámetros `genero` y `telefono` de `PUT /perfil`) | A01 | Alta (según ZAP) | **Falso positivo**: confianza Low, evidencia vacía y el valor atacado era la palabra `perfil`, no una secuencia `../`. El backend no lee archivos desde estos datos y los guarda con consultas parametrizadas. |
| WEB-09 | ZAP: *Falta integridad de recursos secundarios* (Google Fonts) | A08 | Media | **Riesgo aceptado**: la hoja de Google Fonts cambia según el navegador, por lo que no admite un hash fijo. Font Awesome sí lleva SRI. |
| WEB-10 | ZAP: *Fuga de información de Spring Actuator* (`/actuator/health`) | A05 | Media | **Riesgo aceptado**: solo devuelve `UP`/`DOWN` (`show-details=never`) y se usa para el monitoreo. En producción se protegería con red interna o autenticación. |
| WEB-11 | ZAP: *Ausencia de tokens Anti-CSRF* (formulario de `contacto.html`) | A01 | Media | **Mitigado parcialmente**: la cookie de sesión usa `SameSite=Lax`, la API recibe JSON y el formulario de contacto no envía datos al backend (`action="#"`). Token CSRF queda como trabajo futuro. |
| WEB-12 | ZAP: *Configuración incorrecta Cross-Domain* (10 instancias) | A05 | Media | **No aplica a la aplicación**: las URL son de CDN de terceros (cdnjs.cloudflare.com, fuentes de Google). |
| WEB-13 | ZAP: HSTS no establecido, marcas de tiempo Unix en `/api/productos`, datos en `sessionStorage`/`localStorage`, versión en cabecera `Server` y `X-Content-Type-Options` ausente | A05 | Baja / Info | **Aceptado**: HSTS requiere HTTPS (el proyecto corre en HTTP local); las marcas de tiempo son fechas propias de los datos; el almacenamiento del navegador guarda solo el carrito y datos auxiliares. Las alertas de `Server` y `X-Content-Type-Options` corresponden a tráfico del propio navegador (dominios de Microsoft), no de la aplicación. |
| WEB-14 | Endpoints `simular-*` (aprobación, rechazo, despacho y entrega) permiten a un cliente aprobar su propio pedido | A04 | Baja | **Aceptado**: son simulaciones académicas; en producción las reemplazaría la confirmación firmada de una pasarela de pagos. |
| WEB-15 | La lista de pedidos no tiene paginación (con cientos de pedidos la página de la cuenta se vuelve lenta) | A04 | Baja | **Trabajo futuro**: paginar y limitar `GET /api/pedidos-web`. |

## 5. Evidencia de ZAP (antes y después)

| Escaneo | Fecha | Alto | Medio | Bajo | Info | Archivo |
|---|---|---|---|---|---|---|
| Pasivo inicial | 28/11/2026 | 0 | 3 | 1 | 0 | `zap-antes.html` |
| Activo sin sesión (tras agregar cabeceras) | 29/11/2026 | 0 | 2 | 1 | 1 | `zap-ataque.html` |
| Activo con sesión, antes de corregir | 29/11/2026 | 1 | 6 | 3 | 5 | historial de GitHub (commit `a63a6e8`) |
| Activo con sesión, después de corregir | 29/11/2026 | 1 | 4 | 5 | 7 | `zap-ataque-despues.html` |

Lectura de los resultados:

- Las alertas del primer escaneo (CSP, anti-clickjacking, nosniff) desaparecieron al agregar las cabeceras de seguridad.
- En el escaneo con sesión, *Buffer Overflow* y *Format String Error* (6 Medias → 4 Medias) desaparecieron tras limitar el largo de los datos.
- La Alta que permanece es el falso positivo *Ruta Transversal* (WEB-08).
- El escaneo con sesión probó 97 endpoints (GET, POST y PUT), incluidos el perfil, las direcciones, la creación de pedidos y el comprobante PDF. Las Bajas e Informativas subieron porque el escaneo recorrió más páginas y recursos de terceros.
- El escaneo activo también disparó el bloqueo por intentos fallidos de inicio de sesión sobre una cuenta de prueba, lo que confirma que el control funciona.

## 6. Cómo reproducir las pruebas

1. Crear la copia de prueba: `.\probar-respaldo.ps1` (repositorio FERRETERIA-COLORIN, `deploy\mantenimiento`).
2. Arrancar el backend contra la copia, con `SPRING_DATASOURCE_URL` apuntando a `bd_colorin_prueba` y los límites de abuso en 1000 (`LIMITE_REGISTROS_HORA`, `LIMITE_PEDIDOS_PENDIENTES`).
3. En ZAP: Exploración Manual con un navegador conectado al proxy, recorrer la web con una cuenta de prueba y lanzar el escaneo activo con la política por defecto.
4. Exportar el informe HTML a `docs/seguridad/`.

## 7. Trabajo futuro

- Token anti-CSRF o cabecera personalizada obligatoria en las peticiones que modifican datos.
- Paginación y tope en la lista de pedidos.
- Envío real del código de recuperación por correo electrónico.
- HTTPS con HSTS y protección del Actuator (red interna o autenticación) en un despliegue real.
- Limitación general de peticiones por IP (no solo en el registro).
- Reemplazar los endpoints `simular-*` por la confirmación de una pasarela de pagos.

## 8. Conclusión

El sitio web quedó con controles de autenticación, sesión, validación de entradas y cabeceras de seguridad, verificados con pruebas automáticas y con análisis dinámico de ZAP. El único hallazgo corregido tras el ataque activo fue la falta de validación de largo de datos; la alerta Alta restante es un falso positivo documentado, y los riesgos aceptados están justificados por el alcance académico del proyecto (HTTP local, pagos simulados, terceros fuera de control).
