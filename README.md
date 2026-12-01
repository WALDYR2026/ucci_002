# LABORATORIO 01 — SWEBOK RESTAURANTE (DESKTOP + CI)

## Alcance
Este proyecto **no es el sistema web completo**. Implementa solamente **Registro de pedidos** con Java 21, Swing, JDBC y MySQL, según el PDF académico. Permite escoger mesa, plato y cantidad, calcular presupuesto, registrar cabecera y detalles con transacción, y conservar fecha/hora. Cocina, tablets, facturación, API y roles se reservan para el laboratorio web posterior.

## Requisitos
- Java JDK 21, Maven 3.9+, VS Code con Extension Pack for Java, Git y MySQL 8.
- Crear la base ejecutando `sql/01_schema.sql` en Workbench (por defecto puerto 3307).
- Contraseña MYSQL mediante variable de entorno; **no incluirla en Git**.

## Instalar / ejecutar (PowerShell VS Code)
```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="3307"
$env:DB_NAME="restaurante_lab"
$env:DB_USER="root"
$env:DB_PASSWORD="SU_CLAVE"
mvn clean test
mvn exec:java
```
Si `mvn` requiere ruta completa: `& "C:\ruta\apache-maven\bin\mvn.cmd" clean test`. No se incluye Maven Wrapper.

## Pruebas
```powershell
mvn clean test             # JUnit, no necesita MySQL
$env:DB_TEST_ENABLED="true"
mvn clean verify           # JUnit y pruebas JDBC contra MySQL existente
mvn pmd:pmd               # informe de análisis estático
```
JaCoCo: `target/site/jacoco/index.html`. Surefire: `target/surefire-reports`. Failsafe: `target/failsafe-reports`. La cobertura no demuestra corrección por sí sola. Las pruebas de integración se omiten si `DB_TEST_ENABLED` no es `true`.

## Casos de prueba del PDF
CP01 (2 pollos → S/ 50); CP02 (2 pollos + 1 jugo → S/ 58); CP03 (cantidad cero); CP04 (cantidad negativa); CP05 (precio negativo); CP06 (pedido vacío); CP07 (mesa inexistente); CP08 (guardar cabecera/detalles); CP09 (rollback si falla un plato); CP10 (fecha/hora no nula). Las pruebas automatizan estas reglas; CP09 comprueba el rollback cuando falla la validación del plato antes de insertar, no una falla forzada después de insertar la cabecera. Una prueba avanzada debe inyectar una falla después de persistir la cabecera para verificar rollback real de escritura parcial.

## Organización Git
Ramas permanentes `main` (estable), `develop` (integración). Ramas temporales `feature/validaciones`, `feature/interfaz`, `feature/persistencia`, `feature/pruebas`, `feature/ci` y `feature/documentacion`. La rama `develop` se integra mediante Pull Requests solo tras CI verde. GitHub no sincroniza automáticamente carpetas locales.

### Jefe de equipo crea repositorio vacío y publica código
```powershell
git init
git branch -M main
git add .
git commit -m "chore: inicio laboratorio restaurante"
git remote add origin https://github.com/USUARIO/restaurante-swebok.git
git push -u origin main
git switch -c develop
git push -u origin develop
```
Si GitHub se creó con README, debe clonar primero y copiar los archivos dentro de ese clon (sin copiar otra carpeta .git).

### Integrante clona y crea su rama
```powershell
git clone https://github.com/USUARIO/restaurante-swebok.git
cd restaurante-swebok
git fetch origin
git switch -c develop --track origin/develop
git switch -c feature/validaciones
# editar, probar, publicar
git add .
git commit -m "test: validar cantidades"
git push -u origin feature/validaciones
```
Crear Pull Request: `feature/validaciones` → `develop`. Configurar protección de ramas y CI requerido cuando el repositorio permita esas funciones.

### Actualización de develop
```powershell
git fetch origin
git switch develop
git pull --ff-only origin develop
```
Después, integrar `develop` en la rama feature individual mediante `git merge develop` o rebase con cuidado. No hacer `git pull` ciegamente con cambios sin guardar.

## Evidencia académica
1. Diagrama de clases Pedido, DetallePedido, PedidoService y PedidoDAO.
2. Captura del formulario y pedido # generado.
3. `SELECT * FROM pedido; SELECT * FROM detalle_pedido;`
4. Captura del log de GitHub Actions verde.
5. Ejemplo de cambio intencional `precio.multiply(...)` → `precio.add(...)` en rama de prueba, CI rojo; restaurar multiplicación, CI verde. **Nunca fusionar la falla**.
6. Informe JaCoCo y PMD, interpretación crítica (no inventar valores).

## Notas de calidad
La interfaz maneja tareas JDBC mediante SwingWorker para no bloquear el hilo gráfico. `PedidoDAO` usa PreparedStatement, try-with-resources, rollback y genera valores de fecha/hora. El precio final se consulta en la BD para no confiar en valores del formulario. Este es un prototipo docente, no producto listo para explotación comercial.
