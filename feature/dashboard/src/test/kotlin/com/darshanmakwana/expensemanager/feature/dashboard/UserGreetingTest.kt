package com.darshanmakwana.expensemanager.feature.dashboard

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class UserGreetingTest {

    @Test
    fun morningHoursReturnMorningGreeting() {
        assertThat(currentGreetingPeriod(hourOfDay = 5)).isEqualTo(GreetingPeriod.MORNING)
        assertThat(currentGreetingPeriod(hourOfDay = 11)).isEqualTo(GreetingPeriod.MORNING)
    }

    @Test
    fun afternoonHoursReturnAfternoonGreeting() {
        assertThat(currentGreetingPeriod(hourOfDay = 12)).isEqualTo(GreetingPeriod.AFTERNOON)
        assertThat(currentGreetingPeriod(hourOfDay = 16)).isEqualTo(GreetingPeriod.AFTERNOON)
    }

    @Test
    fun eveningHoursReturnEveningGreeting() {
        assertThat(currentGreetingPeriod(hourOfDay = 17)).isEqualTo(GreetingPeriod.EVENING)
        assertThat(currentGreetingPeriod(hourOfDay = 20)).isEqualTo(GreetingPeriod.EVENING)
    }

    @Test
    fun nightAndEarlyHoursReturnWelcomeGreeting() {
        assertThat(currentGreetingPeriod(hourOfDay = 21)).isEqualTo(GreetingPeriod.NIGHT)
        assertThat(currentGreetingPeriod(hourOfDay = 0)).isEqualTo(GreetingPeriod.NIGHT)
        assertThat(currentGreetingPeriod(hourOfDay = 4)).isEqualTo(GreetingPeriod.NIGHT)
    }
}
