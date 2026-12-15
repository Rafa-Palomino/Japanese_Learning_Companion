Japanese Learning Companion local dictionary assets

jmdict-spa-3.6.2.json.gz
jmdict-eng-3.6.2.json.gz
Source: https://github.com/scriptin/jmdict-simplified
Upstream: Electronic Dictionary Research and Development Group (EDRDG)
Release: 3.6.2+20260824122934
License: CC BY-SA 4.0, including JMdict/EDRDG obligations

kanjidic2-all-3.6.2.json.gz
Source: https://github.com/scriptin/jmdict-simplified
Upstream: Electronic Dictionary Research and Development Group (EDRDG)
Release: 3.6.2+20260824122934
License: CC BY-SA 4.0, including KANJIDIC2/EDRDG obligations

Current implementation: the importer combines the Spanish and English JMdict
assets, and resolves Spanish glosses first with English as fallback.
KANJIDIC2's all-language asset is included, but the importer currently stores
only Spanish and English meanings. All source files are bundled offline and
the application does not currently download dictionaries at runtime.

Multilingual study (2026-10-27; not implemented): for any selected dictionary
language, use English as the only fallback when a gloss is missing. Do not use
Spanish implicitly for another selected language. JMdict language-specific
packs are available from jmdict-simplified; its French pack in release
3.6.2+20261026175559 covered 15,336 entries and was about 651 KB compressed.
The bundled KANJIDIC2 all-language asset already contains French meanings for
2,066 of 13,108 characters, but the current importer drops them. These figures
are release-specific, not guaranteed coverage for future versions.

The proposed runtime pack download, additional-language persistence,
attribution and offline/error handling are architecture work, not available
features. See `architecture/01-DATA-LAYER.md` and
`architecture/06-OFFLINE-FIRST.md`.

jlpt-classifications.json.gz
Source: https://github.com/jkindrix/japanese-language-data
Upstream: Jonathan Waller JLPT Resources, stephenmk/yomitan-jlpt-vocab,
davidluzgouveia/kanji-data
License: CC BY-SA 4.0 redistribution, with CC BY 4.0 attribution for Waller
data and the applicable upstream license obligations

JLPT classifications are external community data and are not official JLPT
properties. They are stored separately from JMdict and KANJIDIC2. Vocabulary
classifications preserve the JMdict sequence, Japanese form, reading, and
level because one JMdict sequence can have multiple classified forms.
