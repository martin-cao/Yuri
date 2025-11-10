package cc.martincao.yuri.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val date: String,
    // Store an index (e.g., 1, 2, or 3) to map to your cardViewColor attributes
    val colorIndex: Int,
    // Store the resource ID for the icon
    val iconResId: Int
)
