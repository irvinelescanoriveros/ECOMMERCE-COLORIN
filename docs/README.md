# Documentación – E-commerce Ferretería Colorín

Este directorio reúne la documentación técnica y de soporte del sistema web de Ferretería Colorín, desarrollado con Java y Spring Boot.

El proyecto permite consultar el catálogo de productos, administrar cuentas de clientes y registrar pedidos en línea. Comparte la base de datos MySQL `bd_colorin` con el sistema de escritorio, aunque ambos proyectos mantienen repositorios y responsabilidades independientes.

## 1. Pruebas

| Documento | Descripción |
|---|---|
| [Informe de pruebas](pruebas/informe_pruebas.md) | Estrategia de pruebas, pruebas automáticas con JUnit 5, pruebas manuales, resultados e integración continua con GitHub Actions. |

## 2. Seguridad

| Documento | Descripción |
|---|---|
| [Informe de seguridad](seguridad/informe_seguridad.md) | Controles de seguridad implementados, protección de cuentas y sesiones, validaciones, cabeceras HTTP, riesgos identificados y resultados de OWASP ZAP. |

### Evidencias de OWASP ZAP

- [Análisis inicial](seguridad/zap-antes.html)
- [Análisis de ataque](seguridad/zap-ataque.html)
- [Análisis posterior a las correcciones](seguridad/zap-ataque-despues.html)

## 3. Monitoreo y mantenimiento

| Documento | Descripción |
|---|---|
| [Monitoreo y mantenimiento](monitoreo_mantenimiento.md) | Estado del backend mediante Spring Boot Actuator, registros, revisión de salud, respaldo, restauración, tareas programadas y procedimientos de mantenimiento. |

## 4. Repositorios relacionados

El sistema web comparte la base de datos `bd_colorin` con el sistema de escritorio de Ferretería Colorín.

- [Repositorio del sistema web](https://github.com/irvinelescanoriveros/ECOMMERCE-COLORIN)
- [Repositorio del sistema de escritorio](https://github.com/irvinelescanoriveros/FERRETERIA-COLORIN)

La documentación de respaldo y restauración de la base de datos se encuentra en el repositorio de escritorio, ya que sus procedimientos cubren ambos sistemas.

---

**Proyecto:** E-commerce Ferretería Colorín  
**Tecnología principal:** Java y Spring Boot  
**Base de datos:** MySQL (`bd_colorin`)
