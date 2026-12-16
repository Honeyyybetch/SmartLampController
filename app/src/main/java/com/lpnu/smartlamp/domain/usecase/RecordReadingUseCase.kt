package com.lpnu.smartlamp.domain.usecase

import com.lpnu.smartlamp.domain.logic.RecordPolicy
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.domain.repository.HistoryRepository

/** Local Storage (Л.Р. №5): запис у Room за правилами RecordPolicy. Повертає id або null. */
class RecordReadingUseCase(private val history: HistoryRepository) {
    private var last: RecordPolicy.Last? = null

    suspend operator fun invoke(record: SensorRecord, fast: Boolean): Long? {
        if (!RecordPolicy.shouldRecord(last, record.timestamp, record.sensorValue, record.actionTriggered, fast)) {
            return null
        }
        last = RecordPolicy.Last(record.timestamp, record.sensorValue, record.actionTriggered)
        return history.save(record)
    }

    fun reset() {
        last = null
    }
}
