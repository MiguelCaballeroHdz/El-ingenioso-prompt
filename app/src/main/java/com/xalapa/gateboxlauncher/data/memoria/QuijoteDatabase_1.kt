
package com.xalapa.gateboxlauncher.data.memoria
import androidx.room.*
@Entity data class Hazana(@PrimaryKey val id: String, val fecha: String, val texto: String, val personaje: String, val persona: String)
@Dao interface HazanaDao {
    @Query("SELECT * FROM Hazana ORDER BY fecha DESC") suspend fun todas(): List<Hazana>
    @Insert suspend fun insert(h: Hazana)
    @Query("DELETE FROM Hazana WHERE fecha < :limite") suspend fun olvidar(limite: String)
}
@Database(entities = [Hazana::class], version = 1) abstract class DB: RoomDatabase() { abstract fun dao(): HazanaDao }
