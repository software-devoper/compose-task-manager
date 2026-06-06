package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun verifyVectorForegroundIconExists() {
    var file = java.io.File("src/main/res/drawable/ic_launcher_foreground.xml")
    if (!file.exists()) {
      file = java.io.File("app/src/main/res/drawable/ic_launcher_foreground.xml")
    }
    assertTrue("Launcher foreground vector icon should exist at: ${file.absolutePath}", file.exists())
    
    val content = file.readText()
    assertTrue("Vector drawable should contain vector tag", content.contains("<vector"))
    assertTrue("Vector drawable should contain fillColor attribute", content.contains("android:fillColor"))
    println("--- Vector launcher foreground icon verified successfully! ---")
  }
}
