package org.justcook.stockage

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import org.justcook.stockage.base.Base
import java.security.MessageDigest
import kotlin.time.Instant

private const val FICHIER = "justcook.db"

/**
 * Ouvre la base de l'app, avec les aliments livrés avec elle ; la crée la
 * première fois, la fait migrer après une mise à jour.
 */
fun ouvrirStockage(contexte: Context, heure: Instant): Stockage {
    fun lire(fichier: String) = contexte.assets.open(fichier).use { it.readBytes().decodeToString() }
    val referentiel = Referentiel(lire("aliments.json"), lire("categories.json"))
    return Stockage(ouvrirPilote(contexte, FICHIER), referentiel).apply { chargerReferentiel(heure) }
}

internal actual fun sha1(octets: ByteArray): ByteArray = MessageDigest.getInstance("SHA-1").digest(octets)

internal fun ouvrirPilote(
    contexte: Context,
    fichier: String,
    schema: SqlSchema<QueryResult.Value<Unit>> = Base.Schema,
): SqlDriver = AndroidSqliteDriver(schema, contexte, fichier, callback = Ouverture(schema))

private class Ouverture(schema: SqlSchema<QueryResult.Value<Unit>>) :
    AndroidSqliteDriver.Callback(schema, *emptyArray<AfterVersion>()) {
    /** Après les migrations, qui peuvent avoir à reconstruire une table visée par une autre. */
    override fun onOpen(db: SupportSQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    /** Android effacerait une base abîmée : elle reste, pour être réparée, et l'ouverture échoue. */
    override fun onCorruption(db: SupportSQLiteDatabase) = Unit
}
