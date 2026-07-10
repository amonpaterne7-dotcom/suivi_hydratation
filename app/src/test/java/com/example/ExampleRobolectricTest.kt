package com.example

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.WaterDatabase
import com.example.data.WaterRepository
import com.example.viewmodel.WaterViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var database: WaterDatabase
  private lateinit var repository: WaterRepository

  @Before
  fun setup() {
    val context = ApplicationProvider.getApplicationContext<Application>()
    // Build an in-memory database that runs synchronously in tests
    database = Room.inMemoryDatabaseBuilder(context, WaterDatabase::class.java)
        .allowMainThreadQueries()
        .setQueryExecutor { it.run() }
        .setTransactionExecutor { it.run() }
        .build()
    repository = WaterRepository(database.waterIntakeDao())
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Application>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Hydratation", appName)
  }

  @Test
  fun `test water viewmodel initial state`() = runTest {
    val application = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = WaterViewModel(application, repository)

    val totalCollectJob = launch { viewModel.todayTotalMl.collect {} }
    val progressCollectJob = launch { viewModel.progress.collect {} }
    val intakesCollectJob = launch { viewModel.todayIntakes.collect {} }
    testScheduler.advanceUntilIdle()

    assertEquals(0, viewModel.todayTotalMl.value)
    assertEquals(0f, viewModel.progress.value)
    assertEquals(0, viewModel.todayIntakes.value.size)

    totalCollectJob.cancel()
    progressCollectJob.cancel()
    intakesCollectJob.cancel()
  }

  @Test
  fun `test add water increases total`() = runTest {
    val application = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = WaterViewModel(application, repository)

    val totalCollectJob = launch { viewModel.todayTotalMl.collect {} }
    val progressCollectJob = launch { viewModel.progress.collect {} }
    val intakesCollectJob = launch { viewModel.todayIntakes.collect {} }
    testScheduler.advanceUntilIdle()

    viewModel.addWater(250)
    testScheduler.advanceUntilIdle()

    assertEquals(250, viewModel.todayTotalMl.value)
    assertEquals(0.125f, viewModel.progress.value)
    assertEquals(1, viewModel.todayIntakes.value.size)
    assertEquals(250, viewModel.todayIntakes.value[0].amountMl)

    totalCollectJob.cancel()
    progressCollectJob.cancel()
    intakesCollectJob.cancel()
  }

  @Test
  fun `test reset clears total`() = runTest {
    val application = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = WaterViewModel(application, repository)

    val totalCollectJob = launch { viewModel.todayTotalMl.collect {} }
    val progressCollectJob = launch { viewModel.progress.collect {} }
    val intakesCollectJob = launch { viewModel.todayIntakes.collect {} }
    testScheduler.advanceUntilIdle()

    viewModel.addWater(500)
    testScheduler.advanceUntilIdle()
    assertEquals(500, viewModel.todayTotalMl.value)

    viewModel.resetToday()
    testScheduler.advanceUntilIdle()

    assertEquals(0, viewModel.todayTotalMl.value)
    assertEquals(0f, viewModel.progress.value)
    assertEquals(0, viewModel.todayIntakes.value.size)

    totalCollectJob.cancel()
    progressCollectJob.cancel()
    intakesCollectJob.cancel()
  }
}
