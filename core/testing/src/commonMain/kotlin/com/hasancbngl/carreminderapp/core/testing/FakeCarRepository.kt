package com.hasancbngl.carreminderapp.core.testing

import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.car.CarSnapshot
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.car.normalizePlate
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.tracking.nextMtvDate
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

/**
 * In-memory [CarRepository] that behaves like the real one for the parts screens rely on.
 * Set [error] to make every write fail with that error.
 */
class FakeCarRepository : CarRepository {
    val cars = MutableStateFlow<List<Car>>(emptyList())
    val kmEntries = MutableStateFlow<List<KmEntry>>(emptyList())
    val history = MutableStateFlow<List<HistoryRecord>>(emptyList())
    var error: DataError.Local? = null
    private var nextId = 1_000L

    fun put(car: Car, vararg entries: KmEntry) {
        cars.update { list -> list.filterNot { it.id == car.id } + car }
        kmEntries.update { it + entries.map { e -> e.copy(carId = car.id, id = if (e.id == 0L) nextId++ else e.id) } }
    }

    private fun entriesOf(carId: Long, all: List<KmEntry>) = all.filter { it.carId == carId }
        .sortedWith(compareByDescending<KmEntry> { it.date }.thenByDescending { it.id })

    override fun observeCars(): Flow<List<CarWithKm>> = combine(cars, kmEntries) { c, k ->
        c.map { CarWithKm(it, entriesOf(it.id, k)) }
    }

    override fun observeCar(id: Long): Flow<CarWithKm?> = combine(cars, kmEntries) { c, k ->
        c.firstOrNull { it.id == id }?.let { CarWithKm(it, entriesOf(id, k)) }
    }

    override fun observeHistory(carId: Long): Flow<List<HistoryRecord>> = history.map { list ->
        list.filter { it.carId == carId }.sortedWith(compareByDescending<HistoryRecord> { it.date }.thenByDescending { it.id })
    }

    override suspend fun addCar(car: Car, currentKm: Int, today: LocalDate): Result<Long, DataError.Local> {
        error?.let { return Result.Error(it) }
        val plate = normalizePlate(car.plate)
        if (cars.value.any { it.plate == plate }) return Result.Error(DataError.Local.ALREADY_EXISTS)
        val id = nextId++
        put(
            car.copy(id = id, plate = plate, mtvNextDueDate = if (car.isMtvEnabled) nextMtvDate(today) else null),
            KmEntry(carId = id, km = currentKm, date = today),
        )
        return Result.Success(id)
    }

    override suspend fun updateCar(car: Car, currentKm: Int, today: LocalDate): EmptyResult<DataError.Local> {
        error?.let { return Result.Error(it) }
        val stored = cars.value.firstOrNull { it.id == car.id } ?: return Result.Error(DataError.Local.NOT_FOUND)
        val plate = normalizePlate(car.plate)
        if (cars.value.any { it.plate == plate && it.id != car.id }) return Result.Error(DataError.Local.ALREADY_EXISTS)
        val mtv = when {
            !car.isMtvEnabled -> null
            stored.isMtvEnabled && stored.mtvNextDueDate != null -> stored.mtvNextDueDate
            else -> nextMtvDate(today)
        }
        cars.update { list -> list.map { if (it.id == car.id) car.copy(plate = plate, mtvNextDueDate = mtv) else it } }
        val latest = entriesOf(car.id, kmEntries.value).firstOrNull()
        if (latest == null || currentKm > latest.km) saveKm(car.id, currentKm, today)
        return Result.Success(Unit)
    }

    override suspend fun deleteCar(id: Long): EmptyResult<DataError.Local> {
        error?.let { return Result.Error(it) }
        if (cars.value.none { it.id == id }) return Result.Error(DataError.Local.NOT_FOUND)
        cars.update { list -> list.filterNot { it.id == id } }
        kmEntries.update { list -> list.filterNot { it.carId == id } }
        history.update { list -> list.filterNot { it.carId == id } }
        return Result.Success(Unit)
    }

    override suspend fun saveKm(carId: Long, km: Int, date: LocalDate): EmptyResult<DataError.Local> {
        error?.let { return Result.Error(it) }
        val sameDay = kmEntries.value.firstOrNull { it.carId == carId && it.date == date }
        if (sameDay != null) {
            kmEntries.update { list -> list.map { if (it.id == sameDay.id) it.copy(km = km) else it } }
        } else {
            kmEntries.update { it + KmEntry(id = nextId++, carId = carId, km = km, date = date) }
        }
        return Result.Success(Unit)
    }

    override suspend fun markDone(updatedCar: Car, record: HistoryRecord): EmptyResult<DataError.Local> {
        error?.let { return Result.Error(it) }
        cars.update { list -> list.map { if (it.id == updatedCar.id) updatedCar else it } }
        history.update { it + record.copy(id = nextId++, carId = updatedCar.id) }
        val latest = entriesOf(updatedCar.id, kmEntries.value).firstOrNull()
        val km = record.km
        if (km != null && (latest == null || km > latest.km)) {
            saveKm(updatedCar.id, km, if (latest != null && latest.date > record.date) latest.date else record.date)
        }
        return Result.Success(Unit)
    }

    override suspend fun updateHistoryRecord(record: HistoryRecord): EmptyResult<DataError.Local> {
        error?.let { return Result.Error(it) }
        if (history.value.none { it.id == record.id }) return Result.Error(DataError.Local.NOT_FOUND)
        history.update { list -> list.map { if (it.id == record.id) record else it } }
        return Result.Success(Unit)
    }

    override suspend fun deleteHistoryRecord(id: Long): EmptyResult<DataError.Local> {
        error?.let { return Result.Error(it) }
        if (history.value.none { it.id == id }) return Result.Error(DataError.Local.NOT_FOUND)
        history.update { list -> list.filterNot { it.id == id } }
        return Result.Success(Unit)
    }

    override suspend fun snapshot(carId: Long): Result<CarSnapshot, DataError.Local> {
        val car = cars.value.firstOrNull { it.id == carId } ?: return Result.Error(DataError.Local.NOT_FOUND)
        return Result.Success(
            CarSnapshot(car, kmEntries.value.filter { it.carId == carId }, history.value.filter { it.carId == carId }),
        )
    }

    override suspend fun restore(snapshot: CarSnapshot): EmptyResult<DataError.Local> {
        error?.let { return Result.Error(it) }
        val id = snapshot.car.id
        cars.update { list -> list.map { if (it.id == id) snapshot.car else it } }
        kmEntries.update { list -> list.filterNot { it.carId == id } + snapshot.kmEntries }
        history.update { list -> list.filterNot { it.carId == id } + snapshot.historyRecords }
        return Result.Success(Unit)
    }
}
