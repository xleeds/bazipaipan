package com.example.bazipaipan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.bazipaipan.data.BaziCalculator
import com.example.bazipaipan.model.BaziUiState
import com.example.bazipaipan.model.BirthFormState
import com.example.bazipaipan.model.BirthInput
import com.example.bazipaipan.model.BirthTimeSlot
import com.example.bazipaipan.model.CalendarMode
import com.example.bazipaipan.model.Gender

class MainViewModel(
    private val calculator: BaziCalculator = BaziCalculator(),
) : ViewModel() {

    var uiState by mutableStateOf(BaziUiState())
        private set

    init {
        calculate()
    }

    fun setCalendarMode(mode: CalendarMode) = updateForm { copy(calendarMode = mode) }

    fun setGender(gender: Gender) = updateForm { copy(gender = gender) }

    fun setYear(value: String) = updateDigits(value, 4) { copy(yearText = it) }

    fun setMonth(value: String) = updateDigits(value, 2) { copy(monthText = it) }

    fun setDay(value: String) = updateDigits(value, 2) { copy(dayText = it) }

    fun setMinute(value: String) = updateDigits(value, 2) { copy(minuteText = it) }

    fun setLeapMonth(isLeap: Boolean) = updateForm { copy(isLeapMonth = isLeap) }

    fun setTimeSlot(slot: BirthTimeSlot) = updateForm { copy(timeSlot = slot) }

    fun calculate() {
        uiState = uiState.copy(isLoading = true, error = null)
        runCatching {
            calculator.calculate(uiState.form.toBirthInput())
        }.onSuccess { report ->
            uiState = uiState.copy(
                report = report,
                isLoading = false,
                error = null,
            )
        }.onFailure { throwable ->
            uiState = uiState.copy(
                isLoading = false,
                error = throwable.message ?: "排盘失败，请检查输入后重试。",
            )
        }
    }

    private fun BirthFormState.toBirthInput(): BirthInput {
        val year = yearText.toIntOrNull() ?: error("请输入正确的出生年份")
        val month = monthText.toIntOrNull() ?: error("请输入正确的出生月份")
        val day = dayText.toIntOrNull() ?: error("请输入正确的出生日期")
        val minute = minuteText.toIntOrNull() ?: 30

        require(year in 1800..2199) { "年份请填写 1800-2199 之间的整数" }
        require(month in 1..12) { "月份请填写 1-12" }
        require(day in 1..31) { "日期请填写 1-31" }
        require(minute in 0..59) { "分钟请填写 0-59" }

        return BirthInput(
            calendarMode = calendarMode,
            gender = gender,
            year = year,
            month = month,
            day = day,
            isLeapMonth = isLeapMonth,
            timeSlot = timeSlot,
            minute = minute,
        )
    }

    private fun updateDigits(
        value: String,
        limit: Int,
        transform: BirthFormState.(String) -> BirthFormState,
    ) {
        val digits = value.filter(Char::isDigit).take(limit)
        updateForm { transform(digits) }
    }

    private fun updateForm(transform: BirthFormState.() -> BirthFormState) {
        uiState = uiState.copy(
            form = uiState.form.transform(),
            error = null,
        )
    }
}
