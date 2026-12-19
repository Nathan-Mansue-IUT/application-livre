# La minification est désactivée en version 1 (minifyEnabled false).
# Si elle est activée, conserver les DTO lus par Gson par réflexion :
-keep class fr.but.bibliotheque.data.remote.dto.** { *; }
-keep class fr.but.bibliotheque.data.backup.dto.** { *; }
