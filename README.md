# ISO2-2026-GrupoC201-Testing-P3

Problema 3 de la segunda parte del trabajo teórico de Ingeniería del Software II: **recomendación del ciclo de riego de invernaderos**.

Enunciado: [docs/T2_ESP_2026-27v1.1.pdf](docs/T2_ESP_2026-27v1.1.pdf)

Trabajo teórico: [docs/ISO2-2026-GrupoC201-Testing-P3](https://github.com/SheilaCS/ISO2-2026-GrupoC201-Testing-P3/blob/0b9edba81ab547423a9939b5e189fac16003375b/docs/ISO2_2026_GrupoC201_Testing_P3.pdf)

## Reparto por pasos

| Paso | Qué se hace | Pareja |
|---|---|---|
| 1 | Implementación del programa (este proyecto) | Pareja 3: Mateo Bretaño, Juan Manuel Ferrero y Tomás Rodríguez |
| 2 | Diseño de casos de prueba (ejercicio teórico) | Pareja 1: Sheila Calzado y Celia Barba |
| 3 | Implementación de las pruebas en JUnit | Pareja 2: Yasmine Hamzat y Miriam Gómez |

## Requisitos

- Java 17
- Maven 3.9 o superior

## Compilar y probar

```
mvn clean verify
```

El informe de cobertura queda en `target/site/jacoco/index.html`. La cobertura mínima exigida es del 80 % de líneas.

## Ejecutar

```
mvn clean compile
java -cp target/classes es.uclm.esi.iso2.riego.interfaz.Main
```

## Estructura

- `src/main/java/.../dominio`: lógica de negocio (sin entrada ni salida de datos).
- `src/main/java/.../interfaz`: interfaz de línea de comandos.
- `src/test/java`: pruebas (las implementa la pareja del Paso 3).
- `docs`: enunciado.

## Decisiones de diseño

### Datos de entrada

| Variable | Tipo | Rango válido | Justificación |
|---|---|---|---|
| Humedad del suelo | `double` (%) | 0 a 100, ambos incluidos | Es un porcentaje. Se admiten decimales (22,5 %). |
| Temperatura ambiente | `double` (ºC) | −50 a 60, ambos incluidos | El enunciado no da rango. Se toma el de un sensor de invernadero habitual para poder rechazar lecturas imposibles. |
| Previsión de lluvia | `boolean` | sí / no | Se interpreta "lluvia en las próximas 24 horas" (regla 1) y "lluvia inminente" (regla 3) como **el mismo dato**: hay o no hay previsión de lluvia en las próximas 24 horas. |
| Hora | `LocalTime` | 00:00 a 23:59 | Solo importa la franja horaria, no la fecha. |

Cualquier valor fuera de rango, `NaN` o una hora nula lanza una excepción (ver *Datos y validación*).

### Reglas de negocio

El cálculo se hace en dos pasos.

**Paso 1. Recomendación base** (reglas que no dependen de la hora):

| Regla | Condición | Recomendación |
|---|---|---|
| 1 | humedad < 20 % **y** temperatura > 25 ºC **y** sin lluvia | Riego Intenso |
| 2 | 20 % ≤ humedad ≤ 40 % **y** temperatura > 25 ºC **y** sin lluvia | Riego Ligero |
| 3 | humedad < 40 % **y** con lluvia | No Regar |
| 4 | humedad > 60 % **y** temperatura < 5 ºC | Drenaje de Emergencia |
| — | ninguna de las anteriores | Sin Acción |

**Paso 2. Franja de máxima insolación** (de 12:00 a 16:00): si la recomendación base es un riego (Intenso o Ligero), se pospone y la recomendación pasa a ser **Riego Pospuesto**. La excepción es cuando la humedad es inferior al 10 %: entonces la recomendación es **Riego Crítico**. Las recomendaciones que no son riego (No Regar, Drenaje de Emergencia, Sin Acción) no cambian dentro de la franja.

| Decisión | Elección | Justificación |
|---|---|---|
| Solapamiento entre reglas | No hay: las reglas 1 a 4 son excluyentes entre sí | 1 y 2 se separan por la humedad (< 20 y ≥ 20). 1 y 2 frente a 3 se separan por la lluvia. 4 exige humedad > 60 y las otras < 40 o ≤ 40. Por eso el orden en que se comprueban no cambia el resultado. |
| Límites de la regla 2 | "Entre 20 % y 40 %" incluye **ambos** extremos | 20 % no entra en la regla 1 (exige < 20), así que si no se incluyera quedaría un hueco. 40 % se incluye por la lectura habitual de "entre". |
| Humedad 40 % con lluvia | Sin Acción | La regla 3 exige humedad **inferior** al 40 %, tal cual el enunciado. |
| Lecturas que no cumplen ninguna regla | Nueva recomendación **Sin Acción** | El enunciado no dice qué hacer, por ejemplo, con humedad entre 40 % y 60 %, o con humedad baja y temperatura ≤ 25 ºC sin lluvia. Se usa una salida distinta de "No Regar" para que se pueda distinguir "no se riega porque va a llover" de "no aplica ninguna regla". |
| Límites de la franja | De 12:00 **incluidas** a 16:00 **sin incluir**: [12:00, 16:00) | Así la franja dura exactamente 4 horas y las 16:00 ya son la hora de reanudar el riego. |
| Qué significa "posponer" | Nueva recomendación **Riego Pospuesto** | El enunciado pide posponer el riego, pero no da nombre a esa salida. El programa no guarda estado ni programa el riego más tarde: cada lectura se evalúa por separado. |
| Cuándo se aplica el Riego Crítico | Solo dentro de la franja **y** cuando la recomendación base era un riego **y** humedad < 10 % | El enunciado lo plantea como excepción a "posponer cualquier riego": si no había riego que posponer (por ejemplo, va a llover o la temperatura es ≤ 25 ºC), no hay excepción que aplicar. Como humedad < 10 % implica < 20 %, en la práctica Riego Crítico = franja + humedad < 10 % + temperatura > 25 ºC + sin lluvia. |
| Humedad < 10 % fuera de la franja | Riego Intenso | Fuera de la franja no hay nada que posponer y se aplica la regla 1. |
| Drenaje de Emergencia dentro de la franja | Se mantiene | No es un riego, así que la franja no le afecta. |

Ejemplos (hora fuera de la franja salvo que se indique):

| Humedad | Temperatura | Lluvia | Hora | Recomendación |
|---|---|---|---|---|
| 15 % | 30 ºC | no | 09:00 | Riego Intenso |
| 15 % | 25 ºC | no | 09:00 | Sin Acción |
| 20 % | 30 ºC | no | 09:00 | Riego Ligero |
| 40 % | 30 ºC | no | 09:00 | Riego Ligero |
| 40,1 % | 30 ºC | no | 09:00 | Sin Acción |
| 30 % | 10 ºC | sí | 09:00 | No Regar |
| 40 % | 10 ºC | sí | 09:00 | Sin Acción |
| 61 % | 4 ºC | no | 09:00 | Drenaje de Emergencia |
| 60 % | 4 ºC | no | 09:00 | Sin Acción |
| 50 % | 30 ºC | no | 09:00 | Sin Acción |
| 15 % | 30 ºC | no | 12:00 | Riego Pospuesto |
| 15 % | 30 ºC | no | 16:00 | Riego Intenso |
| 9 % | 30 ºC | no | 14:00 | Riego Crítico |
| 10 % | 30 ºC | no | 14:00 | Riego Pospuesto |
| 5 % | 30 ºC | sí | 14:00 | No Regar |
| 70 % | 2 ºC | sí | 13:00 | Drenaje de Emergencia |

### Datos y validación

- **Validación en el constructor:** `LecturaSensores` es inmutable y comprueba sus datos al crearse. Una `LecturaSensores` que existe siempre es correcta.
- **Excepciones propias, no comprobadas:** `HumedadFueraDeRangoException`, `TemperaturaFueraDeRangoException` y `HoraNulaException`, todas hijas de `LecturaInvalidaException`. `recomendar(null)` lanza `LecturaInvalidaException`.
- **`NaN` e infinitos:** se rechazan. `NaN` se comprueba aparte, porque cualquier comparación con `NaN` da `false` y se colaría por el rango.
- **Umbrales como constantes públicas** en `RecomendadorRiego` (`HUMEDAD_CRITICA`, `HUMEDAD_MUY_BAJA`, `HUMEDAD_BAJA`, `HUMEDAD_ALTA`, `TEMPERATURA_CALOR`, `TEMPERATURA_HELADA`, `INICIO_INSOLACION`, `FIN_INSOLACION`), y los rangos válidos en `LecturaSensores`.
- **Método principal:** `RecomendadorRiego.recomendar(humedad, temperatura, lluviaPrevista, hora)`, además de `recomendar(LecturaSensores)`.
- **Sin hora actual:** el dominio no usa `LocalTime.now()`. La hora llega por parámetro, así que el resultado es siempre el mismo para los mismos datos.

### Unidades pensadas para las pruebas

Cada regla está en su propio método de `RecomendadorRiego` (visibilidad de paquete, accesibles desde las pruebas del mismo paquete):

| Método | Decisión que contiene |
|---|---|
| `esRiegoIntenso(lectura)` | `h < 20 && t > 25 && !lluvia` |
| `esRiegoLigero(lectura)` | `h >= 20 && h <= 40 && t > 25 && !lluvia` |
| `esNoRegar(lectura)` | `h < 40 && lluvia` |
| `esDrenajeEmergencia(lectura)` | `h > 60 && t < 5` |
| `enFranjaInsolacion(hora)` | `hora >= 12:00 && hora < 16:00` |
| `recomendacionBase(lectura)` | encadena las cuatro reglas |
| `recomendar(lectura)` | `base.activaRiego() && enFranja`, y dentro `h < 10` |

Así cada decisión se puede probar por separado (cobertura de decisiones y MC/DC) sin que una regla anterior tape a la siguiente.

### Arquitectura

- **Dominio separado de la interfaz:** el paquete `dominio` no usa `System.in` ni `System.out` y no conoce el paquete `interfaz`.
- **Interfaces `ILectorDatos` e `IEscritorPantalla`:** el flujo (`AplicacionInterfaz`) depende de ellas y no de la consola. Las implementaciones reciben el `InputStream` y el `PrintStream`, así se puede probar con datos simulados.
- **Excepciones para el flujo de la interfaz:**
  - Un número mal escrito se vuelve a pedir. Se admite coma o punto decimal (22,5 o 22.5).
  - Una hora con formato incorrecto (`25:00`, `9:75`) se vuelve a pedir. El formato es `HH:mm`, en modo estricto.
  - A la pregunta de lluvia solo se acepta `s` o `n`.
  - Si el dominio rechaza la lectura (por ejemplo, humedad 150 %), se muestra el mensaje y se piden de nuevo todos los datos.
  - Si se acaba la entrada de datos, `FinDeEntradaException` cierra el programa sin error.

### Limitaciones conocidas

- La previsión de lluvia es un sí/no: no se distingue entre lluvia inminente y lluvia en las próximas 24 horas, ni se tiene en cuenta la cantidad.
- El programa no guarda estado: "Riego Pospuesto" es una recomendación, no programa el riego para más tarde.
- No se tienen en cuenta husos horarios ni el cambio de hora: la hora es la local del invernadero.
