# 11 - Gramática: reglas y corpus de frases

**Fecha**: 2026-12-16
**Estado**: decisiones de MVP acordadas; implementación pendiente.

Este documento describe el contrato previsto para el módulo de gramática.
Todavía no existen en la app las tablas `grammar_rules` ni `phrases`, el
importador correspondiente, el selector de reglas ni los quizzes gramaticales.
El comportamiento implementado sigue siendo la fuente de verdad.

## Objetivos del MVP

- Mostrar definiciones de reglas gramaticales para estudio.
- Permitir seleccionar las reglas que entran en un quiz.
- Crear un batch grande de frases con un modelo local ejecutado en contenedor.
- Seleccionar frases solo cuando sus requisitos de vocabulario, conjugación y
  gramática coincidan con los elementos seleccionados por el alumno.
- Mantener los datos utilizables localmente una vez instalados o descargados.

La app no ejecutará el modelo ni generará frases durante el quiz. La
generación es un proceso batch externo al APK. Esta es una excepción
deliberada al principio de no integrar IA en runtime: el generador es local,
containerizado y produce datos para la app.

## Fuente y localización de las reglas

La base inicial es [Japanese Language Data](https://github.com/jkindrix/japanese-language-data),
de Justin Kindrix y colaboradores, bajo [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
Se deben mantener la atribución, la indicación de cambios y la licencia
ShareAlike para el material adaptado o traducido. El código de la app conserva
su licencia propia; los datos de terceros no pasan a estar bajo MIT.

El dataset ofrece 595 reglas con `id`, `pattern`, `level`, `meaning_en`,
`meaning_detailed`, `formation`, `formation_notes`, `formality`, `related`,
`examples`, `review_status` y `sources`. La fuente marca sus 595 reglas como
`draft`; no son una referencia revisada por hablantes nativos. El nivel JLPT
es comunitario, no oficial.

Para el MVP no se añade una taxonomía de tipos gramaticales. `formality` se
conserva como registro, no como categoría. Se revisará la clasificación por
categorías después del MVP.

La app ya permite seleccionar Español o English en Configuración. El módulo
de Gramática aún no está en uso y no se importa a Room; por tanto, el piloto
español de ocho traducciones N5 puede permanecer como borrador/placeholder.
Cuando se active el módulo, el locale global deberá seleccionar tanto sus
textos de interfaz como las traducciones del contenido; no habrá fallback de
interfaz ni de contenido gramatical a otro idioma. Cada nuevo locale BCP-47
deberá incluir sus claves y traducciones antes de habilitarse.
El piloto de ocho traducciones N5 está en
[`docs/grammar-translation-pilot.es.json`](../docs/grammar-translation-pilot.es.json);
es un borrador de revisión, no el catálogo completo ni una traducción
aprobada.

## Reglas y selección

El catálogo canónico se mantiene como JSON versionado en
`app/src/main/assets/grammar/grammar_rules.json`. Es una proyección de las
595 reglas de `data/grammar/grammar.json` en la revisión upstream
`04014e06019fc9d4af76e6dbb64ec709fe863c4d`. Conserva IDs, nivel, registro,
relaciones, procedencia y estado de revisión. Cada regla contiene los campos
comunes `id`, `level`, `formality`, `related`, `review_status`,
`reviewer_notes`, `sources` y un objeto `translations`. Este objeto es un
diccionario cuya clave es una etiqueta locale BCP-47 (`en`, `es`, etc.); no
hay una enumeración cerrada de idiomas ni campos como `meaning_en` o
`meaning_es`. Cada valor del diccionario usa los mismos campos: `pattern`,
`meaning`, `meaning_detailed`, `formation` y `formation_notes`.

El locale `en` contiene las 595 traducciones originales. `es` contiene
inicialmente ocho traducciones N5 en borrador, importadas del piloto pendiente
de revisión. Se pueden añadir otros locales sin cambiar la estructura del
registro. El archivo no contiene ejemplos ni coincidencias con frases de
corpus.

El asset todavía no se importa a Room: la tabla `grammar_rules`, DAO,
repositorio e importador siguen pendientes. Cuando se implementen, se
seguirá el patrón de assets e importadores existente y se utilizará el locale
global ya persistido por AppCompat. La identidad de cada regla debe ser
estable para que frases, selecciones y estadísticas puedan referenciarla. La
selección del alumno es estado de uso, no una propiedad fija del contenido de
la regla; debe seguir el patrón actual de selección de temas de estudio.

Los textos localizados se mantienen en el mapa `translations` de cada regla.
El catálogo contiene las 595 entradas inglesas y ocho traducciones españolas
N5 con estado de borrador, sin forzar campos separados por idioma. El archivo
`docs/grammar-translation-pilot.es.json` conserva esas ocho traducciones para
su revisión. Las frases de ejemplo pertenecen al corpus de frases y no a
`grammar_rules.json` ni al piloto de traducción.

En el MVP, «conocido» significa seleccionado para estudio/evaluación, no haber
alcanzado una puntuación de dominio SRS. No se requiere validar un grado de
aprendizaje antes de usar la regla en una frase.

## Frases y elegibilidad

Las frases forman un corpus JSON separado del catálogo de reglas y se importan
a Room. Cada frase debe mantener referencias a sus reglas, vocabulario,
conjugaciones y traducciones. Los IDs se resuelven contra los catálogos
locales; no se usan palabras o nombres de formas libres como sustituto de
identidad.

Una frase es elegible cuando se cumplen todas estas condiciones:

```text
rules_in_use(phrase) ⊆ selected_grammar_rules
vocabulary_in_use(phrase) - particles ⊆ general_vocabulary_deck
conjugations_in_use(phrase) ⊆ selected_conjugations
```

El deck general representa las palabras de vocabulario guardadas en los
decks del alumno. Las partículas gramaticales, por ejemplo は, で y に, no se
exigen como palabras de vocabulario. La frase debe anotar las unidades
necesarias para poder aplicar esa excepción sin quitar del inventario las
reglas gramaticales que se practican.

Dos o más reglas pueden aparecer en la misma frase si todas las reglas en uso
están seleccionadas. La anotación debe permitir saber qué reglas aparecen en
cada frase y distinguir las que se evalúan. Los detalles de offsets, límites
de palabra y representación normalizada de conjugaciones se concretarán en el
esquema de datos antes de implementar el generador.

Las estadísticas se contabilizan por regla presente en la frase: cada intento
aporta como máximo un resultado por `RuleId` de esa frase, aunque la misma
regla aparezca más de una vez.

## Generación local

El modelo se ejecutará en un entorno de contenedor local, fuera de la app. El
batch se genera a partir del catálogo de reglas y debe respetar un contrato
JSON que permita comprobar IDs y referencias antes de importar.

Las frases generadas son contenido borrador hasta superar validación. El
pipeline debe comprobar que las reglas, palabras y conjugaciones referidas
existen, que la frase satisface los criterios de elegibilidad y que las
traducciones corresponden a los idiomas declarados. La validación lingüística
debe conservar un estado explícito; generar o validar el JSON no equivale a
revisión por hablantes nativos.

## Distribución y ciclo de vida del corpus

Se medirá el tamaño del corpus generado antes de decidir si se distribuye
completo dentro de la app o por descargas parciales. Si el tamaño compromete
la funcionalidad, se habilitarán packs parciales y/o se retirarán frases muy
usadas del conjunto activo. La fuente JSON versionada debe seguir siendo la
referencia para poder reconstruir los datos importados.

La descarga parcial y la política para retirar frases son decisiones
condicionadas al tamaño real del corpus, todavía no implementadas. Los datos
que ya estén disponibles deben seguir funcionando offline.
