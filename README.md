# Japanese Learning Companion

Japanese Learning Companion es una aplicación Android orientada al estudio
del japonés y concebida para funcionar sin conexión. Su objetivo es ofrecer
una base extensible para organizar contenidos de estudio, crear tarjetas
personales y repasar mediante un modo de estudio local.

El proyecto nace como una app personal de apoyo al aprendizaje de Japonés, y
busca: 
- Centralizar temas de aprendizaje en una sola app.
- Evitar que los conceptos se olviden por falta de uso.
- Poder organizar el conocimiento en decks para facilitar el estudio.

El proyecto se encuentra actualmente en fase experimental (`0.4.2 (beta)`). La
implementación del repositorio es la fuente de verdad; las APIs, pantallas y
algoritmos pueden cambiar durante el desarrollo.

## Estado y alcance

La implementación del código es la fuente de verdad. Los documentos de
arquitectura contienen tanto contratos vigentes como pseudocódigo histórico;
cada documento debe indicar qué está implementado y qué sigue siendo una
propuesta.

## Características actuales

- Búsqueda local en los datos lingüísticos incluidos.
- Interfaz disponible en español e inglés, seleccionable desde Configuración.
  La interfaz no usa fallback entre idiomas.
- El idioma elegido también controla las glosas de vocabulario, kanji y
  conjugación. Solo las glosas de vocabulario y kanji usan inglés como
  fallback cuando falta una traducción.
- Las tarjetas personales admiten significados en español e inglés; la
  migración Room 5→6 conserva tarjetas y datos de revisión y rehidrata las
  traducciones de tarjetas de diccionario desde el catálogo local.
- Tarjetas personales y organización local en decks.
- Quizzes de vocabulario, kanji, conjugación y números, además de modos de
  estudio sin evaluación donde están disponibles.
- La respuesta de los quizzes se muestra 4 sp por encima del tamaño tipográfico
  base: verde al acertar y rojo al fallar. Los checks de selección en los menús
  son verdes.
- Programación y priorización de revisiones pendientes.
- Estadísticas por vocabulario, kanji, conjugación y números.
- Datos lingüísticos integrados para utilizar la aplicación sin conexión.
- En las opciones «Significado a JP» y «Significado a Kanji», el tipo de la
  ficha determina qué furigana/romaji o lecturas de kanji se muestran; una
  palabra formada por un kanji no mezcla las dos fuentes.

## Requisitos

- Android Studio con un Android SDK que proporcione API 34 (`compileSdk = 34`).
- Se recomienda JDK 21 con la configuración actual de Gradle y Kotlin.
- Android 12L/API 32 o superior en el dispositivo (`minSdk = 32`).

El proyecto genera bytecode compatible con Java/Kotlin 17. El wrapper de
Gradle está incluido, por lo que no es necesario instalar Gradle por
separado.

## Compilar y probar

En Windows:

```powershell
.\gradlew.bat test
```

En macOS o Linux:

```bash
./gradlew test
```

Android Studio puede crear `local.properties` con la ruta del SDK local. Ese
archivo está ignorado intencionadamente y no debe subirse al repositorio.

## Estructura del proyecto

```text
app/src/main/java/com/jpmigaku/app/
  data/          Persistencia Room, importación de datos y repositorios
  domain/        Modelos de dominio y casos de uso
  presentation/ Interfaz Compose y estado de la aplicación
app/src/main/assets/dictionaries/
                 Datos lingüísticos locales
gradle/          Wrapper de Gradle
```

La aplicación almacena localmente las tarjetas y el estado de las revisiones
mediante Room. El selector Español/English se persiste mediante los locales
de AppCompat y funciona sin conexión. Los datos lingüísticos se importan a un
catálogo local desde assets. No se necesita ningún servicio externo para las
funciones actuales. La descarga de packs de glosas para idiomas adicionales
sigue siendo una propuesta de arquitectura, no una función disponible.

## Fuentes de datos y atribución

Los archivos de datos incluidos son de terceros y no están cubiertos por la
licencia MIT del código original del proyecto:

| Datos | Fuente | Licencia y atribución |
| --- | --- | --- |
| Datos JMdict en español e inglés | [jmdict-simplified](https://github.com/scriptin/jmdict-simplified), versión 3.6.2 | CC BY-SA 4.0; se aplican las obligaciones de JMdict y del Electronic Dictionary Research and Development Group (EDRDG) |
| KANJIDIC2 | [jmdict-simplified](https://github.com/scriptin/jmdict-simplified), versión 3.6.2 | CC BY-SA 4.0; se aplican las obligaciones de KANJIDIC2 y del EDRDG |
| Clasificaciones JLPT | [japanese-language-data](https://github.com/jkindrix/japanese-language-data) | Redistribución CC BY-SA 4.0, con atribución CC BY 4.0 para los datos de Jonathan Waller y las obligaciones de las fuentes correspondientes |
| Base del catálogo de reglas gramaticales | [Japanese Language Data](https://github.com/jkindrix/japanese-language-data), de Justin Kindrix y colaboradores | CC BY-SA 4.0. Las adaptaciones y traducciones deben conservar la atribución y cumplir ShareAlike |

Los metadatos exactos y las versiones de los archivos están documentados en
`app/src/main/assets/dictionaries/README.txt`. Las clasificaciones JLPT son
datos comunitarios y no representan información oficial del examen JLPT.
El asset [grammar_rules.json](app/src/main/assets/grammar/grammar_rules.json)
contiene las 595 reglas originales con traducciones agrupadas por locale, sin
frases de ejemplo. El inglés está completo; el español contiene ocho reglas
N5 en borrador, pendientes de verificación. Aún no se importa a Room ni se
usa en la app. Todas las reglas de la fuente están marcadas como borrador.
Ninguna debe presentarse como revisada hasta completar la validación. El
diseño acordado está en
[`architecture/11-GRAMMAR.md`](architecture/11-GRAMMAR.md) y el piloto para
revisión en [`docs/grammar-translation-pilot.es.json`](docs/grammar-translation-pilot.es.json).

## Software de terceros

Japanese Learning Companion utiliza las siguientes herramientas y
bibliotecas de código abierto. Las licencias de sus respectivos proyectos
siguen siendo aplicables a esos componentes:

| Componente | Uso | Licencia |
| --- | --- | --- |
| [Android SDK y AndroidX](https://developer.android.com/) | Plataforma Android, ciclo de vida, actividad, navegación, Room y APIs de pruebas | Apache License 2.0 |
| [Jetpack Compose](https://developer.android.com/jetpack/compose) | Interfaz declarativa | Apache License 2.0 |
| [Material Components for Android](https://github.com/material-components/material-components-android) | Componentes Material para Android | Apache License 2.0 |
| [Kotlin](https://kotlinlang.org/) | Lenguaje de la aplicación | Apache License 2.0 |
| [Kotlin Coroutines](https://github.com/Kotlin/kotlinx.coroutines) | Trabajo asíncrono | Apache License 2.0 |
| [Gradle](https://gradle.org/) | Sistema de compilación y wrapper | Apache License 2.0 |
| [Android Gradle Plugin](https://developer.android.com/build) | Integración de compilación Android | Apache License 2.0 |
| [KSP](https://github.com/google/ksp) | Procesamiento de símbolos Kotlin | Apache License 2.0 |
| [Dagger Hilt](https://dagger.dev/hilt/) | Inyección de dependencias | Apache License 2.0 |
| [JUnit 4](https://github.com/junit-team/junit4) | Pruebas unitarias | Eclipse Public License 1.0 |
| [Espresso](https://developer.android.com/training/testing/espresso) | Pruebas de interfaz Android | Apache License 2.0 |

Las versiones se mantienen en `build.gradle.kts` y
`app/build.gradle.kts`. Los avisos de copyright y las condiciones de las
licencias de terceros pertenecen a sus respectivos proyectos y
distribuciones.

## Descargo de responsabilidad

Japanese Learning Companion es un proyecto educativo independiente. No está
afiliado, respaldado ni patrocinado por el Electronic Dictionary Research and
Development Group, JMdict, KANJIDIC2, los administradores del JLPT, Google,
Android, JetBrains ni ningún otro proyecto de terceros mencionado.

Los datos lingüísticos incluidos pueden contener errores u omisiones. Las
clasificaciones JLPT no constituyen una guía oficial del examen. Verifica la
información lingüística importante con fuentes autorizadas. El software y
los datos incluidos se proporcionan sin garantía y están sujetos a sus
licencias aplicables.

## Licencia

El código y los assets originales del proyecto se distribuyen bajo
la [licencia MIT](LICENSE), excepto los datos y el software de terceros
identificados anteriormente, que conservan sus propias licencias.
