# Tutorial: callbacks

Este tutorial repasa los callbacks que usa **RecetasRetrofit**, para qué sirve
cada grupo y cómo se conectan entre las pantallas Compose y `MainViewModel`.

## 1. Qué es un callback

Un callback es una función que se pasa como argumento a otra función para que
se ejecute más tarde, por ejemplo cuando el usuario pulsa un botón o termina
una petición de red.

En Kotlin se suelen escribir con lambdas:

```kotlin
{ /* instrucciones */ }
```

El tipo de función indica los parámetros y el resultado. Por ejemplo:

```kotlin
() -> Unit                 // No recibe datos ni devuelve un resultado útil.
(Boolean, String) -> Unit  // Recibe éxito y mensaje; tampoco devuelve resultado.
```

`Unit` equivale, en este contexto, a que la función solo realiza una acción.
Si el callback tiene un único parámetro, Kotlin permite usar `it`; si tiene
varios, se pueden nombrar explícitamente.

## 2. Callbacks de interacción en Compose

Compose recibe callbacks para reaccionar a las acciones de la persona usuaria.
Normalmente estos callbacks no devuelven un valor: actualizan estado, muestran
un mensaje o navegan a otra pantalla.

### Pulsaciones y selección de elementos

Las tarjetas reciben `onClick: () -> Unit` y lo ejecutan cuando se pulsa la
tarjeta:

```kotlin
@Composable
fun CardCategoria(categoria: Categoria, onClick: () -> Unit) {
    Card(
        modifier = Modifier.clickable { onClick() }
    ) {
        // Contenido de la tarjeta
    }
}
```

La pantalla que crea la tarjeta decide qué significa la selección:

```kotlin
CardCategoria(categoria = categoria, onClick = {
    viewModel.categoriaSelected = categoria
    viewModel.getSubcategoriasByCategoria(categoria.id)
    navController.navigate(AppScreens.SubcategoriasScreen.route)
})
```

El mismo patrón se utiliza al seleccionar una subcategoría y una receta.
En esos casos se actualiza la selección, se solicitan los datos relacionados
y, cuando corresponde, se navega a la siguiente pantalla. `CardReceta` también
recibe `onClick: () -> Unit`.

Otros `onClick` del proyecto realizan acciones directas:

- Las flechas de las barras superiores llaman a `navController.popBackStack()`.
- La acción de cerrar sesión llama a `viewModel.logout()`.
- El botón de acceso abre el diálogo de inicio de sesión.
- El icono de favoritos carga las recetas favoritas y, si la carga funciona,
  abre la pantalla de recetas.
- El icono de favorito del detalle llama a `toggleFavorito`; si no hay sesión,
  muestra un aviso en lugar de guardar.
- Los botones de confirmar y cancelar de los diálogos procesan o cierran el
  diálogo.

### Campos de texto

`OutlinedTextField` usa `onValueChange` para entregar cada nuevo texto. La
lambda guarda ese valor en el estado local del diálogo:

```kotlin
OutlinedTextField(
    value = nick,
    onValueChange = { nick = it }
)
```

`it` es el texto nuevo. El campo de contraseña sigue el mismo patrón con la
variable `pass`. Al cambiar ese estado, Compose vuelve a dibujar el campo con
el valor actualizado.

### Mostrar y cerrar diálogos

`onLoginClick`, `onDismiss`, `onSwitchToRegister` y `onSwitchToLogin` son
callbacks propios de las funciones de pantalla y diálogo. Sus tipos son
`() -> Unit`. La pantalla padre los conecta con su estado:

```kotlin
onDismiss = { showLoginDialog = false },
onSwitchToRegister = {
    showLoginDialog = false
    showRegisterDialog = true
}
```

Así, `LoginDialog` no tiene que conocer ni modificar directamente el estado de
`CategoriasScreen`: solicita el cierre o el cambio al diálogo de registro
mediante el callback recibido. El diálogo de registro hace lo equivalente
para volver al inicio de sesión.

`AlertDialog` recibe además `onDismissRequest`, que aquí se conecta a
`onDismiss`. Por tanto, tanto cancelar como cerrar el diálogo mediante el
mecanismo de descarte del componente terminan ejecutando la acción del padre.

## 3. Callbacks de resultado del `MainViewModel`

Las operaciones de inicio de sesión, registro y favoritos necesitan devolver
un resultado a quien las inició. El proyecto representa ese resultado con
`(Boolean, String) -> Unit`:

- El `Boolean` indica si la operación considerada terminó correctamente.
- El `String` contiene el mensaje que la pantalla puede mostrar.

### Inicio de sesión y registro

`login` y `register` requieren el callback `onResult`:

```kotlin
viewModel.login(nick, pass) { success, message ->
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    if (success) onDismiss()
}
```

Los parámetros se pueden llamar como se quiera en la lambda; aquí se usan
`success` y `message`. El `ViewModel` llama a `onResult` después de la petición,
tanto si las credenciales/registro son válidos como si hay error de respuesta
o de conexión. En éxito, primero carga los favoritos y luego entrega el
resultado final a la pantalla. El registro sigue la misma estructura.

### Carga de favoritos

`getFavoritosByUsuario` acepta un callback opcional:

```kotlin
fun getFavoritosByUsuario(
    idUsuario: Int,
    onResult: ((Boolean, String) -> Unit)? = null
)
```

Al ser opcional, se puede invocar sin callback cuando solo interesa actualizar
los datos observables. Si se proporciona, se invoca con éxito y mensaje vacío,
con un mensaje que incluye el código HTTP si falla la respuesta, o con el
detalle de conexión si ocurre una excepción:

```kotlin
viewModel.getFavoritosByUsuario(usuario.id) { success, message ->
    if (success) {
        viewModel.mostrandoFavoritos = true
        navController.navigate(AppScreens.RecetasScreen.route)
    } else {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
```

El operador `?.invoke(...)` utilizado dentro del `ViewModel` significa
“invocar el callback solo si se proporcionó”.

### Añadir o quitar un favorito

`toggleFavorito` también acepta un callback opcional de resultado. Comprueba
si la receta ya es favorita y decide si la añade o la elimina. En cada caso
informa si la operación tuvo éxito:

```kotlin
viewModel.toggleFavorito(receta.id) { _, message ->
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
```

Aquí `_` indica que esta pantalla no necesita usar el primer parámetro
(éxito o fallo), pero sí muestra el mensaje. Si no hay sesión válida,
`toggleFavorito` invoca el callback con resultado negativo y termina sin hacer
la petición.

## 6. Qué no es un callback en este proyecto

Los métodos de `RecetasService` están declarados con `suspend`, por ejemplo
`getCategorias()` y `login(...)`. Son llamadas suspendibles de corrutinas de
Retrofit, no callbacks de respuesta. `MainViewModel` las ejecuta mediante
`viewModelScope.launch` y actualiza los `StateFlow`; Compose observa esos
flujos con `collectAsState()`.
