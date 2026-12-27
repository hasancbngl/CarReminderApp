package com.hasancbngl.carreminderapp.core.data.car

import com.hasancbngl.carreminderapp.core.data.transaction.DatabaseTransactor
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.CarLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecordLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.km.KmEntryLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Error
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

fun testCar(id: Long = 0, plate: String = "34 ABC 123") = Car(
    id = id,
    plate = plate,
    name = "Fiat Egea 2021",
    insuranceEndDate = LocalDate(2027, 3, 14),
    kaskoEndDate = null,
    nextInspectionDate = LocalDate(2027, 8, 20),
    inspectionInterval = InspectionInterval.ONE_YEAR,
    oilChangeIntervalKm = 10_000,
    oilChangeTimeLimitMonths = null,
    lastOilChangeKm = 84_000,
    lastOilChangeDate = LocalDate(2026, 9, 1),
    isMtvEnabled = true,
)

class FakeCarLocalDataSource : CarLocalDataSource {
    val cars = MutableStateFlow<List<Car>>(emptyList())
    var nextId = 100L
    var insertError: DataError.Local? = null
    var updateError: DataError.Local? = null
    var deleteError: DataError.Local? = null

    override fun observeCars(): Flow<List<Car>> = cars

    override fun observeCar(id: Long): Flow<Car?> = cars.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getCar(id: Long): Result<Car, DataError.Local> =
        cars.value.firstOrNull { it.id == id }?.let { Result.Success(it) } ?: Result.Error(DataError.Local.NOT_FOUND)

    override suspend fun insertCar(car: Car): Result<Long, DataError.Local> {
        insertError?.let { return Result.Error(it) }
        val id = nextId++
        cars.update { it + car.copy(id = id) }
        return Result.Success(id)
    }

    override suspend fun updateCar(car: Car): EmptyResult<DataError.Local> {
        updateError?.let { return Result.Error(it) }
        if (cars.value.none { it.id == car.id }) return Result.Error(DataError.Local.NOT_FOUND)
        cars.update { list -> list.map { if (it.id == car.id) car else it } }
        return Result.Success(Unit)
    }

    override suspend fun deleteCar(id: Long): EmptyResult<DataError.Local> {
        deleteError?.let { return Result.Error(it) }
        cars.update { list -> list.filterNot { it.id == id } }
        return Result.Success(Unit)
    }
}

class FakeKmEntryLocalDataSource : KmEntryLocalDataSource {
    val entries = MutableStateFlow<List<KmEntry>>(emptyList())
    var nextId = 500L
    var insertError: DataError.Local? = null

    override fun observeAllEntries(): Flow<List<KmEntry>> = entries.map { it.sortedNewestFirst() }

    override fun observeEntries(carId: Long): Flow<List<KmEntry>> =
        entries.map { list -> list.filter { it.carId == carId }.sortedNewestFirst() }

    override suspend fun getEntries(carId: Long): Result<List<KmEntry>, DataError.Local> =
        Result.Success(entries.value.filter { it.carId == carId }.sortedNewestFirst())

    override suspend fun insertEntry(entry: KmEntry): Result<Long, DataError.Local> {
        insertError?.let { return Result.Error(it) }
        val id = nextId++
        entries.update { it + entry.copy(id = id) }
        return Result.Success(id)
    }

    override suspend fun updateEntry(entry: KmEntry): EmptyResult<DataError.Local> {
        if (entries.value.none { it.id == entry.id }) return Result.Error(DataError.Local.NOT_FOUND)
        entries.update { list -> list.map { if (it.id == entry.id) entry else it } }
        return Result.Success(Unit)
    }

    override suspend fun replaceEntries(carId: Long, entries: List<KmEntry>): EmptyResult<DataError.Local> {
        this.entries.update { list -> list.filterNot { it.carId == carId } + entries }
        return Result.Success(Unit)
    }

    private fun List<KmEntry>.sortedNewestFirst(): List<KmEntry> =
        sortedWith(compareBy<KmEntry>({ it.carId }).thenByDescending { it.date }.thenByDescending { it.id })
}

class FakeHistoryRecordLocalDataSource : HistoryRecordLocalDataSource {
    val records = MutableStateFlow<List<HistoryRecord>>(emptyList())
    var nextId = 900L
    var insertError: DataError.Local? = null

    override fun observeRecords(carId: Long): Flow<List<HistoryRecord>> =
        records.map { list -> list.filter { it.carId == carId }.newestFirst() }

    override suspend fun getRecords(carId: Long): Result<List<HistoryRecord>, DataError.Local> =
        Result.Success(records.value.filter { it.carId == carId }.newestFirst())

    override suspend fun insertRecord(record: HistoryRecord): Result<Long, DataError.Local> {
        insertError?.let { return Result.Error(it) }
        val id = nextId++
        records.update { it + record.copy(id = id) }
        return Result.Success(id)
    }

    override suspend fun updateRecord(record: HistoryRecord): EmptyResult<DataError.Local> {
        if (records.value.none { it.id == record.id }) return Result.Error(DataError.Local.NOT_FOUND)
        records.update { list -> list.map { if (it.id == record.id) record else it } }
        return Result.Success(Unit)
    }

    override suspend fun deleteRecord(id: Long): EmptyResult<DataError.Local> {
        if (records.value.none { it.id == id }) return Result.Error(DataError.Local.NOT_FOUND)
        records.update { list -> list.filterNot { it.id == id } }
        return Result.Success(Unit)
    }

    override suspend fun replaceRecords(carId: Long, records: List<HistoryRecord>): EmptyResult<DataError.Local> {
        this.records.update { list -> list.filterNot { it.carId == carId } + records }
        return Result.Success(Unit)
    }

    private fun List<HistoryRecord>.newestFirst() =
        sortedWith(compareByDescending<HistoryRecord> { it.date }.thenByDescending { it.id })
}

/** Runs the block inline and records what each transaction returned. */
class FakeDatabaseTransactor : DatabaseTransactor {
    val results = mutableListOf<Result<*, *>>()

    val rolledBack: Boolean get() = results.lastOrNull() is Result.Error

    override suspend fun <T, E : Error> inTransaction(block: suspend () -> Result<T, E>): Result<T, E> =
        block().also { results += it }
}
