package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("PropEase", appName)
  }

  @Test
  fun `verify property data class propertyType defaults`() {
    val prop = com.example.data.Property(
      name = "Grand Tower",
      address = "123 Main St",
      landlordId = 1,
      agentId = 1,
      tenantId = 1,
      rentAmount = 1000.0,
      outstandingRent = 1000.0
    )
    assertEquals("Residential", prop.propertyType)
  }
}
