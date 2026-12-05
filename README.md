# 🍕 PizzeriaApp

Aplicación Android desarrollada con **Kotlin, Jetpack Compose y Material 3**
para gestionar clientes, pedidos y disponibilidad de productos de una pizzería.

Proyecto académico de **Desarrollo App Móviles I (PMY2201) — Duoc UC**,
correspondiente a la actividad formativa de la semana 7:
«Utilizando patrones en Aplicaciones Móviles».

---

## 1. Funcionalidades

| Pantalla | Funcionalidad |
|---|---|
| Inicio | Resumen dinámico de clientes, pedidos y último cliente registrado. |
| Clientes | Registro, validación y listado de clientes. |
| Productos | Consulta del catálogo, precio y disponibilidad. |
| Pedidos | Registro, validación de inventario e historial de pedidos. |

### Funcionalidades de interfaz

- Animaciones Fade In y Fade Out mediante `AnimatedVisibility`.
- Menú desplegable mediante `DropdownMenu`.
- Íconos representativos para la navegación.
- Indicadores de progreso con mensajes contextuales.
- Listados dinámicos de clientes y pedidos.
- Conservación de formularios durante la navegación.
- Navegación de retroceso mediante la barra superior y `BackHandler`.
- Confirmaciones mediante `Snackbar`.
- Mensajes de validación asociados a los formularios.

### Mejoras implementadas durante la semana 7

- Reestructuración mediante el patrón arquitectónico MVVM.
- Separación de responsabilidades del modelo.
- Implementación del patrón Repository.
- Segregación de interfaces de repositorios.
- Implementación de tres ViewModels especializados.
- Inyección de dependencias mediante constructores.
- Creación de una factoría de ViewModels.
- Centralización del estado de los formularios.
- Aplicación de los principios SOLID y KISS.
- Incorporación de pruebas automatizadas mediante JUnit.

---

## 2. Tecnologías utilizadas

| Tecnología | Aplicación |
|---|---|
| Kotlin | Lenguaje de programación. |
| Jetpack Compose | Desarrollo declarativo de interfaces. |
| Material 3 | Componentes visuales. |
| Compose Animation | Animaciones y transiciones. |
| ViewModel | Gestión del estado de presentación. |
| LiveData | Observación reactiva de datos. |
| Kotlin Coroutines | Coordinación asíncrona de las transiciones. |
| JUnit 4 | Pruebas automatizadas. |
| Gradle | Compilación y gestión de dependencias. |
| Android Studio | Entorno integrado de desarrollo. |
| Android SDK | Herramientas de desarrollo Android. |
| Git y GitHub | Control de versiones y publicación. |

---

## 3. Arquitectura del proyecto

PizzeriaApp utiliza una arquitectura modular basada en el patrón
**MVVM (Model-View-ViewModel)**.

### Estructura general

```text
PizzeriaApp/
├── app/
├── data/
├── ui/
├── utils/
├── gradle/
├── evidencias/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

### Responsabilidades de los módulos

| Módulo | Responsabilidad |
|---|---|
| app | Punto de entrada, configuración y tema visual. |
| data | Entidades, reglas de negocio, inventario y repositorios. |
| ui | Vistas, ViewModels, navegación y estados de presentación. |
| utils | Funciones reutilizables de validación. |

### Dependencias entre módulos

```text
app ────────┐
 │          │
 ▼          │
ui          │
 │          │
 ▼          ▼
data ◄──────┘
 │
 ▼
utils
```

El módulo `app` conserva una dependencia directa hacia `data` para las
demostraciones desarrolladas durante etapas anteriores.

---

## 4. Patrón arquitectónico MVVM

### 4.1. Model

El modelo administra las entidades, los datos y las reglas de negocio,
manteniéndose independiente de la capa de presentación.

| Componente | Responsabilidad |
|---|---|
| Cliente | Representación de clientes. |
| Pedido | Representación de pedidos. |
| Producto | Representación de productos. |
| RegistroPizzeria | Registro, validación y consulta de clientes y pedidos. |
| CatalogoPizzeria | Definición del catálogo de productos. |
| InventarioPizzeria | Administración de existencias y disponibilidad. |
| Inventario.kt | Verificación y actualización del inventario. |

### 4.2. View

Las vistas utilizan Composables de Jetpack Compose y se concentran
en representar información y comunicar las acciones del usuario.

| Componente | Responsabilidad |
|---|---|
| PantallaPrincipal | Coordinación de navegación, animaciones y estados. |
| PantallaInicio | Presentación del resumen general. |
| PantallaClientes | Presentación del formulario y listado de clientes. |
| PantallaProductos | Presentación del catálogo y disponibilidad. |
| PantallaPedidos | Presentación del formulario e historial de pedidos. |
| BarraNavegacion | Menú desplegable y mecanismos de navegación. |
| IndicadorCarga | Componente reutilizable de progreso. |

### 4.3. ViewModel

| ViewModel | Responsabilidad | Dependencia |
|---|---|---|
| MainViewModel | Gestión del resumen general. | ResumenRepository |
| RegistroViewModel | Gestión de formularios, clientes y pedidos. | RegistroRepository |
| ConsultaViewModel | Gestión del catálogo y disponibilidad. | ProductosRepository |

Los estados mutables se mantienen privados y se exponen a las vistas
mediante `LiveData`.

Los formularios se representan mediante las clases de estado
`FormularioCliente` y `FormularioPedido`.

---

## 5. Patrón Repository

Se implementaron tres interfaces específicas:

- `ResumenRepository`.
- `RegistroRepository`.
- `ProductosRepository`.

La clase `PizzeriaRepositoryEnMemoria` implementa los tres contratos
y delega las operaciones comerciales a `RegistroPizzeria`.

### Comunicación entre componentes

```text
PantallaInicio   PantallaClientes   PantallaProductos
                 PantallaPedidos
      │                 │                  │
      ▼                 ▼                  ▼
MainViewModel   RegistroViewModel   ConsultaViewModel
      │                 │                  │
      ▼                 ▼                  ▼
ResumenRepo      RegistroRepo       ProductosRepo
      │                 │                  │
      └─────────────────┼──────────────────┘
                        ▼
             PizzeriaRepositoryEnMemoria
                        │
                        ▼
                 RegistroPizzeria
                        │
                        ▼
               Datos y reglas de negocio
```

Los tres ViewModels utilizan una misma instancia del repositorio,
permitiendo mantener la consistencia de clientes, pedidos, inventario
y resumen general.

### Inyección de dependencias

Las dependencias de los ViewModels se proporcionan mediante
sus constructores.

`PizzeriaViewModelFactory` centraliza su creación y proporciona
la instancia compartida del repositorio.

No se utilizan frameworks externos de inyección de dependencias.

---

## 6. Principios SOLID y KISS

| Principio | Aplicación |
|---|---|
| SRP | Separación de catálogo, inventario, registros y lógica de presentación. |
| OCP | Posibilidad de incorporar repositorios alternativos sin modificar los ViewModels. |
| LSP | Las implementaciones alternativas deben respetar los contratos de sus interfaces. |
| ISP | Cada ViewModel depende únicamente de las operaciones que necesita. |
| DIP | Los ViewModels reciben abstracciones mediante sus constructores. |
| KISS | Soluciones directas, reutilización de componentes y ausencia de capas innecesarias. |

La arquitectura conserva los cuatro módulos existentes y evita
incorporar dependencias que no sean necesarias para los requerimientos
actuales.

---

## 7. Gestión del estado y navegación

La aplicación utiliza `ViewModel` y `LiveData` para mantener sincronizados:

- Resumen de la pizzería.
- Clientes registrados.
- Historial de pedidos.
- Disponibilidad de productos.
- Estados de los formularios.

Los formularios permanecen disponibles durante la navegación gracias
a la gestión de estado realizada por `RegistroViewModel`.

### Animaciones

| Animación | Duración |
|---|---:|
| Fade In | 300 ms |
| Fade Out | 250 ms |

### Secuencia de navegación

```text
Selección de pantalla
         │
         ▼
Fade Out
         │
         ▼
Indicador de progreso
         │
         ▼
Actualización de datos mediante el ViewModel
         │
         ▼
Fade In
```

Se utiliza una suspensión demostrativa de un segundo mediante `delay()`,
sin bloquear el hilo principal.

Después de la suspensión, se consulta la información almacenada
en memoria mediante el ViewModel correspondiente.

---

## 8. Reglas de negocio

### Registro de clientes

| Campo | Validación |
|---|---|
| Nombre | Al menos dos palabras y caracteres válidos. |
| Contacto | Formato admitido de teléfono móvil chileno. |
| Dirección | Campo obligatorio. |
| Correo electrónico | Formato válido. |
| Duplicidad | No se permiten correos electrónicos duplicados. |

### Registro de pedidos

| Regla | Descripción |
|---|---|
| Cliente existente | El correo debe corresponder a un cliente registrado. |
| Cantidad | Número entero mayor que cero. |
| Cantidad máxima | Diez pizzas por pedido desde la interfaz. |
| Disponibilidad | Existencias suficientes para completar el pedido. |
| Integridad | Los pedidos rechazados no modifican el inventario. |

### Catálogo

| Producto | Precio unitario |
|---|---:|
| Pepperoni con bordes de queso | $10.000 CLP |

### Inventario inicial

| Ingrediente | Existencias |
|---|---:|
| Masa | 10 |
| Salsa de tomate | 10 |
| Queso | 20 |
| Pepperoni | 10 |

Cada pizza requiere una unidad de masa, una de salsa de tomate,
dos de queso y una de pepperoni.

El inventario inicial permite preparar diez pizzas.

---

## 9. Pruebas automatizadas

Se utiliza JUnit 4 para verificar las reglas de negocio y
el comportamiento del repositorio en memoria.

Archivo:

```text
data/src/test/java/com/example/pizzeriaapp/data/PizzeriaRepositoryTest.kt
```

### Casos de prueba

| Prueba | Resultado |
|---|---|
| Registro de cliente válido | Exitoso |
| Rechazo de correo duplicado | Exitoso |
| Rechazo de correo inválido | Exitoso |
| Rechazo de pedido de cliente inexistente | Exitoso |
| Rechazo de cantidad inválida | Exitoso |
| Registro de pedido con stock suficiente | Exitoso |
| Rechazo de pedido con stock insuficiente | Exitoso |
| Consulta de inventario inicial | Exitoso |
| Actualización del resumen e inventario | Exitoso |

### Resultados de ejecución

| Indicador | Resultado |
|---|---:|
| Pruebas específicas | 9 |
| Prueba original de Android Studio | 1 |
| Total de pruebas | 10 |
| Fallos | 0 |
| Pruebas omitidas | 0 |
| Tasa de éxito | 100 % |

Cada prueba utiliza una nueva instancia del repositorio para evitar
interferencias entre casos.

### Ejecutar las pruebas

Desde PowerShell, en la raíz del proyecto:

```powershell
.\gradlew.bat :data:testDebugUnitTest
```

El informe HTML se genera en:

```text
data/build/reports/tests/testDebugUnitTest/index.html
```

---

## 10. Pruebas funcionales y de integración

Se realizaron pruebas manuales para verificar la comunicación
entre Model, ViewModel y View.

Los escenarios incluyeron:

- Registro y consulta de clientes.
- Rechazo de correos duplicados.
- Registro de pedidos válidos.
- Rechazo de pedidos con stock insuficiente.
- Actualización del historial.
- Actualización del inventario.
- Consistencia del resumen general.
- Conservación de formularios durante la navegación.
- Funcionamiento de las animaciones y mecanismos de navegación.

El escenario documentado finalizó con un cliente registrado,
dos pedidos de cuatro y cinco pizzas, respectivamente, y una
pizza disponible en el inventario.

---

## 11. Requisitos de ejecución

- Android Studio.
- Android SDK correctamente configurado.
- Android 6.0 (API 23) o posterior.
- Emulador Android o dispositivo físico compatible.
- Conexión a Internet para la descarga inicial de dependencias.

### Clonar el repositorio

```bash
git clone https://github.com/PanshoOw/pizzeria-app-android.git
```

### Ejecutar desde Android Studio

1. Abrir Android Studio.
2. Seleccionar Open.
3. Abrir la carpeta raíz del proyecto.
4. Esperar la sincronización de Gradle.
5. Seleccionar la configuración de ejecución `app`.
6. Seleccionar un dispositivo compatible.
7. Presionar Run.

### Compilar desde PowerShell

```powershell
.\gradlew.bat :app:assembleDebug
```

El APK se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 12. Guía de uso

### Registrar clientes

1. Seleccionar Clientes desde el menú.
2. Completar los campos del formulario.
3. Presionar Registrar cliente.

### Registrar pedidos

1. Seleccionar Pedidos.
2. Introducir el correo de un cliente registrado.
3. Introducir la cantidad de pizzas.
4. Presionar Registrar pedido.

### Consultar productos

Seleccionar Productos para visualizar el catálogo, precio y
disponibilidad actualizada.

### Consultar el resumen

Seleccionar Inicio para visualizar los totales de clientes,
pedidos y el último cliente registrado.

---

## 13. Limitaciones actuales

- Los datos se almacenan en memoria.
- No existe persistencia mediante bases de datos.
- Los datos se reinician al finalizar el proceso de la aplicación.
- El catálogo contiene actualmente un producto.
- No se utilizan servicios remotos.
- La latencia de carga tiene fines demostrativos.

---

## 14. Posibles mejoras futuras

- Persistencia local mediante una base de datos.
- Incorporación de nuevos productos.
- Gestión y reposición del inventario.
- Ampliación de las pruebas automatizadas.
- Pruebas específicas de los ViewModels.
- Integración con servicios externos.

---

## 15. Contexto académico

**Institución:** Duoc UC.

**Asignatura:** Desarrollo App Móviles I (PMY2201).

**Semana:** 7.

**Actividad:** Utilizando patrones en Aplicaciones Móviles.

**Arquitectura:** MVVM.

**Repositorio:** https://github.com/PanshoOw/pizzeria-app-android