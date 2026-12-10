# Finanzas para Estudiantes — versión web (pasos 1 y 2)

Misma lógica POO de la versión de escritorio; `Main` y `FrmFinanzas` (Swing) se reemplazaron por
Spring Boot + páginas HTML (Thymeleaf).

## Cómo ejecutarlo
Necesitas **JDK 21 o superior** y **Maven**.

- **NetBeans:** Archivo > Abrir proyecto > selecciona la carpeta `finanzas-web` (detecta el `pom.xml`) > Run.
- **Terminal:** `mvn spring-boot:run`

Luego abre http://localhost:8080

Sin configurar nada, trabaja **en memoria** (cada visitante tiene su propia sesión y sus datos
se pierden al cerrar el servidor). Para usar SQL Server define estas variables de entorno antes de ejecutar:

    DB_URL=jdbc:sqlserver://localhost:1433;databaseName=FinanzasDB;encrypt=false;
    DB_USER=sa
    DB_PASSWORD=<tu contraseña>

## Qué cambió respecto al proyecto de escritorio
| Antes (Swing) | Ahora (web) |
|---|---|
| `Main` (login con JOptionPane) | `login.html` + `POST /acceso` |
| `FrmFinanzas` pestaña 1 | `/movimientos` |
| `FrmFinanzas` pestaña 2 | `/planificacion` |
| `FrmFinanzas` pestaña 3 | `/resumen` |
| Validaciones y alertas dentro de la ventana | `web/ServicioFinanzas.java` (Java puro, sin Spring) |
| Contraseña escrita en `ConexionBD` | Variables de entorno `DB_URL`, `DB_USER`, `DB_PASSWORD` |

Las demás clases (`Estudiante`, `Cuenta`, `Transaccion`, `Ingreso`, `Gasto`, `Presupuesto`,
`MetaAhorro`, `GestorGenerico`, DAO, etc.) están **sin modificar**.

## Pendiente (pasos 3 y 4)
- Si usas SQL Server, `DAOTransaccionImpl.listar()` carga **todas** las transacciones: faltaría una columna
  `id_estudiante` para separar a los usuarios.
- Guardar metas y presupuestos en la base de datos.
- Base de datos en la nube (PostgreSQL) y despliegue en Render/Railway.

## Despliegue en Render (Docker)
1. Sube esta carpeta a un repositorio de GitHub (el `pom.xml` debe quedar en la raíz del repo).
2. En render.com: New + > Web Service > conecta el repositorio.
3. Language: **Docker** (lo detecta solo). Instance type: **Free**. No hace falta ninguna variable de entorno.
4. Create Web Service. Al terminar el build te da una URL `https://...onrender.com`.
