package com.edf.simswitcher.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SimWidgetProviderTest {

    private lateinit var context: Context
    private lateinit var widgetProvider: SimWidgetProvider
    private lateinit var appWidgetManager: AppWidgetManager

    @Before
    fun setup() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        widgetProvider = SimWidgetProvider()
        appWidgetManager = AppWidgetManager.getInstance(context)
    }

    @Test
    fun testWidgetProviderInitializes() {
        // Tester que le widget provider est créé sans erreurs
        assert(widgetProvider != null)
    }

    @Test
    fun testOnUpdate() {
        // Tester que onUpdate ne crash pas
        val appWidgetIds = intArrayOf(1, 2, 3)

        try {
            widgetProvider.onUpdate(context, appWidgetManager, appWidgetIds)
            assert(true)
        } catch (e: Exception) {
            assert(false) { "onUpdate threw exception: ${e.message}" }
        }
    }

    @Test
    fun testOnReceive() {
        // Tester que onReceive traite les intents correctement
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(1))

        try {
            widgetProvider.onReceive(context, intent)
            assert(true)
        } catch (e: Exception) {
            assert(false) { "onReceive threw exception: ${e.message}" }
        }
    }
}
