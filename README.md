# RecetasRetrofit

Aplicación Android didáctica para aprender a consumir una API REST con
**Retrofit 2**, **Kotlin**, **Jetpack Compose** y una arquitectura **MVVM**.
La aplicación permite explorar categorías, subcategorías y recetas, consultar
el detalle de una receta y gestionar favoritos con una cuenta de usuario.

El objetivo principal es que el código sirva como ejemplo para construir otra
app que consuma una API diferente. La aplicación Android no se conecta
directamente a la base de datos: envía peticiones HTTP a una API, y es esa API
la que se comunica con la base de datos.

## Contenidos

- [RecetasRetrofit](#recetasretrofit)
  - [Contenidos](#contenidos)
  - [Qué aprenderás](#qué-aprenderás)
  - [Tecnologías](#tecnologías)
  - [Requisitos y ejecución](#requisitos-y-ejecución)
  - [Cómo está organizado el proyecto](#cómo-está-organizado-el-proyecto)
  - [Arquitectura y flujo de datos](#arquitectura-y-flujo-de-datos)
  - [Cómo se conecta Retrofit a la API](#cómo-se-conecta-retrofit-a-la-api)
    - [1. Configuración de la instancia](#1-configuración-de-la-instancia)
    - [2. Contrato de endpoints](#2-contrato-de-endpoints)
    - [3. Peticiones `suspend` y corrutinas](#3-peticiones-suspend-y-corrutinas)
  - [Modelos y JSON](#modelos-y-json)
  - [Estado observable con StateFlow](#estado-observable-con-stateflow)
  - [Navegación y pantallas](#navegación-y-pantallas)
  - [Recorrido de una petición, paso a paso](#recorrido-de-una-petición-paso-a-paso)
  - [Adaptar el proyecto a otra API](#adaptar-el-proyecto-a-otra-api)
    - [Paso 1: definir los modelos de la nueva API](#paso-1-definir-los-modelos-de-la-nueva-api)
    - [Paso 2: describir los endpoints](#paso-2-describir-los-endpoints)
    - [Paso 3: configurar el servicio Retrofit](#paso-3-configurar-el-servicio-retrofit)
    - [Paso 4: crear el estado y la operación en el ViewModel](#paso-4-crear-el-estado-y-la-operación-en-el-viewmodel)
    - [Paso 5: observar el estado desde Compose](#paso-5-observar-el-estado-desde-compose)
    - [Paso 6: verificar la integración](#paso-6-verificar-la-integración)
  - [Material complementario](#material-complementario)

## Qué aprenderás

Al estudiar y modificar el proyecto podrás practicar cómo:

1. Definir modelos Kotlin que representen los datos que devuelve una API.
2. Describir operaciones HTTP con anotaciones de Retrofit.
3. Configurar una instancia de Retrofit y un convertidor JSON.
4. Ejecutar operaciones `suspend` dentro de corrutinas asociadas al ciclo de
   vida de un `ViewModel`.
5. Exponer datos desde el `ViewModel` usando `StateFlow`.
6. Observar esos datos en Compose y actualizar la interfaz automáticamente.
7. Navegar entre pantallas y comunicar interacciones mediante callbacks.
8. Enviar parámetros en la ruta y objetos en el cuerpo de peticiones.
9. Tratar respuestas HTTP, errores de conexión, formularios y acciones de
   usuario.

## Tecnologías

El módulo `app` utiliza:

- **Kotlin** y **Android SDK**.
- **Jetpack Compose** y Material 3 para la interfaz.
- **Navigation Compose** para la navegación.
- **ViewModel** y `viewModelScope` para lógica ligada a la pantalla y
  corrutinas.
- **Kotlin Coroutines** y **StateFlow** para trabajo asíncrono y estado.
- **Retrofit 2.11.0** para las peticiones HTTP.
- **Gson Converter 2.11.0** para convertir JSON en objetos Kotlin.
- **Coil 2.7.0** para cargar imágenes remotas en Compose.
- **JUnit** y AndroidX Test para las pruebas de ejemplo.

Las versiones y dependencias se configuran principalmente en
[`gradle/libs.versions.toml`](gradle/libs.versions.toml) y
[`app/build.gradle.kts`](app/build.gradle.kts). La aplicación compila con
`compileSdk = 37`, tiene `minSdk = 24` y configura compatibilidad Java 11.

## Requisitos y ejecución

Necesitas Android Studio con soporte para la versión de Android Gradle Plugin
del proyecto, un JDK compatible y un emulador o dispositivo Android con acceso
a Internet.

1. Clona o descarga este repositorio y ábrelo en Android Studio.
2. Espera a que Gradle sincronice las dependencias.
3. Ejecuta la configuración `app` sobre un emulador o dispositivo.

También se puede compilar desde la raíz del proyecto:

```bash
./gradlew :app:assembleDebug
```

En Windows:

```bat
gradlew.bat :app:assembleDebug
```

La app usa la API configurada en
[`WebAccess.kt`](app/src/main/java/net/azarquiel/recetasretrofit/service/WebAccess.kt).
Para que funcione, ese servidor debe estar disponible desde el dispositivo o
emulador. En un emulador, `localhost` normalmente se refiere al propio
emulador, no al ordenador anfitrión; para una API local hay que configurar una
dirección alcanzable desde el emulador.

## Cómo está organizado el proyecto

El código Kotlin se encuentra bajo
`app/src/main/java/net/azarquiel/recetasretrofit/`:

```text
model/
    Entities.kt              Modelos de dominio y respuesta JSON
navigation/
    AppNavigation.kt         Rutas y NavHost de Compose
screens/
    CategoriasScreen.kt      Categorías, login y registro
    SubcategoriasScreen.kt   Subcategorías
    RecetasScreen.kt         Listado de recetas y favoritos
    DetailScreen.kt          Detalle, ingredientes, pasos y favorito
service/
    RecetasService.kt        Contrato de endpoints Retrofit
    WebAccess.kt             Configuración y creación del servicio
view/
    MainActivity.kt          Entrada de la app y creación del contenido Compose
viewmodel/
    MainViewModel.kt         Peticiones, estado y lógica de presentación
```

Los recursos Android, como el manifiesto, colores y nombre de la app, están
bajo `app/src/main/`. El proyecto todavía contiene pruebas de plantilla en
`app/src/test/` y `app/src/androidTest/`.

## Arquitectura y flujo de datos

La separación principal sigue el patrón **MVVM**:

| Parte | Responsabilidad en este proyecto |
|---|---|
| **Model** | `Entities.kt` contiene las estructuras de datos para categorías, recetas, usuarios y respuestas. |
| **View** | Las funciones `@Composable` dibujan las pantallas, leen el estado y envían eventos al `ViewModel`. |
| **ViewModel** | `MainViewModel` inicia las operaciones de red, transforma las respuestas y publica el estado que necesita la interfaz. |
| **Service** | `RecetasService` define las operaciones HTTP; `WebAccess` construye la instancia Retrofit. |

El recorrido general es:

```text
Acción en Compose
      │
      ▼
Pantalla llama a MainViewModel
      │
      ▼
viewModelScope.launch { servicio Retrofit }
      │
      ▼
API REST ── HTTP/JSON ── Retrofit y Gson
      │
      ▼
MainViewModel actualiza StateFlow
      │
      ▼
Compose observa el StateFlow y recompone la interfaz
```

La pantalla no realiza directamente las llamadas HTTP. Tampoco se utiliza una
base de datos local en esta app de ejemplo. La base de datos está detrás del
servidor de la API.

## Cómo se conecta Retrofit a la API

### 1. Configuración de la instancia

[`WebAccess.kt`](app/src/main/java/net/azarquiel/recetasretrofit/service/WebAccess.kt)
centraliza la URL base, el convertidor JSON y la creación de la implementación
del servicio:

```kotlin
object WebAccess {
    const val BASE_URL = "https://servidor.example/api/"

    val recetasService: RecetasService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RecetasService::class.java)
    }
}
```

El ejemplo anterior muestra la forma general; la URL real del proyecto está
configurada como:

```text
http://www.ies-azarquiel.es/paco/apirecetas/
```

La barra `/` al final de `baseUrl` es importante. Retrofit combina esa URL con
las rutas declaradas en las anotaciones del servicio. Por ejemplo,
`@GET("categorias")` construye la ruta `.../apirecetas/categorias`.

`by lazy` crea el servicio cuando se necesita por primera vez y reutiliza esa
instancia después. `GsonConverterFactory` convierte automáticamente JSON a
los tipos Kotlin especificados en las funciones del servicio, y serializa los
cuerpos de petición cuando corresponda.

### 2. Contrato de endpoints

[`RecetasService.kt`](app/src/main/java/net/azarquiel/recetasretrofit/service/RecetasService.kt)
describe la API mediante funciones `suspend` y anotaciones:

| Operación | Método y ruta declarados | Uso |
|---|---|---|
| Categorías | `GET categorias` | Cargar categorías. |
| Todas las subcategorías | `GET subcategorias` | Endpoint declarado en el servicio. |
| Subcategorías de categoría | `GET categoria/{idcategoria}/subcategorias` | Filtrar por categoría. |
| Recetas de subcategoría | `GET subcategoria/{idsubcategoria}/recetas` | Cargar recetas. |
| Ingredientes | `GET receta/{idreceta}/ingredientes` | Detalle de ingredientes. |
| Pasos | `GET receta/{idreceta}/pasos` | Instrucciones de preparación. |
| Inicio de sesión | `POST login` | Enviar credenciales. |
| Registro | `POST registro` | Enviar datos del usuario. |
| Favoritos de usuario | `GET usuario/{idusuario}/favoritos` | Consultar favoritos. |
| Añadir favorito | `POST favorito` | Crear la relación usuario-receta. |
| Eliminar favorito | `DELETE favorito` | Eliminar la relación; envía cuerpo. |
| Crear receta | `POST receta` | Endpoint declarado en el servicio. |

`@GET`, `@POST` y `@HTTP` indican el método HTTP y la ruta relativa a la URL
base. `@Path("idreceta")` inserta el valor del parámetro en la ruta. `@Body`
serializa el objeto como cuerpo JSON.

Por ejemplo, `login` envía un `Usuario` en el cuerpo de la petición. Con los
modelos actuales, Gson serializa sus propiedades `nick` y `pass` como JSON:

```json
{
  "nick": "alumno",
  "pass": "ejemplo"
}
```

No uses credenciales reales en ejemplos, capturas o repositorios públicos.
`@HTTP(method = "DELETE", ..., hasBody = true)` se utiliza para declarar el
`DELETE` de favoritos porque ese endpoint recibe el objeto `Favorito` en el
cuerpo.

Las funciones devuelven `Response<Respuesta>`. Esto permite consultar
`isSuccessful`, `code()` y `body()` en el `ViewModel`. Una respuesta HTTP no
exitosa no es lo mismo que un fallo de conexión: la primera tiene un código
HTTP; el segundo puede lanzar una excepción.

Algunas operaciones están declaradas en el servicio aunque no formen parte del
flujo actual de las pantallas: `getSubcategorias()` y `newReceta()`.

### 3. Peticiones `suspend` y corrutinas

Una función como:

```kotlin
@GET("categorias")
suspend fun getCategorias(): Response<Respuesta>
```

es una función suspendible de Retrofit. No es un callback. Retrofit se integra
con corrutinas y permite esperar el resultado sin bloquear el hilo de la
interfaz. En el `ViewModel`, el patrón usado es:

```kotlin
fun getCategorias() {
    viewModelScope.launch {
        val response = service.getCategorias()
        if (response.isSuccessful) {
            _categorias.value = response.body()?.categorias ?: emptyList()
        }
    }
}
```

`viewModelScope` cancela el trabajo asociado cuando se destruye el
`ViewModel`. `launch` inicia la corrutina; dentro de ella se puede llamar a
funciones `suspend`. No ejecutes una llamada de red directamente dentro de una
función composable o en el hilo principal.

## Modelos y JSON

[`Entities.kt`](app/src/main/java/net/azarquiel/recetasretrofit/model/Entities.kt)
declara modelos como `Categoria`, `Subcategoria`, `Receta`, `Ingrediente`,
`Paso`, `Usuario` y `Favorito`.

También incluye `Respuesta`, que representa el formato envolvente que espera
el cliente. Según el endpoint, el JSON puede incluir una propiedad distinta:
`categorias`, `recetas`, `ingredientes`, `pasos`, `usuario`, etc. Por ejemplo,
una respuesta de categorías compatible con ese modelo podría ser:

```json
{
  "categorias": [
    {
      "id": 1,
      "nombre": "Postres",
      "url": "postres",
      "imagen": "postres.jpg"
    }
  ]
}
```

El formato real depende del contrato de la API. Comprueba los nombres, tipos,
campos opcionales y estructura de cada JSON antes de definir los modelos.
Gson asigna los campos JSON a las propiedades correspondientes; si los nombres
no coinciden, se puede usar `@SerializedName` o adaptar la estructura del
modelo.

En las listas del ejemplo, propiedades de `Respuesta` como `categorias` son
nullable. Por eso se accede con `?.` y se usa `emptyList()` cuando el cuerpo o
la lista no están presentes:

```kotlin
response.body()?.categorias ?: emptyList()
```

Esto evita un fallo por valor nulo y proporciona una lista vacía a la UI. En
un proyecto real conviene distinguir explícitamente entre “todavía cargando”,
“resultado vacío” y “error”, en lugar de representar todos esos estados con
una lista vacía.

## Estado observable con StateFlow

`MainViewModel` almacena datos en flujos, por ejemplo:

```kotlin
private val _categorias = MutableStateFlow<List<Categoria>>(emptyList())
val categorias: StateFlow<List<Categoria>> = _categorias
```

La propiedad privada mutable permite al `ViewModel` actualizar el valor. La
propiedad pública expone un `StateFlow` de solo lectura para las pantallas.
Cuando llega la respuesta:

```kotlin
_categorias.value = response.body()?.categorias ?: emptyList()
```

Compose recoge el flujo con `collectAsState()`:

```kotlin
val categorias by viewModel.categorias.collectAsState()
```

Cuando cambia `categorias`, Compose vuelve a componer la parte de UI que la
utiliza. El mismo patrón se usa para recetas, subcategorías, ingredientes,
pasos, usuario conectado e identificadores de favoritos.

El `ViewModel` también mantiene selecciones (`categoriaSelected`,
`subcategoriaSelected`, `recetaSelected`) y el indicador
`mostrandoFavoritos`. En la implementación actual son propiedades mutables
normales, no `StateFlow`; no son el ejemplo principal de estado observable.

## Navegación y pantallas

[`AppNavigation.kt`](app/src/main/java/net/azarquiel/recetasretrofit/navigation/AppNavigation.kt)
define el `NavHost` y cuatro rutas:

1. **Categorías** (`CategoriasScreen`): lista de categorías y acceso a login o
   registro.
2. **Subcategorías** (`SubcategoriasScreen`): se abre al seleccionar una
   categoría.
3. **Recetas** (`RecetasScreen`): muestra las recetas de una subcategoría o
   los favoritos.
4. **Detalle** (`DetailScreen`): muestra imagen, ingredientes, pasos y acción
   para añadir/quitar de favoritos.

Las pantallas observan el estado del `ViewModel`, muestran listas mediante
`LazyColumn` y notifican acciones mediante callbacks como `onClick`.
Al seleccionar un elemento, la pantalla guarda el elemento elegido, pide al
`ViewModel` los datos que corresponden y navega a la siguiente ruta.

Para una explicación específica de los callbacks utilizados,
consulta [`TUTORIAL_CALLBACKS.md`](TUTORIAL_CALLBACKS.md).

## Recorrido de una petición, paso a paso

Ejemplo: cargar las recetas de una subcategoría.

1. El usuario pulsa una tarjeta en `SubcategoriasScreen`.
2. El callback asigna la subcategoría seleccionada.
3. La pantalla llama a
   `viewModel.getRecetasBySubcategoria(subcategoria.id)`.
4. El `ViewModel` abre una corrutina con `viewModelScope.launch`.
5. Retrofit realiza `GET subcategoria/{idsubcategoria}/recetas`.
6. Gson convierte el JSON en `Respuesta`.
7. El `ViewModel` asigna la lista a `_recetas`.
8. `RecetasScreen` recibe el nuevo valor al observar `recetas`.
9. Compose recompone la lista de tarjetas con los datos recibidos.

Este mismo esquema se aplica a la carga de categorías, subcategorías,
ingredientes, pasos y favoritos.

En login, registro y cambios de favoritos hay además un callback de resultado.
El `ViewModel` lo invoca con un booleano y un mensaje para que la pantalla
muestre un `Toast` o cierre un diálogo. El estado de la sesión y de los
favoritos también se actualiza mediante los flujos expuestos.

## Adaptar el proyecto a otra API

La forma más sencilla de reutilizar la estructura es elegir un recurso distinto
(por ejemplo, libros, películas o productos) y sustituir las partes específicas
de recetas. Antes de programar, consigue la documentación de la API y anota:

- URL base y si usa HTTPS.
- Rutas disponibles y métodos HTTP.
- Parámetros de ruta y query.
- Cuerpos JSON de petición.
- Respuestas de éxito y error.
- Si las listas vienen directamente como arrays o dentro de un objeto.
- Requisitos de autenticación, tokens o cabeceras.

### Paso 1: definir los modelos de la nueva API

Modela el JSON que realmente devuelve el servidor. Por ejemplo, para un
endpoint que devuelva libros:

```kotlin
data class Libro(
    val id: Int,
    val titulo: String,
    val autor: String
)

data class LibrosResponse(
    val libros: List<Libro> = emptyList()
)
```

No copies estos campos sin comprobar el JSON de tu API. Considera tipos
nullable cuando el servidor permita que un campo no aparezca, y usa
`@SerializedName` si el nombre JSON y el nombre Kotlin son diferentes.

### Paso 2: describir los endpoints

```kotlin
interface LibrosService {
    @GET("libros")
    suspend fun getLibros(): Response<LibrosResponse>

    @GET("libro/{id}")
    suspend fun getLibro(@Path("id") id: Int): Response<Libro>

    @POST("libros")
    suspend fun crearLibro(@Body libro: Libro): Response<Libro>
}
```

Adapta las rutas, tipos de respuesta y verbos a la documentación del servidor.
Si el endpoint devuelve un array JSON directamente, su tipo de respuesta no
será el mismo que si devuelve un objeto envolvente.

### Paso 3: configurar el servicio Retrofit

Cambia la URL base y crea el servicio correcto en el objeto de configuración:

```kotlin
private val service = Retrofit.Builder()
    .baseUrl("https://api.ejemplo.com/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()
    .create(LibrosService::class.java)
```

En la app actual este papel lo cumple `WebAccess`. Mantener la configuración
en un único lugar evita repetir la URL y la construcción de Retrofit.

### Paso 4: crear el estado y la operación en el ViewModel

```kotlin
private val _libros = MutableStateFlow<List<Libro>>(emptyList())
val libros: StateFlow<List<Libro>> = _libros

fun cargarLibros() {
    viewModelScope.launch {
        val response = service.getLibros()
        if (response.isSuccessful) {
            _libros.value = response.body()?.libros.orEmpty()
        }
    }
}
```

Este ejemplo refleja el patrón básico del proyecto. Añade estados de carga y
error para que la interfaz pueda mostrar claramente qué está ocurriendo.
En producción, captura y clasifica errores de red y respuestas HTTP no
exitosas.

### Paso 5: observar el estado desde Compose

```kotlin
@Composable
fun LibrosScreen(viewModel: LibrosViewModel) {
    val libros by viewModel.libros.collectAsState()

    LazyColumn {
        items(libros) { libro ->
            Text(text = "${libro.titulo} — ${libro.autor}")
        }
    }
}
```

La pantalla se limita a representar el estado. Evita poner la configuración de
Retrofit o lógica de acceso HTTP dentro del composable.

### Paso 6: verificar la integración

Antes de probar la app, comprueba el endpoint fuera de Android con la
herramienta que use el curso (por ejemplo, curl o un cliente HTTP). Compara la
respuesta con los modelos y verifica:

- Que la URL base termina en `/`.
- Que la ruta no duplica ni pierde segmentos.
- Que el método y los parámetros son correctos.
- Que Gson puede convertir el JSON al tipo declarado.
- Que el dispositivo puede alcanzar el servidor.
- Que tanto una respuesta exitosa como una respuesta de error tienen un
  comportamiento visible en la UI.

## Material complementario

- [Tutorial de callbacks](TUTORIAL_CALLBACKS.md)
- [Contrato Retrofit](app/src/main/java/net/azarquiel/recetasretrofit/service/RecetasService.kt)
- [Configuración Retrofit](app/src/main/java/net/azarquiel/recetasretrofit/service/WebAccess.kt)
- [Modelos](app/src/main/java/net/azarquiel/recetasretrofit/model/Entities.kt)
- [ViewModel](app/src/main/java/net/azarquiel/recetasretrofit/viewmodel/MainViewModel.kt)
- [Navegación](app/src/main/java/net/azarquiel/recetasretrofit/navigation/AppNavigation.kt)
