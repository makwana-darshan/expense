package com.darshanmakwana.expensemanager.feature.dashboard

import androidx.annotation.StringRes
import java.util.Calendar

enum class GreetingPeriod(@StringRes val labelRes: Int) {
    MORNING(R.string.greeting_morning),
    AFTERNOON(R.string.greeting_afternoon),
    EVENING(R.string.greeting_evening),
    NIGHT(R.string.greeting_welcome),
}

fun currentGreetingPeriod(
    hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
): GreetingPeriod = when (hourOfDay) {
    in 5..11 -> GreetingPeriod.MORNING
    in 12..16 -> GreetingPeriod.AFTERNOON
    in 17..20 -> GreetingPeriod.EVENING
    else -> GreetingPeriod.NIGHT
}
