package com.example.bazipaipan.model

data class BirthFormState(
    val calendarMode: CalendarMode = CalendarMode.SOLAR,
    val gender: Gender = Gender.MALE,
    val yearText: String = "1995",
    val monthText: String = "8",
    val dayText: String = "18",
    val isLeapMonth: Boolean = false,
    val timeSlot: BirthTimeSlot = BirthTimeSlot.CHEN,
    val minuteText: String = "30",
)

data class BaziUiState(
    val form: BirthFormState = BirthFormState(),
    val report: BaziReport? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)
