# Informe de Pruebas – Sistema Web de Ferretería Colorín

Proyecto: sitio web y backend (Spring Boot)
Repositorio: ECOMMERCE-COLORIN
Autor: Irvin Elescano Riveros · Curso: Integrador I: Sistemas Software

## 1. Objetivo

Verificar que las funciones del sitio web y los controles de seguridad se comportan como se espera, con pruebas automáticas repetibles y con pruebas manuales documentadas.

## 2. Estrategia

- **Pruebas automáticas (JUnit 5):** cubren la lógica de negocio y los controles de seguridad sin necesidad de base de datos. Las clases de acceso a datos se reemplazan por versiones falsas que heredan del DAO real, y el reloj se controla en las pruebas con límites de tiempo.
- **Integración continua:** GitHub Actions ejecuta las pruebas en cada `push` y `pull request`, y CodeQL analiza el código cada semana.
- **Pruebas manuales:** recorrido funcional de la web con el backend y la base de datos reales.
- **Pruebas de seguridad dinámicas:** OWASP ZAP (ver `docs/seguridad/informe_seguridad.md`).

## 3. Pruebas automáticas

Total: **43 pruebas, 0 fallos** (`./mvnw test`, resultado `BUILD SUCCESS`).

| Clase de prueba | Pruebas | Qué verifica |
|---|---|---|
| `ClienteWebServiceTest` | 6 | Hash PBKDF2 de contraseñas, normalización del correo, verificación correcta e incorrecta, hash mal formado o nulo, sal distinta en cada hash, cambio de contraseña con la actual correcta e incorrecta. |
| `LimiteIntentosLoginServiceTest` | 6 | Cuatro fallos no bloquean, cinco sí; el bloqueo se levanta a los 15 minutos; un inicio de sesión correcto reinicia el contador; el bloqueo es por correo y no afecta a otros; se ignoran mayúsculas y espacios del correo. |
| `RecuperacionPasswordServiceTest` | 7 | El código correcto cambia la contraseña y guarda el hash; el incorrecto no cambia nada; el vencido se rechaza; el código sirve una sola vez; tras 5 intentos fallidos se bloquea aunque el código sea correcto; un correo no registrado no genera código ni falla; no se puede confirmar sin solicitar antes. |
| `LimiteRegistroServiceTest` | 6 | Máximo de 5 cuentas por hora por IP, la sexta se bloquea, otra IP no se afecta, el bloqueo se libera tras una hora, IP nula. |
| `PedidoWebServiceTest` | 5 | Bloqueo con 5 pedidos pendientes, no bloquea con 4, carrito vacío se rechaza primero, dirección de más de 180 caracteres y referencia de más de 255 se rechazan. |
| `ValidacionCamposTest` | 4 | Validación de largo: nulo, en el límite, un carácter más, espacios de los extremos. |
| `ComprobanteWebServiceTest` | 5 | La boleta usa nombre y DNI del cliente; la factura usa razón social y RUC; incluye las líneas y los montos de la venta; sin nombre ni DNI usa "Cliente web"; un pedido ajeno o sin pago aprobado no devuelve nada. |
| `ComprobantePdfGeneradorTest` | 1 | Generación de un PDF válido (boleta). |
| `CabecerasSeguridadFilterTest` | 2 | Las respuestas llevan las cabeceras de seguridad y la CSP bloquea marcos externos y código en línea. |
| `BackendWebApplicationTests` | 1 | La aplicación arranca (contexto de Spring). |
| **Total** | **43** | |

## 4. Integración continua

| Flujo | Cuándo se ejecuta | Qué hace |
|---|---|---|
| **Pruebas Maven** (`maven.yml`) | `push` y `pull request` a `main` | Compila y ejecuta `./mvnw -B test` con Java 21. |
| **CodeQL** (`codeql.yml`) | `push`, `pull request` y cada lunes | Análisis estático de seguridad del código Java. |
| **Dependabot** (`dependabot.yml`) | Cada semana | Propone actualizaciones de dependencias Maven y de GitHub Actions. |

Resultado actual: todos los flujos en verde en el último commit.

## 5. Pruebas manuales

| # | Prueba | Resultado esperado | Resultado |
|---|---|---|---|
| M-01 | Registrar una cuenta nueva | Cuenta creada; correo duplicado se rechaza con 409 | Aprobada |
| M-02 | Mostrar y ocultar la contraseña al escribirla | La casilla alterna la visibilidad | Aprobada |
| M-03 | Recuperar la contraseña con el código del registro | El código `CORREO SIMULADO` aparece en el registro y permite fijar una contraseña nueva | Aprobada |
| M-04 | Bloqueo tras 5 intentos fallidos de inicio de sesión | Mensaje de bloqueo durante 15 minutos | Aprobada |
| M-05 | Cambiar la contraseña desde Mi cuenta > Seguridad | La contraseña nueva funciona y la anterior no | Aprobada |
| M-06 | Límite de cuentas por IP: crear una sexta cuenta en una hora | "Se crearon demasiadas cuentas desde tu conexion. Intenta de nuevo en una hora." | Aprobada |
| M-07 | Límite de pedidos pendientes: crear un pedido con 5 pendientes | "Tienes 5 pedidos pendientes de pago. Paga o cancela alguno antes de crear otro." | Aprobada |
| M-08 | Guardar datos personales del checkout en el perfil | Los datos quedan guardados y aparecen en la boleta | Aprobada |
| M-09 | Comprar y simular la aprobación del pago | Se registra la venta, baja el stock y el pedido pasa a "En preparación" | Aprobada |
| M-10 | Simular el rechazo del pago | El pedido se cancela y el stock no cambia | Aprobada |
| M-11 | Abrir el comprobante PDF (boleta o factura) desde Mis pedidos | El PDF se abre solo con el pago confirmado | Aprobada |
| M-12 | Perfil y direcciones: guardar y editar datos | Los datos se guardan y se vuelven a mostrar | Aprobada |
| M-13 | Menú de la cuenta en el encabezado de todas las páginas | El menú se ve con sus estilos y se despliega | Aprobada |

## 6. Cómo ejecutar las pruebas

```
./mvnw test
```

En Windows PowerShell: `.\mvnw test`. El resultado esperado es `Tests run: 43, Failures: 0, Errors: 0` y `BUILD SUCCESS`.

## 7. Evidencias

- Captura de `Tests run: 43, Failures: 0` y `BUILD SUCCESS`: *[pegar captura]*
- Captura de GitHub Actions en verde: *[pegar captura]*
- Captura del límite de cuentas (sexta cuenta rechazada): *[pegar captura]*
- Captura del límite de pedidos pendientes: *[pegar captura]*
- Informes de OWASP ZAP: carpeta `docs/seguridad/`.

## 8. Conclusión

Las 43 pruebas automáticas pasan y el flujo de integración continua está en verde. Las funciones principales y los controles de seguridad se comprobaron además de forma manual con el sistema en ejecución, y con un análisis dinámico de ZAP.
