package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ParkingRepository
import com.example.data.local.AppDatabase
import com.example.domain.PlateInput
import com.example.domain.SpotStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: ParkingRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ParkingRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun appName_matchesEsiParki() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("اسی پارکی", appName)
    }

    @Test
    fun repository_seeds30Spots_andManagesFullParkingLifecycle() = runTest {
        repository.ensureInitialized()
        val initialSpots = repository.spotsFlow.first()
        assertEquals(30, initialSpots.size)
        assertTrue(initialSpots.all { it.statusEnum == SpotStatus.AVAILABLE })

        val plate = PlateInput(part1 = "45", letter = "س", part2 = "789", iranCode = "22")
        val reserveResult = repository.registerVehicle(
            spotNumber = 7,
            plate = plate,
            driverName = "رضا",
            driverPhone = "09120000000",
            notes = "",
            isReservation = true,
            nowMillis = 1_000_000L
        )
        assertTrue(reserveResult.isSuccess)

        // Duplicate plate on another spot must fail
        val duplicateResult = repository.registerVehicle(
            spotNumber = 8,
            plate = plate,
            driverName = "",
            driverPhone = "",
            notes = "",
            isReservation = false,
            nowMillis = 1_060_000L
        )
        assertTrue(duplicateResult.isFailure)

        // Convert reservation to occupied
        val entryTime = 2_000_000L
        assertTrue(repository.convertReservationToOccupied(7, nowMillis = entryTime).isSuccess)
        val occupiedSpots = repository.spotsFlow.first()
        assertEquals(SpotStatus.OCCUPIED, occupiedSpots.first { it.spotNumber == 7 }.statusEnum)

        // Checkout after 2 hours -> 20,000 + 15,000 = 35,000 Toman
        val exitTime = entryTime + 120L * 60_000L
        val checkout = repository.checkoutSpot(7, nowMillis = exitTime)
        assertTrue(checkout.isSuccess)
        assertEquals(35_000L, checkout.getOrThrow().breakdown.totalFee)

        val spotsAfterCheckout = repository.spotsFlow.first()
        assertEquals(SpotStatus.AVAILABLE, spotsAfterCheckout.first { it.spotNumber == 7 }.statusEnum)

        val sessions = repository.allSessionsFlow.first()
        assertEquals(1, sessions.size)
        assertEquals(35_000L, sessions.first().feeAmountToman)
    }
}
