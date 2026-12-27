package com.hasancbngl.carreminderapp.core.data.car

import com.hasancbngl.carreminderapp.core.data.transaction.DatabaseTransactor
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.CarLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.car.CarSnapshot
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.car.normalizePlate
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecordLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.km.KmEntryLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.tracking.nextMtvDate
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import com.hasancbngl.carreminderapp.core.domain.util.asEmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.datetime.LocalDate

/**
 * Combines the stored cars with their km entries and history. The newest km entry is a car's
 * current km. Plates are normalized before every write, so the unique plate index compares like
 * for like.
 */
class LocalCarRepository(
    private val carDataSource: CarLocalDataSource,
    private val kmEntryDataSource: KmEntryLocalDataSource,
    private val historyDataSource: HistoryRecordLocalDataSource,
    private val transactor: DatabaseTransactor,
) : CarRepository {

    override fun observeCars(): Flow<List<CarWithKm>> = combine(
        carDataSource.observeCars(),
        kmEntryDataSource.observeAllEntries(),
    ) { cars, entries ->
        val entriesByCar = entries.groupBy { it.carId }
        cars.map { car -> CarWithKm(car = car, kmEntries = entriesByCar[car.id].orEmpty()) }
    }.distinctUntilChanged()

    override fun observeCar(id: Long): Flow<CarWithKm?> = combine(
        carDataSource.observeCar(id),
        kmEntryDataSource.observeEntries(id),
    ) { car, entries ->
        car?.let { CarWithKm(car = it, kmEntries = entries) }
    }.distinctUntilChanged()

    override fun observeHistory(carId: Long): Flow<List<HistoryRecord>> =
        historyDataSource.observeRecords(carId).distinctUntilChanged()

    override suspend fun addCar(
        car: Car,
        currentKm: Int,
        today: LocalDate,
    ): Result<Long, DataError.Local> = transactor.inTransaction {
        val prepared = car.withNormalizedPlate().withMtvDate(previous = null, today = today)
        when (val inserted = carDataSource.insertCar(prepared)) {
            is Result.Error -> inserted
            is Result.Success -> {
                val carId = inserted.data
                val oilChangeReading = car.lastOilChangeDate < today && car.lastOilChangeKm < currentKm
                val earlier = if (oilChangeReading) {
                    kmEntryDataSource.insertEntry(
                        KmEntry(carId = carId, km = car.lastOilChangeKm, date = car.lastOilChangeDate),
                    )
                } else {
                    Result.Success(0L)
                }
                when (earlier) {
                    is Result.Error -> earlier
                    is Result.Success -> kmEntryDataSource
                        .insertEntry(KmEntry(carId = carId, km = currentKm, date = today))
                        .map { carId }
                }
            }
        }
    }

    override suspend fun updateCar(
        car: Car,
        currentKm: Int,
        today: LocalDate,
    ): EmptyResult<DataError.Local> = transactor.inTransaction {
        when (val stored = carDataSource.getCar(car.id)) {
            is Result.Error -> stored
            is Result.Success -> {
                val prepared = car.withNormalizedPlate().withMtvDate(previous = stored.data, today = today)
                when (val updated = carDataSource.updateCar(prepared)) {
                    is Result.Error -> updated
                    is Result.Success -> saveKmIfHigher(car.id, currentKm, today)
                }
            }
        }
    }

    override suspend fun deleteCar(id: Long): EmptyResult<DataError.Local> =
        carDataSource.deleteCar(id)

    override suspend fun saveKm(carId: Long, km: Int, date: LocalDate): EmptyResult<DataError.Local> =
        transactor.inTransaction { upsertKm(carId, km, date) }

    override suspend fun markDone(
        updatedCar: Car,
        record: HistoryRecord,
    ): EmptyResult<DataError.Local> = transactor.inTransaction {
        when (val updated = carDataSource.updateCar(updatedCar)) {
            is Result.Error -> updated
            is Result.Success -> when (val inserted = historyDataSource.insertRecord(record.copy(carId = updatedCar.id))) {
                is Result.Error -> inserted
                is Result.Success -> record.km
                    ?.let { saveKmIfHigher(updatedCar.id, it, record.date) }
                    ?: Result.Success(Unit)
            }
        }
    }

    override suspend fun updateHistoryRecord(record: HistoryRecord): EmptyResult<DataError.Local> =
        historyDataSource.updateRecord(record)

    override suspend fun deleteHistoryRecord(id: Long): EmptyResult<DataError.Local> =
        historyDataSource.deleteRecord(id)

    override suspend fun snapshot(carId: Long): Result<CarSnapshot, DataError.Local> {
        val car = when (val result = carDataSource.getCar(carId)) {
            is Result.Error -> return result
            is Result.Success -> result.data
        }
        val entries = when (val result = kmEntryDataSource.getEntries(carId)) {
            is Result.Error -> return result
            is Result.Success -> result.data
        }
        return historyDataSource.getRecords(carId).map { records ->
            CarSnapshot(car = car, kmEntries = entries, historyRecords = records)
        }
    }

    override suspend fun restore(snapshot: CarSnapshot): EmptyResult<DataError.Local> =
        transactor.inTransaction {
            val carId = snapshot.car.id
            when (val updated = carDataSource.updateCar(snapshot.car)) {
                is Result.Error -> updated
                is Result.Success -> when (val km = kmEntryDataSource.replaceEntries(carId, snapshot.kmEntries)) {
                    is Result.Error -> km
                    is Result.Success -> historyDataSource.replaceRecords(carId, snapshot.historyRecords)
                }
            }
        }

    /**
     * Saves [km] when it is above the current km. The entry is dated [date], or the newest
     * entry's date when that is later, so the newest entry always holds the highest km.
     */
    private suspend fun saveKmIfHigher(carId: Long, km: Int, date: LocalDate): EmptyResult<DataError.Local> {
        val entries = when (val result = kmEntryDataSource.getEntries(carId)) {
            is Result.Error -> return result
            is Result.Success -> result.data
        }
        val latest = entries.firstOrNull()
        if (latest != null && km <= latest.km) return Result.Success(Unit)
        val entryDate = if (latest != null && latest.date > date) latest.date else date
        return upsertKm(carId, km, entryDate, entries)
    }

    private suspend fun upsertKm(
        carId: Long,
        km: Int,
        date: LocalDate,
        knownEntries: List<KmEntry>? = null,
    ): EmptyResult<DataError.Local> {
        val entries = knownEntries ?: when (val result = kmEntryDataSource.getEntries(carId)) {
            is Result.Error -> return result
            is Result.Success -> result.data
        }
        val sameDay = entries.firstOrNull { it.date == date }
        return if (sameDay != null) {
            kmEntryDataSource.updateEntry(sameDay.copy(km = km))
        } else {
            kmEntryDataSource.insertEntry(KmEntry(carId = carId, km = km, date = date)).asEmptyResult()
        }
    }

    private fun Car.withNormalizedPlate(): Car = copy(plate = normalizePlate(plate))

    /** Keeps a stored MTV date, starts one when MTV is switched on and clears it when off. */
    private fun Car.withMtvDate(previous: Car?, today: LocalDate): Car = copy(
        mtvNextDueDate = when {
            !isMtvEnabled -> null
            previous?.isMtvEnabled == true && previous.mtvNextDueDate != null -> previous.mtvNextDueDate
            else -> nextMtvDate(today)
        },
    )
}
