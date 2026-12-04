# ▲ Musa · Tu guía mística por el museo

Aplicación móvil para Android desarrollada con **Kotlin** y **Jetpack Compose** como proyecto de la asignatura *Aplicativos Móviles*.

## 1. Negocio

**Musa** es un museo que reúne pintura, escultura y arqueología del mundo. Su identidad visual es mística e inspirada en la estética de fantasía de *The Legend of Zelda*: piedra de templo, azul Sheikah, oro antiguo y tipografía con serif.

## 2. Objetivo de la aplicación

Mejorar la experiencia del visitante, facilitando el descubrimiento, la comprensión y la exploración de las obras y exposiciones. La app no es solo un catálogo digital: funciona como un **acompañante interactivo durante la visita**.

El visitante puede:

- Descubrir las obras por categorías.
- Consultar fotografías e información como autor, época, técnica y contexto histórico.
- Leer curiosidades y datos interesantes de cada obra.
- Guardar sus obras favoritas.
- Reservar su visita en un horario específico.
- Crear un perfil, iniciar sesión o ingresar como invitado.
- Diseñar recorridos personalizados por las obras del museo.

## 3. Pantallas

La navegación se implementa con **Navigation Compose** (`NavController` y `NavHost`) y una barra inferior de cinco pestañas, más una ficha de detalle.

| Pantalla | Propósito |
|---|---|
| **Inicio** | Bienvenida, curiosidad del día, categorías tocables y carrusel de obras. Muestra la reserva confirmada si existe. |
| **Explorar** | Lista de obras con buscador por título o autor y filtro por categoría. |
| **Favoritas** | Obras marcadas con ♥ por el perfil activo. |
| **Mi ruta** | Creación, consulta, edición, archivado y eliminación de recorridos personalizados. |
| **Reservar** | Selección de horario con cupos, número de visitantes y pase de confirmación. |
| **Ficha de la obra** | Fotografía, autor, época, técnica, categoría, ubicación, contexto histórico y curiosidad. |

## 4. Funcionalidades interactivas

### Perfiles y sesiones

La aplicación permite crear usuarios con nombre, usuario y contraseña, iniciar sesión con credenciales existentes o ingresar como invitado. Favoritos, rutas y reservas se relacionan con el perfil activo mediante `userId`, por lo que cada usuario consulta sus propios datos.

### Funcionalidad trabajada en clase

**Búsqueda y cantidades (visitantes).**
- En *Explorar*, el visitante busca obras por título o autor y la lista se filtra en tiempo real.
- En *Reservar*, aumenta y disminuye la cantidad de visitantes con los botones **+** y **-**. El máximo depende de los cupos del horario elegido.
- La reserva confirmada se muestra en otra pantalla (*Inicio*).

### Funcionalidades nuevas

**1. Reliquias favoritas.**
Cada obra tiene un botón ♡ / ♥ que la agrega o la quita de favoritos. El estado se guarda en Room y las obras aparecen en *Favoritas*. El contador se actualiza en la barra inferior.

**2. Filtrar por categorías.**
Chips seleccionables (Pintura, Escultura, Arqueología y Cultura popular, además de "Todas") filtran las obras por categoría. Se combinan con la búsqueda por texto. Las categorías del *Inicio* también llevan directamente a *Explorar* con el filtro aplicado.

**3. Reservas con cupos globales.**

Las reservas pertenecen a cada usuario, pero los cupos se descuentan globalmente para evitar que dos perfiles ocupen el mismo cupo. Cancelar una reserva libera la disponibilidad.

**4. Mi ruta.**

Permite crear recorridos con nombre, modo (*Esencia*, *Contrastes* o *Tiempo*) y obras asociadas. Las obras se seleccionan en miniCards verticales con imagen, nombre y checkbox. Las rutas se pueden consultar, editar, archivar, buscar y eliminar.

**5. Estadísticas e historial.**

La pestaña *Mi ruta* muestra rutas activas, rutas archivadas y visitas confirmadas. También permite alternar entre rutas activas e historial y buscar por nombre, modo u obra.

### Extra: reserva por horarios

El visitante elige un horario con cupos disponibles (hay uno agotado), define cuántas personas asistirán y confirma. La app muestra un pase de reserva que puede cancelarse.

## 5. Capturas de pantalla

| Inicio | Explorar | Ficha de la obra |
|:---:|:---:|:---:|
| ![Inicio](docs/screenshots/inicio.png) | ![Explorar](docs/screenshots/explorar.png) | ![Ficha](docs/screenshots/ficha.png) |

| Favoritas | Reservar | Reserva confirmada |
|:---:|:---:|:---:|
| ![Favoritas](docs/screenshots/favoritas.png) | ![Reservar](docs/screenshots/reservar.png) | ![Pase](docs/screenshots/pase.png) |

## 6. Arquitectura y conceptos aplicados

- **MVVM:** la UI observa estados desde `MuseoViewModel`; las operaciones no acceden directamente a Room.
- **Repository pattern:** `MuseoRepository` centraliza las operaciones de datos.
- **Room:** entidades, DAO, base de datos y migraciones para usuarios, favoritos, reservas y rutas.
- **StateFlow y Flow:** observación reactiva de sesión, datos por usuario y cupos globales.

- **Layouts y modificadores:** `Column`, `Row`, `Box`, `Spacer`, `padding`, `fillMaxWidth`, entre otros.
- **Material 3:** `Scaffold`, `TopAppBar`, `NavigationBar`, `Card`, `Button`, `OutlinedButton`, `OutlinedTextField`.
- **Listas dinámicas:** `LazyColumn` y `LazyRow`, generadas a partir de colecciones de datos.
- **Data classes:** `Obra`, `Category`, `Horario` y entidades Room.
- **Composables reutilizables:** `ArtworkSelectorCard`, `ObraCard`, `FeaturedCard`, `CategoryBadge`, `QuantitySelector`, `FavoriteButton`, `InfoRow` y `HorarioCard`.
- **Estado y eventos:** estado de sesión y datos persistentes en el ViewModel; estado de formulario local en Compose.
- **Tema personalizado:** `Color.kt`, `Theme.kt` y `Type.kt`.

## 7. Estructura del proyecto (arquitectura MVVM)

```
app/src/main/java/com/example/myapplication/
├── MainActivity.kt              # Arranca la app (setContent)
├── Routes.kt                    # Rutas de navegación
├── model/                       # MODELO: clases de dominio (Obra, Horario, Category, Comentario, ObraMet)
├── data/                        # MODELO: fuentes de datos
│   ├── MuseumData.kt            # Catálogo estático: obras, categorías, horarios y términos de búsqueda en The Met
│   ├── local/                   # Room: entidades, DAO, base de datos y migraciones
│   ├── remote/                  # Retrofit: MockAPI (comentarios) y The Met (colección)
│   └── repository/              # Repositorios: único punto de acceso a Room, MockAPI y The Met
├── viewmodel/                   # VIEWMODEL: estado y lógica de negocio (sin componentes de Compose)
│   ├── MuseoViewModel.kt        # Sesión, favoritos, cupos de reservas, rutas y fotos por usuario
│   ├── CatalogoViewModel.kt     # Búsqueda, filtro por categoría y obra seleccionada
│   ├── VisitaViewModel.kt       # Contador de pasos de la visita
│   ├── ComentarioViewModel.kt   # CRUD remoto de opiniones
│   └── MetViewModel.kt          # Consulta a The Met con estados de carga, vacío y error
├── sensors/
│   └── SensorReader.kt          # Lectura de sensores con ciclo de vida (Compose)
├── camera/
│   └── CameraPanel.kt           # Vista previa y captura con CameraX
└── ui/                          # VISTA: muestra el estado y envía eventos
    ├── navigation/
    │   └── MusaNavHost.kt       # Conecta ViewModels con pantallas y gestiona la navegación
    ├── screens/                 # Pantallas (reciben estado y callbacks)
    ├── components/              # Componentes reutilizables (visita, The Met, fotos, opiniones...)
    └── theme/                   # Colores, tipografía y tema
```

### Flujo de datos

1. La **View** (Compose) observa los `StateFlow` de los ViewModels con `collectAsState()`.
2. Las acciones del usuario (tocar, escribir, confirmar) llaman funciones del ViewModel.
3. El **ViewModel** aplica la lógica (validaciones, cupos, filtros, cálculo de pasos) y llama a los repositorios.
4. Los **repositorios** deciden si los datos vienen de Room, de MockAPI o de The Met, y los convierten en modelos de la app.

Las pantallas no consultan Room ni Retrofit directamente, y los ViewModels no usan componentes de Compose.

## 8. Cómo ejecutar el proyecto

1. Clona el repositorio:

   ```bash
   git clone https://github.com/ZXemmp/Musa.git
   ```

2. Abre la carpeta en **Android Studio** y espera a que Gradle sincronice.
3. Configura la URL de MockAPI (ver sección 9).
4. Ejecuta la app en un emulador o en un teléfono físico con **Run**.

El contador de pasos necesita un teléfono físico: la mayoría de emuladores no simulan ese sensor.

## 9. Evolución del proyecto (Tercer corte)

Musa conserva las funciones de los cortes anteriores y añade integración con servicios externos, un sensor, la cámara y robustez.

| Requisito | Implementación |
|---|---|
| **API propia — CRUD remoto** | `ComentarioApiService` (GET, POST, PUT, DELETE) sobre **MockAPI**, con `ComentarioRepository` y `ComentarioViewModel`. Las opiniones aparecen en la ficha de cada obra. |
| **Segunda API — consulta externa** | **The Met Open Access** (colección del Metropolitan Museum de Nueva York, sin clave). Busca obras relacionadas con cada pieza de Musa y muestra artista, fecha, medio y enlace a la ficha oficial. La búsqueda usa `public/collection/v1.1/search`, porque la v1 fue retirada el 1 de octubre de 2026. Maneja carga, sin resultados, error con reintento y obras individuales que fallan. |
| **Room funcional** | Favoritos, reservas, rutas, usuarios y fotos persisten en `musa.db` (versión 4, con migraciones). |
| **Inicio de sesión y multiusuario** | Login local con usuarios de prueba. Favoritos, rutas, reservas, fotos y autoría de opiniones dependen del usuario activo. |
| **Sensor físico con propósito** | **Contador de pasos** (`TYPE_STEP_COUNTER`). Al iniciar una visita mide los pasos y la distancia aproximada (0,75 m por paso) mientras la visita está activa. Pide el permiso de actividad física en Android 10 o superior y avisa si el teléfono no tiene el sensor. El sensor solo escucha durante la visita. |
| **Cámara y fotografía recuperable** | Desde la ficha de una obra se toma una foto con CameraX. Se guarda en el almacenamiento de la app, se asocia a la obra y al usuario en Room y sigue disponible al reiniciar. |
| **Robustez** | Estados de carga, listas vacías, errores de red con reintento, validación de formularios, bloqueo de envíos duplicados, limpieza de datos al cambiar de usuario, permisos denegados, sensores no disponibles y liberación de sensor y cámara al salir de la pantalla. |

### Configurar la API propia (MockAPI)

1. Crea un proyecto en [mockapi.io](https://mockapi.io).
2. Crea el recurso **`comentarios`** con este esquema (los nombres deben coincidir exactamente):

   | Campo | Tipo |
   |---|---|
   | `obraId` | String |
   | `userId` | String |
   | `autor` | String |
   | `texto` | String |
   | `calificacion` | Number |

   MockAPI agrega `id` automáticamente.

3. En `app/src/main/java/com/example/myapplication/data/remote/RetrofitClient.kt`, configura la URL **base** del proyecto. Debe terminar en `/` y **no** incluir `/comentarios`, porque la app lo agrega sola:

   ```kotlin
   private const val MUSA_API_URL = "https://6b121650346a7b14ea74a3f8.mockapi.io/MusaZX/"
   ```

   Para comprobar que el recurso responde, abre `https://6b121650346a7b14ea74a3f8.mockapi.io/MusaZX/comentarios` en el navegador. Debe mostrar una lista JSON.

Sin esta configuración, la sección de opiniones muestra un error con botón *Reintentar*; el resto de la app funciona igual.

### Usuarios de prueba

| Usuario | Contraseña | Nombre |
|---|---|---|
| `ana` | `ana123` | Ana Torres |
| `carlos` | `carlos123` | Carlos Ruiz |
| `usuario` | `usuario` | Usuario |

### Cómo probar (guion para la demostración)

1. **Segunda API (The Met):** abre una obra con *Ver ficha* y baja hasta *Más en The Met*. Verás obras relacionadas de la colección de Nueva York. Pulsa *Ver en The Met* para abrir la ficha oficial. Con el modo avión activo, la sección muestra el error con *Reintentar*.
2. **Sensor de pasos:** en *Inicio*, pulsa *Iniciar visita*, acepta el permiso y camina. Los pasos y los metros aumentan. Pulsa *Finalizar visita* para detener la medición.
3. **CRUD remoto:** en la ficha de una obra, baja a *Opiniones de visitantes*, publica una opinión, edítala y elimínala. Cada cambio queda en MockAPI.
4. **Cámara:** en la ficha, pulsa *Tomar foto de esta obra*, concede el permiso y captura. Cierra la app, vuelve a abrirla y comprueba que la foto sigue en *Mis fotos de esta obra*.
5. **Multiusuario:** entra como `ana`, marca favoritas, crea una ruta y haz una reserva. Pulsa *Salir*, entra como `carlos` y comprueba que no aparecen esos datos.
6. **Cupos compartidos:** reserva un horario con `ana`. Al entrar con `carlos`, los cupos aparecen descontados.
7. **Sin internet:** con el modo avión activo siguen funcionando favoritas, rutas, reservas, fotos y el contador de pasos. Las secciones que dependen de la red muestran mensajes de error.

### Permisos y configuración

- `INTERNET`: MockAPI y The Met.
- `CAMERA`: fotografías de obras (se solicita en tiempo de ejecución).
- `ACTIVITY_RECOGNITION`: contador de pasos en Android 10 o superior (se solicita al iniciar una visita).
- `uses-feature` de cámara y contador de pasos con `required="false"`, para instalar la app en equipos sin esos componentes.

## 10. Autor

- **Nombre:** Emmanuel Parra Ocampo
- **Asignatura:** Desarrollo de Aplicativos Móviles
- **Tecnología:** Kotlin y Jetpack Compose
