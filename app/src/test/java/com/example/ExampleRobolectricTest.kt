package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.ui.RafiqViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testViewModelInitialization() = runTest(testDispatcher) {
        try {
            val application = ApplicationProvider.getApplicationContext<Application>()
            
            // Let's instantiate our ViewModel
            val viewModel = RafiqViewModel(application)
            
            // Verify active persona is initialized to student
            assertEquals("student", viewModel.activePersona.value)
            
            // Check that selectedTask and predictiveChoice are initially handled
            assertNull(viewModel.selectedTask.value)
            assertNull(viewModel.predictiveChoice.value)
        } catch (t: Throwable) {
            t.printStackTrace()
            throw t
        }
    }
}

