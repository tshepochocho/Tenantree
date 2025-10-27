package vc.codeblooded.tenantree

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import vc.codeblooded.tenantree.util.Prefs

@RunWith(AndroidJUnit4::class)
class PrefsInstrumentedTest {

    private lateinit var prefs: Prefs

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        prefs = Prefs(context)

        prefs.rememberMe = false
        prefs.biometricEnabled = false
        prefs.enableBiometricAfterNextLogin = false
    }

    @Test
    fun rememberMeFlagPersists() {
        assertFalse(prefs.rememberMe)
        prefs.rememberMe = true
        assertTrue(prefs.rememberMe)
    }

    @Test
    fun biometricToggleRoundtrip() {
        assertFalse(prefs.biometricEnabled)
        prefs.biometricEnabled = true
        assertTrue(prefs.biometricEnabled)
    }

    @Test
    fun biometricDeferredEnableFlag() {
        assertFalse(prefs.enableBiometricAfterNextLogin)
        prefs.enableBiometricAfterNextLogin = true
        assertTrue(prefs.enableBiometricAfterNextLogin)
    }
}
