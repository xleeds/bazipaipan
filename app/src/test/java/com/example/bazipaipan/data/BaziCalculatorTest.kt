package com.example.bazipaipan.data

import com.example.bazipaipan.model.BirthInput
import com.example.bazipaipan.model.BirthTimeSlot
import com.example.bazipaipan.model.CalendarMode
import com.example.bazipaipan.model.Gender
import org.junit.Test

class BaziCalculatorTest {

    @Test
    fun calculate_defaultInput() {
        val calculator = BaziCalculator()
        calculator.calculate(
            BirthInput(
                calendarMode = CalendarMode.SOLAR,
                gender = Gender.MALE,
                year = 1995,
                month = 8,
                day = 18,
                isLeapMonth = false,
                timeSlot = BirthTimeSlot.CHEN,
                minute = 30,
            ),
        )
    }
}
