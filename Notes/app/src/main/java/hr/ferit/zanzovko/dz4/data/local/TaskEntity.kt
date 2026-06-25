package hr.ferit.zanzovko.dz4.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val isSynced: Boolean = true
)
