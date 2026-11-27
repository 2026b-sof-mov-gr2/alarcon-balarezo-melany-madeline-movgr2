# Policomedor · CRUD en memoria (Taller 05)

App Android en **Kotlin + Jetpack Compose + Material 3** para consultar mesas libres, reservar y pedir el almuerzo del bar.

Autora: Melany Alarcón · Escuela Politécnica Nacional

## CRUD de platos

Se abre desde **Menú → Gestionar platos**.

| Operación | Cómo se hace | Componente |
|---|---|---|
| Create | Botón flotante "Nuevo plato" | `ExtendedFloatingActionButton`, `OutlinedTextField` |
| Read | Lista de platos | `LazyColumn` |
| Update | Tocar un plato | `OutlinedTextField` (mismo formulario) |
| Delete | Mantener presionado un plato | `AlertDialog` + `Toast.makeText` |

Los datos viven **en memoria** (`StateFlow`): sobreviven al girar el teléfono y se reinician si se cierra el proceso de la app. No hay base de datos ni servidor.

## Pantallas

Inicio, Mesas, Reserva, Menú, Detalle del plato y Pedido, más Gestión de platos y Formulario.

## Arquitectura

`UI (Compose) → PoliViewModel → PoliRepositorio`

```
app/src/main/java/ec/edu/epn/policomedor/
├── data/            modelos, validación y repositorio en memoria
└── ui/
    ├── theme/       PoliTheme
    ├── components/  PlatoCard y barras
    ├── navigation/  PoliNavHost
    └── screens/     las pantallas
```

## Cómo ejecutar

1. Abrir la carpeta en Android Studio y esperar la sincronización de Gradle.
2. Elegir un emulador o teléfono con Android 8.0 (API 26) o superior.
3. Pulsar **Run**.

Pruebas del CRUD: `./gradlew testDebugUnitTest`

## Diferencias con el diseño

- Las fotos se cargan con `Image` desde la app (no con Coil), porque el taller pide no usar librerías de terceros.
- Se usa la tipografía del sistema.
- Se añadieron las pantallas de gestión y formulario para el CRUD.
- "En tiempo real" es parte del diseño: los datos son de ejemplo.
