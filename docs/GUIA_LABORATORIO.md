# Guía del laboratorio SWEBOK

| Tema | Actividad | Evidencia |
|---|---|---|
| Diseño de construcción | Inspeccionar clases, MVC simplificado y DAO | Diagrama de clases |
| Lenguajes de construcción | Comparar Java, Swing, SQL y JDBC | Capturas y código |
| Estrategia de pruebas | Estudiar CP01–CP10 | Matriz de pruebas |
| Herramientas de pruebas | Ejecutar Maven JUnit JaCoCo PMD | XML/HTML y GitHub Actions |
| Reutilización | `DetallePedido.calcularImporte()` y `PedidoService` | Uso compartido y pruebas |
| Calidad | Analizar excepciones, límites, transacciones, complejidad | Reflexión y acciones |

## Actividad CI colaborativo
1. Jefe crea GitHub y entrega permisos. Cada integrante clona una sola vez.
2. Mantener `main` estable y `develop` para integración; rama `feature/*` individual.
3. Una persona modifica el cálculo de importe y añade/ejecuta la prueba; abrir PR y observar fallo.
4. Restaurar cálculo, volver a probar y revisar PR antes de fusionar.
5. Actualizar `develop` en todos los clones después del merge.
6. Entregar evidencias de commits, PR, Actions y reportes.

## Diferencia con laboratorio 02
En el segundo laboratorio, conservar `model` y `service`; sustituir Swing por una vista responsive en tablet y agregar Spring Boot, API y JPA.
