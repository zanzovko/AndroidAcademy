package hr.ferit.zanzovko.dz4.data

/**
 * Drži auth token u memoriji. Zadaća dopušta spremanje "proizvoljno",
 * a ovo je najjednostavnije: token živi dok je app pokrenut.
 * (Ako želiš da preživi restart, ovo bi se zamijenilo s DataStore/SharedPreferences.)
 */
class TokenProvider {
    @Volatile
    var token: String? = null
}
