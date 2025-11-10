package cc.martincao.yuri.model

import android.os.Build
import androidx.annotation.RequiresApi
import java.util.Date
import java.time.ZoneId
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class Event {
    var id: Long = 0
    var title: String = ""
    @RequiresApi(Build.VERSION_CODES.O)
    var date: LocalDate = LocalDate.now()
    var colorIndex: Int = 1
    var iconResId: Int = 0

    // No-argument constructor
    constructor() {
    }

    constructor(id: Long, title: String, date: LocalDate, colorIndex: Int, iconResId: Int) {
        this.id = id
        this.title = title
        this.date = date
        this.colorIndex = colorIndex
        this.iconResId = iconResId
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun hasDaysToNow(): Int {
        val zone: ZoneId = ZoneId.systemDefault()
        val today: LocalDate = LocalDate.now(zone)
        return ChronoUnit.DAYS.between(today, date).toInt()
    }

    // Manual implementation of equals
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null) {
            return false
        }
        if (javaClass != other.javaClass) {
            return false
        }
        val event = other as Event
        if (id != event.id) {
            return false
        }
        if (title != event.title) {
            return false
        }
        if (date != event.date) {
            return false
        }
        if (colorIndex != event.colorIndex) {
            return false
        }
        if (iconResId != event.iconResId) {
            return false
        }
        return true
    }

    // Manual implementation of hashCode
    override fun hashCode(): Int {
        val prime = 31
        var result = 1
        result = prime * result + id.hashCode()
        result = prime * result + title.hashCode()
        result = prime * result + date.hashCode()
        result = prime * result + colorIndex
        result = prime * result + iconResId
        return result
    }

    // Manual implementation of toString
    override fun toString(): String {
        val sb = StringBuilder()
        sb.append("Event(id=")
        sb.append(id)
        sb.append(", title='")
        sb.append(title)
        sb.append("', date=")
        sb.append(date)
        sb.append(", colorIndex=")
        sb.append(colorIndex)
        sb.append(", iconResId=")
        sb.append(iconResId)
        sb.append(")")
        return sb.toString()
    }

    // Manual implementation of copy
    fun copy(
        id: Long = this.id,
        title: String = this.title,
        date: LocalDate = this.date,
        colorIndex: Int = this.colorIndex,
        iconResId: Int = this.iconResId
    ): Event {
        return Event(id, title, date, colorIndex, iconResId)
    }
}
