package com.ptithcm.movieproject
 
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
 
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {
 
  @Test
  fun `simple asset check`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val packageName = context.packageName
    assertTrue(packageName.isNotEmpty())
  }
}
