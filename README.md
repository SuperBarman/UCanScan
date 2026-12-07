# UCanScan — Aplicación Android

**Escanea, registra y controla.**

Aplicación Android de inventario multitienda desarrollada para **Desarrollo de Aplicaciones Móviles (DSY1105), Duoc UC**. Permite consultar productos y existencias de distintas sucursales, registrar movimientos de stock y revisar reportes y alertas. Utiliza servicios REST independientes para inventario y gestión de usuarios.

**Repositorio Android:** https://github.com/SuperBarman/UCanScan
**Repositorio backend:** https://github.com/SuperBarman/UCanScan-Backend

## Funcionalidades

- **Inicio de sesión real:** autenticación mediante `usuarios-service` desplegado en Render, con cuenta y rol almacenados en PostgreSQL.
- **Cuatro roles:** `ADMINISTRADOR`, `GERENTE`, `ENCARGADO_BODEGA` y `OPERADOR`. La navegación muestra opciones conforme al rol. La seguridad definitiva de cada operación debe comprobarse también en el servidor.
- **Administración de usuarios:** el administrador puede crear cuentas, listar usuarios y modificar sus roles. El registro libre está deshabilitado.
- **Mi perfil:** consulta y modificación del nombre; cierre de sesión.
- **Recuperación de contraseña:** código de respaldo generado desde el perfil, válido durante 30 días y de un solo uso. Se debe guardar antes de olvidar la contraseña; no se utiliza SMTP.
- **Inventario multitienda:** consulta de productos, existencias y stock mínimo mediante `inventario-service` y PostgreSQL en Neon.
- **Movimientos:** entradas, salidas y conteos físicos registrados contra Spring Boot; los cambios persisten en Neon.
- **Control y alertas:** detección de stock bajo y agotado, filtros por sucursal e historial de movimientos del servidor.
- **Reportes:** totales generales, alertas y existencias por sucursal, calculados con datos del servidor.
- **Escáner:** Google Code Scanner para códigos de barras; alternativa de ingreso manual.
- **Fotografía de evidencia:** selección de imagen del dispositivo mediante Android Photo Picker y vista previa. La fotografía no se sube automáticamente a Neon.
- **API REST pública externa:** consulta del precio de Bitcoin en USD mediante CoinGecko, desde la opción del administrador.
- **Interfaz:** Jetpack Compose, Material 3, navegación y animaciones.

## Arquitectura y tecnologías

- **Kotlin, Jetpack Compose, Material 3 y Navigation Compose:** interfaz Android.
- **MVVM:** `Screen → ViewModel → Repository/cliente Retrofit → API REST`.
- **Retrofit, Gson y corrutinas:** comunicación HTTP asíncrona.
- **Room / SQLite:** persistencia local, conservada como parte de la aplicación. **No sincroniza automáticamente** con Neon.
- **Spring Boot (Java 21):** dos microservicios desplegados por separado en Render.
- **PostgreSQL en Neon:** fuente principal del inventario compartido y de las cuentas de usuario, en bases de datos separadas.
- **JUnit:** pruebas unitarias; **JaCoCo** para el informe de cobertura.

### Servicios utilizados

| Servicio | URL base | Función |
|---|---|---|
| Inventario | `https://ucanscan-backend.onrender.com/` | Productos, stock, movimientos |
| Usuarios | `https://ucanscan-usuarios.onrender.com/` | Login, perfiles, roles, recuperación |
| CoinGecko | `https://api.coingecko.com/api/v3/` | Precio BTC/USD (API externa) |

Los servicios gratuitos de Render pueden entrar en reposo. La primera petición tras un periodo de inactividad puede demorar. Ante un timeout de un **POST** de movimiento, verificar el historial antes de repetirlo para evitar duplicaciones.

### Organización del código

```text
app/src/main/java/com/ucanscan/app/
├── data/
│   ├── local/        # Room: entidades, DAO, base de datos
│   └── remote/       # Retrofit y DTO de las APIs
├── model/            # Modelos de dominio y roles
├── navigation/       # Rutas y permisos visibles
├── repository/       # Acceso a datos
├── ui/
│   ├── components/   # Componentes reutilizables
│   ├── screens/      # Pantallas Compose
│   └── theme/        # Tema visual
└── viewmodel/        # Estado y lógica de presentación
```

## Requisitos

- Android Studio y SDK Android compatible con el proyecto.
- JDK y Gradle configurados mediante Android Studio y el wrapper `gradlew.bat`.
- Dispositivo o emulador con **Android 8.0 (API 26) o superior**.
- Conexión a Internet para consultar Render, Neon (a través de la API) y CoinGecko.
- Para escanear códigos, dispositivo compatible con Google Code Scanner / servicios de Google Play.
- Usuario previamente creado por un administrador para iniciar sesión. No se publican credenciales de prueba.

## Ejecutar en Android Studio

```powershell
git clone https://github.com/SuperBarman/UCanScan.git
cd UCanScan
.\gradlew.bat testDebugUnitTest
```

Abrir la carpeta del repositorio en Android Studio, sincronizar Gradle y ejecutar el módulo `app` en un dispositivo/emulador. La variante `debug` utiliza la URL HTTPS del inventario en Render; no necesita levantar PostgreSQL local para la demostración remota.

## Pruebas y cobertura

Ejecutar las pruebas unitarias:

```powershell
.\gradlew.bat testDebugUnitTest
```

Generar el informe de cobertura de la variante `debug`:

```powershell
.\gradlew.bat :app:createDebugUnitTestCoverageReport
```

Informe HTML: `app/build/reports/coverage/test/debug/index.html`.

**Evidencia del 7 de diciembre de 2026:** 23 pruebas unitarias ejecutadas, **0 fallas y 0 errores**, distribuidas entre Login, Control, Reportes, Validaciones de Cuenta, Roles, Permisos de Administrador y una prueba de ejemplo. Cinco conjuntos tenían al menos dos pruebas. JaCoCo informó **4 % de cobertura global de instrucciones** en esa medición; no se presenta como una cobertura del 80 %. El porcentaje global incluye pantallas Compose y otras clases fuera del alcance de muchas pruebas unitarias.

## APK firmado (release)

La versión final fue generada y probada en un **teléfono Android real**: se abrió, permitió iniciar sesión y consultó los datos remotos en Neon. La firma APK **V2** fue verificada con `apksigner`.

Para volver a generarla desde Android Studio: **Build → Generate Signed Bundle / APK → APK**, seleccionar el keystore existente, variante `release` y **Create**. La compilación `release` tiene la optimización desactivada debido a un cierre observado con la optimización anterior; esta corrección fue probada en el teléfono.

El archivo APK y la clave `.jks` de la entrega se conservan **fuera del repositorio**. No subir la clave privada, contraseñas, tokens ni códigos de recuperación a GitHub. Entregar los artefactos por el canal indicado por el docente.

## Alcance y limitaciones

- El inventario y sus movimientos compartidos proceden de PostgreSQL remoto; **Room es almacenamiento local y no replica automáticamente la nube**.
- La restricción de pantallas por rol en Android **no equivale a autorización del servidor**. `usuarios-service` protege sus operaciones administrativas, pero `inventario-service` todavía requiere autorización de operaciones por usuario/rol.
- El catálogo y las sucursales de demostración utilizan datos ficticios. No se afirma un CRUD completo de sucursales ni de todos los productos.
- La fotografía seleccionada como evidencia se previsualiza localmente, sin almacenamiento remoto asociado al movimiento.
- La recuperación de contraseña requiere un código de respaldo emitido anteriormente; no hay recuperación por correo.

## Equipo y organización

Proyecto académico del equipo:

- Mario Contreras
- Angelo Mora
- Lukas Riquelme

Se utilizó Git/GitHub con ramas de funcionalidad y revisión antes de integrar los cambios en `main`. La planificación y evidencias académicas se gestionan en los medios definidos por el equipo y el docente.

**Estado:** aplicación Android integrada funcionalmente con los servicios remotos, probada en compilación `release` firmada. Para los criterios de evaluación, consultar también el repositorio backend, las evidencias de pruebas y la entrega académica.
