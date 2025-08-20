package com.example.android_lab2

import androidx.lifecycle.viewModelScope
import com.example.android_lab2.data.api.RetrofitService
import com.example.android_lab2.data.model.Person
import com.example.android_lab2.ui.MainViewModel
import com.github.neboskreb.instant.task.executor.InstantExecutorExtension
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.extension.ExtensionContext
import retrofit2.Response

@ExperimentalCoroutinesApi
class MainDispatcherExtension(
    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : BeforeEachCallback, AfterEachCallback {

    override fun beforeEach(context: ExtensionContext) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun afterEach(context: ExtensionContext) {
        Dispatchers.resetMain()
    }
}

@ExperimentalCoroutinesApi
@ExtendWith(MainDispatcherExtension::class, InstantExecutorExtension::class)
class RickAndMortyViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Test
    fun `should successfully receive data from the API and update LiveData` () = runTest (testDispatcher) {
        val testIds = "1,2"
        val fakePerson = Person()
        val fakeResponse = Response.success(listOf(fakePerson))

        val api = mockk<RetrofitService>()

        coEvery { api.getCharacters(testIds) } returns fakeResponse

        val viewModel = MainViewModel(
            dispatcher = testDispatcher,
            api = api
        )

        viewModel.fetchPersons(testIds)
        advanceUntilIdle()

        val actual = viewModel.charactersData.getOrAwaitValue()

        Assertions.assertEquals(listOf(fakePerson), actual)
    }

    @Test
    fun `should arrive 401 network error (testing http errors)` () = runTest (testDispatcher) {
        val testId = "1"
        val httpStatusCode = 401
        val httpMessage = "Unauthorized"

        val errorBodyJson = """
            {"message":"$httpMessage"}
                        
            """.toResponseBody("application/json".toMediaTypeOrNull())

        val fakeResponse = Response.error<List<Person>>(
            errorBodyJson,
            okhttp3.Response.Builder()
                .code(httpStatusCode)
                .message(httpMessage)
                .protocol(okhttp3.Protocol.HTTP_1_1)
                .request(okhttp3.Request.Builder().url("http://localhost").build())
                .body(errorBodyJson)
                .build()
        )

        val api = mockk<RetrofitService>()

        coEvery { api.getCharacters(testId) } returns fakeResponse

        val viewModel = MainViewModel(
            dispatcher = testDispatcher,
            api = api
        )

        viewModel.fetchPersons(testId)
        advanceUntilIdle()

        val actual = viewModel.errorDate.getOrAwaitValue()
        val expected = "HTTP error: ${fakeResponse.code()} ${fakeResponse.message()}"

        Assertions.assertEquals(expected, actual)
    }

    @Test
    fun `coroutine should be cancelled when ViewModel is cleared`() = runTest(testDispatcher) {
        val api = mockk<RetrofitService>()

        coEvery { api.getCharacters(any()) } coAnswers {
            delay(Long.MAX_VALUE)
            Response.success(emptyList())
        }

        val viewModel = MainViewModel(
            dispatcher = testDispatcher,
            api = api
        )

        viewModel.fetchPersons("1,2")
        advanceTimeBy(100)

        viewModel.viewModelScope.cancel()
        advanceUntilIdle()

        Assertions.assertTrue(viewModel.viewModelScope
            .coroutineContext[Job]!!.isCancelled)
    }
}