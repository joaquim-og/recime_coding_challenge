package com.joaquim.recimechallenge.saved.data

import android.app.Application
import android.os.Build
import androidx.room3.Room
import androidx.room3.useWriterConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.joaquim.recimechallenge.core.domain.DataError
import com.joaquim.recimechallenge.core.domain.Result
import com.joaquim.recimechallenge.testdata.lentilSoup
import com.joaquim.recimechallenge.testdata.roastChicken
import com.joaquim.recimechallenge.testdata.shakshuka
import com.joaquim.recimechallenge.testutil.TickingClock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

private const val NO_GROWTH_PRAGMA = "PRAGMA max_page_count = 1"
private const val OVERSIZED_TITLE_REPEATS = 10_000

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.BAKLAVA], application = Application::class)
class RoomSavedRecipeRepositoryTest {
    private lateinit var database: SavedRecipesDatabase
    private lateinit var repository: RoomSavedRecipeRepository

    @Before
    fun setUp() {
        database = Room
            .inMemoryDatabaseBuilder<SavedRecipesDatabase>(RuntimeEnvironment.getApplication())
            .setDriver(AndroidSQLiteDriver())
            .build()
        repository = RoomSavedRecipeRepository(database.savedRecipeDao(), TickingClock())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `saved recipes come back equal to the originals, newest first`() = runTest {
        listOf(roastChicken, shakshuka, lentilSoup).forEach {
            assertThat(repository.save(it)).isEqualTo(Result.Success(Unit))
        }

        assertThat(repository.observeSaved().first()).isEqualTo(listOf(lentilSoup, shakshuka, roastChicken))
    }

    @Test
    fun `saving a recipe again keeps one copy and moves it to the top`() = runTest {
        repository.save(roastChicken)
        repository.save(shakshuka)

        repository.save(roastChicken)

        assertThat(repository.observeSaved().first()).isEqualTo(listOf(roastChicken, shakshuka))
    }

    @Test
    fun `the ids flow follows saves and removals`() = runTest {
        repository.observeSavedIds().test {
            assertThat(awaitItem()).isEmpty()

            repository.save(roastChicken)
            assertThat(awaitItem()).isEqualTo(setOf(roastChicken.id))

            repository.save(shakshuka)
            assertThat(awaitItem()).isEqualTo(setOf(roastChicken.id, shakshuka.id))

            assertThat(repository.remove(roastChicken.id)).isEqualTo(Result.Success(Unit))
            assertThat(awaitItem()).isEqualTo(setOf(shakshuka.id))
        }
    }

    @Test
    fun `a removed recipe leaves the saved list`() = runTest {
        repository.save(roastChicken)
        repository.save(shakshuka)

        repository.remove(shakshuka.id)

        assertThat(repository.observeSaved().first()).isEqualTo(listOf(roastChicken))
    }

    @Test
    fun `a stored copy that cannot be read is left out of the saved list`() = runTest {
        repository.save(roastChicken)
        database.savedRecipeDao().upsert(roastChicken.toSavedRecipeEntity(savedAtMillis = 0).copy(id = shakshuka.id, recipeJson = "{"))

        assertThat(repository.observeSaved().first()).isEqualTo(listOf(roastChicken))
    }

    @Test
    fun `a storage failure is reported as a local error`() = runTest {
        database.close()

        assertThat(repository.save(roastChicken)).isEqualTo(Result.Error(DataError.Local.UNKNOWN))
        assertThat(repository.remove(roastChicken.id)).isEqualTo(Result.Error(DataError.Local.UNKNOWN))
    }

    @Test
    fun `a write the database has no room for is reported as a full disk`() = runTest {
        database.useWriterConnection { connection -> connection.usePrepared(NO_GROWTH_PRAGMA) { it.step() } }
        val oversized = roastChicken.copy(title = roastChicken.title.repeat(OVERSIZED_TITLE_REPEATS))

        assertThat(repository.save(oversized)).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
    }
}
