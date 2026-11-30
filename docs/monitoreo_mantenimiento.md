# Monitoreo y Mantenimiento – Sistema Web de Ferretería Colorín

Proyecto: sitio web y backend (Spring Boot)
Repositorio: ECOMMERCE-COLORIN · Base de datos compartida con el sistema de escritorio: `bd_colorin`
Autor: Irvin Elescano Riveros · Curso: Integrador I: Sistemas Software

## 1. Alcance

El backend web y el sistema de escritorio usan la misma base de datos MySQL (`bd_colorin`). Por eso el respaldo, la restauración y la limpieza de registros se hacen con los scripts del repositorio FERRETERIA-COLORIN (`deploy/mantenimiento`), y cubren también las tablas del web (cuentas, direcciones, pedidos y comprobantes). Este documento describe lo propio del backend web y cómo se integra con ese mantenimiento.

## 2. Monitoreo

### 2.1 Salud del backend (Spring Boot Actuator)

| Endpoint | Función |
|---|---|
| `/actuator/health` | Estado del servicio: `{"status":"UP"}` cuando funciona. Sin detalles (`management.endpoint.health.show-details=never`). |
| `/actuator/info` | Información general de la aplicación. |
| `/actuator/metrics` | Métricas de la JVM y del servidor. |

Solo se exponen estos tres endpoints (`management.endpoints.web.exposure.include=health,info,metrics`).

### 2.2 Registros del backend

- Archivo: `logs/backend-web.log` (dentro de la carpeta del backend).
- Rotación: al llegar a 5 MB, y se conservan 14 días de historial.
- Formato: fecha y hora con zona horaria, nivel, hilo, clase y mensaje.
- Eventos de seguridad importantes se escriben en el registro, por ejemplo el código de recuperación de contraseña simulado (`CORREO SIMULADO`).

Consultas útiles en PowerShell:

```
Get-Content C:\ProyectosJava\backend-web\logs\backend-web.log -Tail 20
Get-Content C:\ProyectosJava\backend-web\logs\backend-web.log -Wait -Tail 0
Select-String "CORREO SIMULADO" C:\ProyectosJava\backend-web\logs\backend-web.log | Select-Object -Last 3
```

### 2.3 Revisión automática de salud

El script `deploy/revisar-salud.ps1` comprueba que MySQL responde, que `/actuator/health` del backend responde, que la base acepta consultas y cuánto espacio libre queda en disco. Escribe el resultado en `logs/monitoreo.log` (carpeta `logs` del proyecto de escritorio) y termina con `resultado=OK` o `resultado=ALERTA`. La tarea programada `Colorin-Salud` lo ejecuta cada 5 minutos.

Ejemplo de resultado con el backend apagado: `mysql=OK web_http=0 … disco_pct=86 resultado=ALERTA`. El umbral de disco por defecto es 85 % y se cambia con `-UmbralDiscoPct`.

## 3. Mantenimiento

### 3.1 Scripts de mantenimiento

| Script | Función |
|---|---|
| `respaldo.ps1` | Respaldo de `bd_colorin` con `mysqldump`, comprimido en `.zip` con su suma de control `.sha256`, en `C:\respaldos-colorin`. Conserva 14 días. |
| `probar-respaldo.ps1` | Restaura el respaldo más reciente en `bd_colorin_prueba` y compara los conteos de las tablas con la base real. |
| `restaurar.ps1` | Recuperación ante desastre: reemplaza los datos de una base con un respaldo. Verifica la suma SHA-256 y pide escribir `SI`. Con `-BaseDatos bd_colorin_prueba` se ensaya sin tocar la base real. |
| `limpiar-logs.ps1` | Borra los registros con más de 30 días; con `-Simular` solo muestra qué borraría. |
| `programar-tareas.ps1` | Registra las tareas programadas de Windows. |

### 3.2 Tareas programadas

| Tarea | Frecuencia |
|---|---|
| `Colorin-Respaldo` | Todos los días a las 2:00 a. m. |
| `Colorin-Salud` | Cada 5 minutos |
| `Colorin-LimpiezaLogs` | Domingos a las 3:00 a. m. |
| `Colorin-PruebaRestaur` | Domingos a las 4:00 a. m. |

Se registran con `.\programar-tareas.ps1` (se ejecutan ocultas) y se pueden activar o desactivar con `Enable-ScheduledTask` y `Disable-ScheduledTask`.

### 3.3 Mantenimiento del código

- **Dependencias:** Dependabot propone cada semana actualizaciones de Maven y de GitHub Actions.
- **Seguridad del código:** CodeQL analiza el repositorio en cada `push` y cada semana.
- **Pruebas:** el flujo `Pruebas Maven` ejecuta las 43 pruebas automáticas en cada `push`.

## 4. Despliegue

- **Con un solo script:** `levantar-sistema.ps1` (copiado junto a los dos proyectos, en `C:\ProyectosJava`) comprueba Java y MySQL, pide la contraseña de MySQL, inicia el backend web en el puerto 8080, comprueba la conexión a la base y abre el sistema de escritorio. `-Estado` muestra el estado y `-Detener` detiene el backend.
- **Con Docker:** el `Dockerfile` compila el backend con Maven (Java 21) y genera una imagen para ejecutarlo en el puerto 8080.
- **Credenciales:** la contraseña de la base no se guarda en el código. Se recibe por variable de entorno o por `application-local.properties` (excluido del repositorio).

## 5. Procedimientos

| Situación | Qué hacer |
|---|---|
| El backend no responde | Ejecutar `.\levantar-sistema.ps1 -Estado`; revisar `logs/backend-web.log`; reiniciar con `-Detener` y de nuevo `levantar-sistema.ps1`. |
| Alerta de salud | Leer `logs/monitoreo.log` del proyecto de escritorio para ver qué comprobación falló (MySQL, backend, base o disco). |
| Pérdida o daño de datos | Con el sistema detenido, restaurar el último respaldo con `restaurar.ps1`. Se ensaya antes en `bd_colorin_prueba`. |
| Disco casi lleno | Ejecutar `limpiar-logs.ps1` y revisar `C:\respaldos-colorin`. |
| Probar un respaldo | `.\probar-respaldo.ps1` y comparar los conteos en pantalla. |

## 6. Evidencias

- Estado del sistema tras `levantar-sistema.ps1`: *[pegar captura]*
- `/actuator/health` con `{"status":"UP"}`: *[pegar captura]*
- Carpeta `backend-web/logs` con la rotación de archivos: *[pegar captura]*
- Registro del backend con las últimas líneas: *[pegar captura]*
- `revisar-salud.ps1` con `resultado=ALERTA` (backend apagado): *[pegar captura]*
- Respaldo con `RESPALDO_OK` y carpeta `C:\respaldos-colorin` con el archivo nuevo creado por la tarea programada: *[pegar captura]*
- `restaurar.ps1` sobre `bd_colorin_prueba` con la comparación de datos (47 productos y 9 ventas en ambas bases): *[pegar captura]*
- Tareas programadas en estado `Ready` con su `NextRunTime`: *[pegar captura]*
- `limpiar-logs.ps1 -Simular`: *[pegar captura]*

## 7. Limitaciones

- La recuperación de contraseña escribe el código en el registro; no envía correo.
- Los contadores de bloqueo y de límites viven en memoria y se reinician con el backend.
- Las tareas programadas dependen de que el equipo esté encendido; con `-StartWhenAvailable` se ejecutan al volver a estar disponible.
- El Actuator no tiene autenticación; en un despliegue real se expondría solo en red interna.
