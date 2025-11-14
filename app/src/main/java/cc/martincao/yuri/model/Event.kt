package cc.martincao.yuri.model

import android.os.Build
import androidx.annotation.RequiresApi
import java.util.Date
import java.time.ZoneId
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class Event(
    var id: Long = 0,
    var title: String = "",
    var date: LocalDate = LocalDate.now(),
    var colorIndex: Int = 1,
    var iconResId: Int = 0,
) {
    val daysToNow: Int
        get() {
            val zone: ZoneId = ZoneId.systemDefault()
            val today: LocalDate = LocalDate.now(zone)
            return ChronoUnit.DAYS.between(today, date).toInt()
        }


}
