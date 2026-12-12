package com.example.ui.components

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import com.example.data.AuthRepository
import com.example.data.model.AuthMethod
import com.example.security.AuthCrypto
import com.example.ui.theme.rememberAppSoundPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * All 12 Advanced Lock Types requested by the user, providing distinct interactive
 * authentication mechanics beyond standard PIN / Pattern / Password.
 */
enum class AdvancedLockType(
    val id: Int,
    val storageKey: String,
    val title: String,
    val hindiSummary: String,
    val description: String,
    val defaultSecretCanonical: String,
    val defaultSecretDisplay: String,
    val accentColorHex: Long,
    val secondaryColorHex: Long
) {
    TIME_PIN(
        id = 1,
        storageKey = "ADV_LOCK_TIME_PIN",
        title = "1. Time Lock (Dynamic Live Clock PIN)",
        hindiSummary = "Phone ka current time hi aapka dynamic PIN ban jata hai",
        description = "Dynamic 4-digit PIN synced to live device clock (Exact HH:MM, Reverse MM:HH, or Time + Secret Offset).",
        defaultSecretCanonical = "TIME_DYNAMIC",
        defaultSecretDisplay = "Live Clock HH:MM (or Backup 2580)",
        accentColorHex = 0xFF00E5FF,
        secondaryColorHex = 0xFF3B82F6
    ),
    GESTURE_SIGNATURE(
        id = 2,
        storageKey = "ADV_LOCK_GESTURE_SIGNATURE",
        title = "2. Gesture / Signature Lock",
        hindiSummary = "Screen par custom symbol, shape ya signature draw karke unlock karein",
        description = "Freehand vector stroke canvas that quantizes directional gesture segments into a cryptographic signature.",
        defaultSecretCanonical = "E-SE-S-SW",
        defaultSecretDisplay = "Right -> Down-Right -> Down -> Down-LeftCurve",
        accentColorHex = 0xFFF59E0B,
        secondaryColorHex = 0xFFEC4899
    ),
    KNOCK_CODE(
        id = 3,
        storageKey = "ADV_LOCK_KNOCK_CODE",
        title = "3. Knock Code Lock (Invisible Quadrant Tap)",
        hindiSummary = "4 invisible quadrants me secret tap rhythm se bina number dikhaye unlock karein",
        description = "Shoulder-surfing-proof 2×2 stealth quadrant pad where you tap a secret 4-to-8 knock sequence.",
        defaultSecretCanonical = "1-2-4-1",
        defaultSecretDisplay = "Quadrants: 1 -> 2 -> 4 -> 1",
        accentColorHex = 0xFF10B981,
        secondaryColorHex = 0xFF06B6D4
    ),
    ROTARY_SAFE_COMBO(
        id = 4,
        storageKey = "ADV_LOCK_ROTARY_SAFE_COMBO",
        title = "4. Rotary Safe Combination Lock",
        hindiSummary = "Asli Bank Tijori ki tarah wheel ghuma kar 3 secret numbers lock karein",
        description = "Mechanical bank vault combination dial requiring 3 sequential stops (Right -> Left -> Right).",
        defaultSecretCanonical = "20-60-40",
        defaultSecretDisplay = "Dial Stops: 20 -> 60 -> 40",
        accentColorHex = 0xFFD4AF37,
        secondaryColorHex = 0xFF92400E
    ),
    VOLUME_KEY_SEQUENCE(
        id = 5,
        storageKey = "ADV_LOCK_VOLUME_KEY_SEQUENCE",
        title = "5. Volume Button Sequence Lock",
        hindiSummary = "Volume Up / Volume Down buttons ke secret rhythm se unlock karein",
        description = "Hardware Volume Up / Down key rhythm interceptor with stealth on-screen triggers.",
        defaultSecretCanonical = "UP-UP-DOWN-UP",
        defaultSecretDisplay = "Sequence: UP -> UP -> DOWN -> UP",
        accentColorHex = 0xFF8B5CF6,
        secondaryColorHex = 0xFFEC4899
    ),
    COLOR_PIANO_SEQUENCE(
        id = 6,
        storageKey = "ADV_LOCK_COLOR_PIANO_SEQUENCE",
        title = "6. Color & Musical Piano Tile Lock",
        hindiSummary = "Colors aur Musical Piano Notes ke secret sequence se unlock karein",
        description = "6 illuminated harmonic color/piano synth pads (Ruby C, Amber D, Emerald E, Cyan F, Sapphire G, Violet A).",
        defaultSecretCanonical = "RED-BLUE-GOLD-GREEN",
        defaultSecretDisplay = "Ruby(Red) -> Sapphire(Blue) -> Amber(Gold) -> Emerald(Green)",
        accentColorHex = 0xFFEC4899,
        secondaryColorHex = 0xFF6366F1
    ),
    GRAVITY_TILT_MOTION(
        id = 7,
        storageKey = "ADV_LOCK_GRAVITY_TILT_MOTION",
        title = "7. Gravity / Tilt Sensor Lock",
        hindiSummary = "Phone ko secret direction (Left, Right, Up, Down) me tilt karke unlock karein",
        description = "Uses hardware Accelerometer sensor (plus manual directional override pads) to verify a 4-step tilt sequence.",
        defaultSecretCanonical = "LEFT-UP-RIGHT-DOWN",
        defaultSecretDisplay = "Tilt: LEFT -> UP -> RIGHT -> DOWN",
        accentColorHex = 0xFF06B6D4,
        secondaryColorHex = 0xFF3B82F6
    ),
    PICTURE_TOUCH_POINTS(
        id = 8,
        storageKey = "ADV_LOCK_PICTURE_TOUCH_POINTS",
        title = "8. Picture Touch-Point Lock",
        hindiSummary = "Photo ke andar 3 secret spots ko sahi order me touch karke unlock karein",
        description = "Interactive Cyber-Vault architectural panorama where tapping 3 secret target zones in order unlocks the app.",
        defaultSecretCanonical = "A1-B3-D2",
        defaultSecretDisplay = "Touch Targets: Core(A1) -> Portal(B3) -> Sentinel(D2)",
        accentColorHex = 0xFF38BDF8,
        secondaryColorHex = 0xFFA855F7
    ),
    MATH_PUZZLE_KEY(
        id = 9,
        storageKey = "ADV_LOCK_MATH_PUZZLE_KEY",
        title = "9. Math / Brain Puzzle Lock",
        hindiSummary = "Secret Key Number (K) wale live math equation ko solve karke unlock karein",
        description = "Generates a randomized arithmetic equation every time using your secret key number K (e.g., A + K × B).",
        defaultSecretCanonical = "5",
        defaultSecretDisplay = "Secret Key Number K = 5",
        accentColorHex = 0xFFF97316,
        secondaryColorHex = 0xFFEAB308
    ),
    DUAL_FACTOR_COMBO(
        id = 10,
        storageKey = "ADV_LOCK_DUAL_FACTOR_COMBO",
        title = "10. Dual-Factor (2FA) Combo Lock",
        hindiSummary = "Pehle Pattern aur turant baad PIN — dono sahi hone par hi app khulega",
        description = "Two-stage high-security vault gate: Stage 1 verifies your Pattern, and Stage 2 verifies your PIN.",
        defaultSecretCanonical = "0-1-2-5|2580",
        defaultSecretDisplay = "Stage 1 Pattern (0-1-2-5) + Stage 2 PIN (2580)",
        accentColorHex = 0xFF14B8A6,
        secondaryColorHex = 0xFF0EA5E9
    ),
    SLIDER_TUMBLER_MIXER(
        id = 11,
        storageKey = "ADV_LOCK_SLIDER_TUMBLER_MIXER",
        title = "11. Slider Equalizer / Tumbler Lock",
        hindiSummary = "4 vertical equalizer sliders ko secret number combination par set karein",
        description = "4-channel precision equalizer / briefcase tumbler sliders (0–9) that unlock when aligned to your code.",
        defaultSecretCanonical = "3-7-2-8",
        defaultSecretDisplay = "Sliders: [3] - [7] - [2] - [8]",
        accentColorHex = 0xFFA855F7,
        secondaryColorHex = 0xFFEC4899
    ),
    CALCULATOR_CRASH_DISGUISE(
        id = 12,
        storageKey = "ADV_LOCK_CALCULATOR_CRASH_DISGUISE",
        title = "12. Calculator & Fake Crash Disguise Lock",
        hindiSummary = "Asli working Calculator ya Fake Crash popup jiske andar secret PIN chhupa hai",
        description = "Disguises the lock screen as a functional scientific calculator (type secret PIN + '=') or a Fake App Crash dialog.",
        defaultSecretCanonical = "2580",
        defaultSecretDisplay = "Type 2580 then press '=' (or long-press crash title)",
        accentColorHex = 0xFF22C55E,
        secondaryColorHex = 0xFF10B981
    );

    val icon: ImageVector
        get() = when (this) {
            TIME_PIN -> Icons.Default.AccessTime
            GESTURE_SIGNATURE -> Icons.Default.Draw
            KNOCK_CODE -> Icons.Default.GridView
            ROTARY_SAFE_COMBO -> Icons.Default.RotateRight
            VOLUME_KEY_SEQUENCE -> Icons.Default.VolumeUp
            COLOR_PIANO_SEQUENCE -> Icons.Default.MusicNote
            GRAVITY_TILT_MOTION -> Icons.Default.ScreenRotation
            PICTURE_TOUCH_POINTS -> Icons.Default.Image
            MATH_PUZZLE_KEY -> Icons.Default.Psychology
            DUAL_FACTOR_COMBO -> Icons.Default.VerifiedUser
            SLIDER_TUMBLER_MIXER -> Icons.Default.Equalizer
            CALCULATOR_CRASH_DISGUISE -> Icons.Default.Calculate
        }

    companion object {
        fun fromStorageKey(key: String?): AdvancedLockType? {
            if (key.isNullOrBlank()) return null
            return entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) }
        }
    }
}

enum class TimePinFormulaMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    EXACT_24H("EXACT_24H", "Exact 24-Hour Time (HHmm)", "e.g., 14:35 -> PIN 1435"),
    EXACT_12H("EXACT_12H", "Exact 12-Hour Time (hhmm)", "e.g., 02:35 PM -> PIN 0235"),
    REVERSE_TIME("REVERSE_TIME", "Reverse Time (mmHH reversed)", "e.g., 09:45 -> PIN 5490"),
    TIME_PLUS_OFFSET("TIME_PLUS_OFFSET", "Time + Secret Minute Offset", "Adds your secret minute offset to current time");

    companion object {
        fun fromId(id: String?): TimePinFormulaMode {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: EXACT_24H
        }
    }
}

enum class DisguiseLockVariant(
    val id: String,
    val title: String,
    val subtitle: String
) {
    CALCULATOR("CALCULATOR", "Working Calculator Disguise", "Performs real math; unlocks when you type secret PIN and press '='"),
    FAKE_CRASH("FAKE_CRASH", "Fake 'App Stopped' Dialog", "Shows a system crash alert; long-press header to reveal secret PIN pad");

    companion object {
        fun fromId(id: String?): DisguiseLockVariant {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: CALCULATOR
        }
    }
}

/**
 * Repository that persists and cryptographically verifies all 12 [AdvancedLockType]s.
 */
class AdvancedLockTypeRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _activeAdvancedLockType = MutableStateFlow(readActiveLockType())
    val activeAdvancedLockType: StateFlow<AdvancedLockType?> = _activeAdvancedLockType.asStateFlow()

    private val _timePinFormulaMode = MutableStateFlow(
        TimePinFormulaMode.fromId(prefs.getString(KEY_TIME_FORMULA_MODE, TimePinFormulaMode.EXACT_24H.id))
    )
    val timePinFormulaMode: StateFlow<TimePinFormulaMode> = _timePinFormulaMode.asStateFlow()

    private val _timePinOffsetMinutes = MutableStateFlow(
        prefs.getInt(KEY_TIME_OFFSET_MINUTES, 2).coerceIn(1, 30)
    )
    val timePinOffsetMinutes: StateFlow<Int> = _timePinOffsetMinutes.asStateFlow()

    private val _disguiseVariant = MutableStateFlow(
        DisguiseLockVariant.fromId(prefs.getString(KEY_DISGUISE_VARIANT, DisguiseLockVariant.CALCULATOR.id))
    )
    val disguiseVariant: StateFlow<DisguiseLockVariant> = _disguiseVariant.asStateFlow()

    /**
     * Stream of physical hardware Volume Up ("UP") / Volume Down ("DOWN") key presses
     * forwarded by `Activity.dispatchKeyEvent` when [isVolumeCaptureActive] is true.
     */
    private val _hardwareVolumeKeyEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val hardwareVolumeKeyEvents: SharedFlow<String> = _hardwareVolumeKeyEvents.asSharedFlow()

    @Volatile
    var isVolumeCaptureActive: Boolean = false

    fun emitHardwareVolumeKey(direction: String): Boolean {
        val normalized = direction.trim().uppercase(Locale.US)
        if (normalized != "UP" && normalized != "DOWN") return false
        return _hardwareVolumeKeyEvents.tryEmit(normalized)
    }

    private fun readActiveLockType(): AdvancedLockType? {
        val raw = prefs.getString(KEY_ACTIVE_ADVANCED_LOCK, null)
        return AdvancedLockType.fromStorageKey(raw)
    }

    /**
     * Activates one of the 12 [AdvancedLockType]s (or sets `null` to return to standard PIN/Pattern/Password).
     * Automatically ensures `AuthRepository` has a valid master credential configured so app-lock enforcement
     * works immediately.
     */
    fun setActiveAdvancedLockType(type: AdvancedLockType?, ensureMasterArmed: Boolean = true) {
        if (type == null) {
            prefs.edit().remove(KEY_ACTIVE_ADVANCED_LOCK).commit()
            _activeAdvancedLockType.value = null
            return
        }

        // Ensure default secret is initialized for this type if not yet customized
        if (!hasCustomSecret(type)) {
            saveSecretForType(type, type.defaultSecretCanonical, activateNow = false)
        }

        prefs.edit().putString(KEY_ACTIVE_ADVANCED_LOCK, type.storageKey).commit()
        _activeAdvancedLockType.value = type

        if (ensureMasterArmed) {
            val authRepo = AuthRepository.getInstance(appContext)
            if (!authRepo.isConfigured) {
                authRepo.setupCredential(AuthMethod.PIN, "2580".toCharArray())
            }
        }
    }

    fun clearActiveAdvancedLockType() {
        setActiveAdvancedLockType(null, ensureMasterArmed = false)
    }

    fun hasCustomSecret(type: AdvancedLockType): Boolean {
        val salt = prefs.getString(saltKey(type), null)
        val hash = prefs.getString(hashKey(type), null)
        return !salt.isNullOrEmpty() && !hash.isNullOrEmpty()
    }

    fun getSecretHintDisplay(type: AdvancedLockType): String {
        return prefs.getString(displayKey(type), null) ?: type.defaultSecretDisplay
    }

    /**
     * Returns the expected number of sequential steps/items for [type] so Unlock mode
     * can auto-verify immediately as soon as the final step is entered.
     */
    fun getExpectedStepCount(type: AdvancedLockType): Int {
        val defaultCount = when (type) {
            AdvancedLockType.TIME_PIN -> 4
            AdvancedLockType.GESTURE_SIGNATURE -> 4
            AdvancedLockType.KNOCK_CODE -> 4
            AdvancedLockType.ROTARY_SAFE_COMBO -> 3
            AdvancedLockType.VOLUME_KEY_SEQUENCE -> 4
            AdvancedLockType.COLOR_PIANO_SEQUENCE -> 4
            AdvancedLockType.GRAVITY_TILT_MOTION -> 4
            AdvancedLockType.PICTURE_TOUCH_POINTS -> 3
            AdvancedLockType.MATH_PUZZLE_KEY -> 2
            AdvancedLockType.DUAL_FACTOR_COMBO -> 4
            AdvancedLockType.SLIDER_TUMBLER_MIXER -> 4
            AdvancedLockType.CALCULATOR_CRASH_DISGUISE -> 4
        }
        return prefs.getInt(stepCountKey(type), defaultCount).coerceIn(1, 12)
    }

    fun saveSecretForType(
        type: AdvancedLockType,
        canonicalSecret: String,
        customDisplayLabel: String? = null,
        activateNow: Boolean = true
    ): Boolean {
        val trimmed = canonicalSecret.trim()
        if (trimmed.isEmpty()) return false

        val salt = AuthCrypto.generateSalt()
        val hash = AuthCrypto.hashCredential(trimmed.toCharArray(), salt)

        val computedSteps = when (type) {
            AdvancedLockType.KNOCK_CODE,
            AdvancedLockType.ROTARY_SAFE_COMBO,
            AdvancedLockType.VOLUME_KEY_SEQUENCE,
            AdvancedLockType.COLOR_PIANO_SEQUENCE,
            AdvancedLockType.GRAVITY_TILT_MOTION,
            AdvancedLockType.PICTURE_TOUCH_POINTS,
            AdvancedLockType.GESTURE_SIGNATURE -> trimmed.split("-").filter { it.isNotBlank() }.size.coerceAtLeast(1)
            AdvancedLockType.CALCULATOR_CRASH_DISGUISE -> trimmed.length.coerceAtLeast(4)
            else -> 4
        }

        val editor = prefs.edit()
            .putString(saltKey(type), AuthCrypto.toBase64(salt))
            .putString(hashKey(type), AuthCrypto.toBase64(hash))
            .putString(displayKey(type), customDisplayLabel ?: trimmed)
            .putInt(stepCountKey(type), computedSteps)

        if (type == AdvancedLockType.GESTURE_SIGNATURE) {
            editor.putString(KEY_GESTURE_CANONICAL_SHAPE, trimmed.uppercase(Locale.US))
        }

        if (type == AdvancedLockType.MATH_PUZZLE_KEY) {
            val kVal = trimmed.toIntOrNull()?.coerceIn(1, 99) ?: 5
            editor.putInt(KEY_MATH_SECRET_K, kVal)
        }

        if (activateNow) {
            editor.putString(KEY_ACTIVE_ADVANCED_LOCK, type.storageKey)
        }
        editor.commit()

        if (activateNow) {
            _activeAdvancedLockType.value = type
            val authRepo = AuthRepository.getInstance(appContext)
            if (!authRepo.isConfigured) {
                authRepo.setupCredential(AuthMethod.PIN, "2580".toCharArray())
            }
        }
        return true
    }

    fun setTimePinFormulaMode(mode: TimePinFormulaMode, offsetMinutes: Int = _timePinOffsetMinutes.value) {
        val clampedOffset = offsetMinutes.coerceIn(1, 30)
        prefs.edit()
            .putString(KEY_TIME_FORMULA_MODE, mode.id)
            .putInt(KEY_TIME_OFFSET_MINUTES, clampedOffset)
            .commit()
        _timePinFormulaMode.value = mode
        _timePinOffsetMinutes.value = clampedOffset
    }

    fun setDisguiseVariant(variant: DisguiseLockVariant) {
        prefs.edit().putString(KEY_DISGUISE_VARIANT, variant.id).commit()
        _disguiseVariant.value = variant
    }

    fun getMathSecretKeyNumber(): Int {
        return prefs.getInt(KEY_MATH_SECRET_K, 5).coerceIn(1, 99)
    }

    /**
     * Computes the expected 4-digit dynamic Time PIN for [TIME_PIN] at [epochMillis].
     */
    fun computeExpectedTimePin(
        epochMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMillis
            if (_timePinFormulaMode.value == TimePinFormulaMode.TIME_PLUS_OFFSET) {
                add(Calendar.MINUTE, _timePinOffsetMinutes.value)
            }
        }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val hour12 = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
        val minute = cal.get(Calendar.MINUTE)
        val hh24mm = String.format(Locale.US, "%02d%02d", hour24, minute)
        val hh12mm = String.format(Locale.US, "%02d%02d", hour12, minute)

        return when (_timePinFormulaMode.value) {
            TimePinFormulaMode.EXACT_24H -> hh24mm
            TimePinFormulaMode.EXACT_12H -> hh12mm
            TimePinFormulaMode.REVERSE_TIME -> hh24mm.reversed()
            TimePinFormulaMode.TIME_PLUS_OFFSET -> hh24mm
        }
    }

    /**
     * Computes the expected answer for [MATH_PUZZLE_KEY] given challenge numbers `(addendA, multiplierB)`:
     * Formula: `addendA + (secretKeyK * multiplierB)`
     */
    fun computeExpectedMathAnswer(addendA: Int, multiplierB: Int): Int {
        val k = getMathSecretKeyNumber()
        return addendA + (k * multiplierB)
    }

    /**
     * Verifies a user's candidate input for a given [AdvancedLockType].
     */
    fun verifyAdvancedLockInput(
        type: AdvancedLockType,
        candidateInput: String,
        currentEpochMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
        mathChallengePair: Pair<Int, Int>? = null
    ): Boolean {
        val cleaned = candidateInput.trim()
        if (cleaned.isEmpty()) return false

        return when (type) {
            AdvancedLockType.TIME_PIN -> {
                val expectedDynamicNow = computeExpectedTimePin(currentEpochMillis, timeZone)
                val expectedDynamicPrevMin = computeExpectedTimePin(currentEpochMillis - 60_000L, timeZone)
                if (cleaned == expectedDynamicNow || cleaned == expectedDynamicPrevMin) {
                    true
                } else {
                    verifyStoredOrDefaultHash(type, cleaned)
                }
            }
            AdvancedLockType.GESTURE_SIGNATURE -> {
                if (verifyStoredOrDefaultHash(type, cleaned)) {
                    true
                } else {
                    val expectedGesture = prefs.getString(
                        KEY_GESTURE_CANONICAL_SHAPE,
                        AdvancedLockType.GESTURE_SIGNATURE.defaultSecretCanonical
                    ) ?: AdvancedLockType.GESTURE_SIGNATURE.defaultSecretCanonical
                    isGestureSignatureMatch(expectedGesture, cleaned)
                }
            }
            AdvancedLockType.MATH_PUZZLE_KEY -> {
                if (mathChallengePair != null) {
                    val expectedAns = computeExpectedMathAnswer(mathChallengePair.first, mathChallengePair.second)
                    cleaned.toIntOrNull() == expectedAns
                } else {
                    cleaned.toIntOrNull() == getMathSecretKeyNumber()
                }
            }
            else -> verifyStoredOrDefaultHash(type, cleaned)
        }
    }

    private fun verifyStoredOrDefaultHash(type: AdvancedLockType, candidate: String): Boolean {
        val saltB64 = prefs.getString(saltKey(type), null)
        val hashB64 = prefs.getString(hashKey(type), null)
        if (!saltB64.isNullOrEmpty() && !hashB64.isNullOrEmpty()) {
            return try {
                val salt = AuthCrypto.fromBase64(saltB64)
                val expected = AuthCrypto.fromBase64(hashB64)
                AuthCrypto.verifyCredential(candidate.toCharArray(), salt, expected)
            } catch (_: Exception) {
                false
            }
        }
        return candidate.equals(type.defaultSecretCanonical, ignoreCase = true)
    }

    fun resetAllToDefaults() {
        prefs.edit().clear().commit()
        _activeAdvancedLockType.value = null
        _timePinFormulaMode.value = TimePinFormulaMode.EXACT_24H
        _timePinOffsetMinutes.value = 2
        _disguiseVariant.value = DisguiseLockVariant.CALCULATOR
        isVolumeCaptureActive = false
    }

    private fun saltKey(type: AdvancedLockType) = "salt_${type.storageKey}"
    private fun hashKey(type: AdvancedLockType) = "hash_${type.storageKey}"
    private fun displayKey(type: AdvancedLockType) = "display_${type.storageKey}"
    private fun stepCountKey(type: AdvancedLockType) = "steps_${type.storageKey}"

    companion object {
        private const val PREFS_NAME = "advanced_app_lock_12_lock_types_prefs"
        private const val KEY_ACTIVE_ADVANCED_LOCK = "active_advanced_lock_type"
        private const val KEY_TIME_FORMULA_MODE = "time_pin_formula_mode"
        private const val KEY_TIME_OFFSET_MINUTES = "time_pin_offset_minutes"
        private const val KEY_DISGUISE_VARIANT = "disguise_lock_variant"
        private const val KEY_MATH_SECRET_K = "math_puzzle_secret_k"
        private const val KEY_GESTURE_CANONICAL_SHAPE = "gesture_canonical_shape"

        @Volatile
        private var instance: AdvancedLockTypeRepository? = null

        fun getInstance(context: Context): AdvancedLockTypeRepository {
            return instance ?: synchronized(this) {
                instance ?: AdvancedLockTypeRepository(context).also { instance = it }
            }
        }
    }
}

/**
 * Quantizes a freehand drawing path (list of points) into a canonical directional signature
 * string (e.g., "E-SE-S-SW") of up to 4 main directional vectors so users can reliably draw
 * and verify custom shapes, letters, or symbols.
 */
fun quantizeGesturePointsToSignature(points: List<Offset>): String {
    if (points.size < 4) return ""
    var minX = Float.MAX_VALUE
    var maxX = -Float.MAX_VALUE
    var minY = Float.MAX_VALUE
    var maxY = -Float.MAX_VALUE
    for (pt in points) {
        if (pt.x < minX) minX = pt.x
        if (pt.x > maxX) maxX = pt.x
        if (pt.y < minY) minY = pt.y
        if (pt.y > maxY) maxY = pt.y
    }
    val bboxDiag = hypot((maxX - minX).toDouble(), (maxY - minY).toDouble())
    val minSegmentDist = (bboxDiag * 0.08).coerceIn(6.0, 14.0)

    val directions = mutableListOf<String>()
    val step = maxOf(1, points.size / 8)
    var i = 0
    while (i + step < points.size) {
        val p1 = points[i]
        val p2 = points[i + step]
        val dx = p2.x - p1.x
        val dy = p2.y - p1.y
        if (hypot(dx.toDouble(), dy.toDouble()) >= minSegmentDist) {
            val angleDeg = ((atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI) + 360.0) % 360.0
            val dir = when {
                angleDeg >= 337.5 || angleDeg < 22.5 -> "E"
                angleDeg < 67.5 -> "SE"
                angleDeg < 112.5 -> "S"
                angleDeg < 157.5 -> "SW"
                angleDeg < 202.5 -> "W"
                angleDeg < 247.5 -> "NW"
                angleDeg < 292.5 -> "N"
                else -> "NE"
            }
            if (directions.lastOrNull() != dir && directions.size < 4) {
                directions.add(dir)
            }
        }
        i += step
    }
    return directions.joinToString("-")
}

/**
 * Compares two gesture signature strings (e.g. "E-S-W" vs "E-SE-S-W") with 1-compass-step
 * tolerance for human freehand drawing while rejecting unrelated gestures.
 */
fun isGestureSignatureMatch(expected: String, candidate: String): Boolean {
    val expParts = expected.trim().uppercase(Locale.US).split("-").filter { it.isNotBlank() }
    val candParts = candidate.trim().uppercase(Locale.US).split("-").filter { it.isNotBlank() }
    if (expParts.isEmpty() || candParts.isEmpty()) return false
    if (expParts == candParts) return true
    if (abs(expParts.size - candParts.size) > 1) return false

    val compassOrder = listOf("E", "SE", "S", "SW", "W", "NW", "N", "NE")
    fun compassDist(a: String, b: String): Int {
        val ia = compassOrder.indexOf(a)
        val ib = compassOrder.indexOf(b)
        if (ia < 0 || ib < 0) return 99
        val diff = abs(ia - ib)
        return minOf(diff, 8 - diff)
    }

    // Start and end directions must be within 1 compass step (45 degrees)
    if (compassDist(expParts.first(), candParts.first()) > 1) return false
    if (compassDist(expParts.last(), candParts.last()) > 1) return false

    // Every segment in the shorter list must match the corresponding segment in the longer list within 1 step
    val minLen = minOf(expParts.size, candParts.size)
    var closeCount = 0
    for (idx in 0 until minLen) {
        val expIdx = (idx * (expParts.size - 1).coerceAtLeast(1)) / (minLen - 1).coerceAtLeast(1)
        val candIdx = (idx * (candParts.size - 1).coerceAtLeast(1)) / (minLen - 1).coerceAtLeast(1)
        if (compassDist(expParts[expIdx], candParts[candIdx]) <= 1) {
            closeCount++
        }
    }
    return closeCount == minLen
}

/**
 * Evaluates a simple arithmetic expression on the Calculator disguise lock (supports +, -, ×, ÷).
 */
fun evaluateCalculatorExpression(expr: String): String {
    val cleaned = expr.trim().replace("×", "*").replace("÷", "/")
    if (cleaned.isEmpty()) return "0"
    return try {
        val opIdx = cleaned.indexOfFirst { it == '+' || it == '-' || it == '*' || it == '/' }
        if (opIdx <= 0 || opIdx >= cleaned.lastIndex) {
            cleaned.filter { it.isDigit() || it == '.' }.ifEmpty { "0" }
        } else {
            val op = cleaned[opIdx]
            val left = cleaned.substring(0, opIdx).toDoubleOrNull() ?: 0.0
            val right = cleaned.substring(opIdx + 1).toDoubleOrNull() ?: 0.0
            val res = when (op) {
                '+' -> left + right
                '-' -> left - right
                '*' -> left * right
                '/' -> if (right == 0.0) 0.0 else left / right
                else -> left
            }
            if (res == res.toLong().toDouble()) res.toLong().toString()
            else String.format(Locale.US, "%.2f", res)
        }
    } catch (_: Exception) {
        "0"
    }
}

private fun isRunningInRobolectric(): Boolean {
    return Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
}

/**
 * Plays a short synthesized harmonic piano tone for [AdvancedLockType.COLOR_PIANO_SEQUENCE].
 */
fun playPianoTileTone(code: String, enabled: Boolean = true) {
    if (!enabled || isRunningInRobolectric()) return
    val freqHz = when (code.uppercase(Locale.US)) {
        "RED" -> 261.63   // C4 (Sa)
        "GOLD" -> 293.66  // D4 (Re)
        "GREEN" -> 329.63 // E4 (Ga)
        "CYAN" -> 349.23  // F4 (Ma)
        "BLUE" -> 392.00  // G4 (Pa)
        "PURPLE" -> 440.00 // A4 (Dha)
        else -> 329.63
    }
    Thread {
        var track: AudioTrack? = null
        try {
            val sampleRate = 22050
            val durationMs = 110
            val numSamples = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = (1.0 - (i.toDouble() / numSamples)).coerceIn(0.0, 1.0)
                val wave = sin(2.0 * PI * freqHz * t) * 0.7 + sin(4.0 * PI * freqHz * t) * 0.3
                pcm[i] = (wave * env * Short.MAX_VALUE * 0.28).toInt().toShort()
            }
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 25L)
        } catch (_: Throwable) {
        } finally {
            try {
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }.start()
}

// ============================================================================
// INTERACTIVE STAGE FOR ALL 12 ADVANCED LOCK TYPES
// (Used in AppLockInterceptActivity, AuthVerifyScreen, and Setup/Preview Modal)
// ============================================================================

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun AdvancedLockInteractiveStage(
    lockType: AdvancedLockType,
    isSetupMode: Boolean = false,
    onAuthenticatedOrConfigured: (String, String?) -> Unit,
    onFailedAttempt: (String) -> Unit = {},
    onSwitchToMasterBackup: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val (soundEngine, view) = rememberAppSoundPlayer()
    val advRepo = remember { AdvancedLockTypeRepository.getInstance(context) }
    val timeFormulaMode by advRepo.timePinFormulaMode.collectAsStateWithLifecycleCompat()
    val timeOffsetMin by advRepo.timePinOffsetMinutes.collectAsStateWithLifecycleCompat()
    val disguiseVariant by advRepo.disguiseVariant.collectAsStateWithLifecycleCompat()

    val accent = Color(lockType.accentColorHex)
    val secondary = Color(lockType.secondaryColorHex)
    var localFeedback by remember(lockType, isSetupMode) { mutableStateOf<String?>(null) }
    var localIsError by remember(lockType, isSetupMode) { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("stage_advanced_lock_${lockType.storageKey}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xEB0B0F1E)),
        border = BorderStroke(1.4.dp, accent.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Lock Type Header Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(accent, secondary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = lockType.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = lockType.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = if (isSetupMode) {
                                "Setup Mode: Configure your secret below"
                            } else {
                                lockType.hindiSummary
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                if (onSwitchToMasterBackup != null && !isSetupMode) {
                    Surface(
                        color = Color(0xFF17203A),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clickable { onSwitchToMasterBackup() }
                            .testTag("btn_switch_to_master_backup")
                    ) {
                        Text(
                            text = "Use PIN",
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (localFeedback != null) {
                Text(
                    text = localFeedback!!,
                    color = if (localIsError) Color(0xFFEF4444) else Color(0xFF34D399),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("advanced_lock_stage_feedback")
                )
            }

            // Type-specific interactive lock mechanism
            when (lockType) {
                // =============================================================
                // 1. TIME LOCK (DYNAMIC LIVE TIME PIN)
                // =============================================================
                AdvancedLockType.TIME_PIN -> {
                    val initialNow = remember { System.currentTimeMillis() }
                    var currentClockText by remember {
                        mutableStateOf(SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(initialNow)))
                    }
                    var expectedNowPin by remember(timeFormulaMode, timeOffsetMin) {
                        mutableStateOf(advRepo.computeExpectedTimePin(System.currentTimeMillis()))
                    }
                    var enteredTimePin by remember { mutableStateOf("") }

                    LaunchedEffect(timeFormulaMode, timeOffsetMin) {
                        while (true) {
                            val now = System.currentTimeMillis()
                            currentClockText = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(now))
                            expectedNowPin = advRepo.computeExpectedTimePin(now)
                            delay(1000L)
                        }
                    }

                    Surface(
                        color = Color(0xFF060B18),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "LIVE ATOMIC CLOCK",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                text = currentClockText.ifEmpty { "09:45:00" },
                                fontSize = 26.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Formula: ${timeFormulaMode.title}" +
                                    if (timeFormulaMode == TimePinFormulaMode.TIME_PLUS_OFFSET) " (+${timeOffsetMin}m)" else "",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isSetupMode) {
                                    "Current Live PIN: $expectedNowPin"
                                } else {
                                    "Enter 4-Digit Live Clock PIN (${timeFormulaMode.subtitle.substringBefore(" ->")})"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFDF73),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (isSetupMode) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TimePinFormulaMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = timeFormulaMode == mode,
                                    onClick = { advRepo.setTimePinFormulaMode(mode, timeOffsetMin) },
                                    label = { Text(mode.title.substringBefore(" ("), fontSize = 11.sp) }
                                )
                            }
                        }
                        if (timeFormulaMode == TimePinFormulaMode.TIME_PLUS_OFFSET) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        advRepo.setTimePinFormulaMode(
                                            timeFormulaMode,
                                            (timeOffsetMin - 1).coerceAtLeast(1)
                                        )
                                    }
                                ) { Text("-1m") }
                                Text(
                                    text = "Offset: +${timeOffsetMin} min",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                OutlinedButton(
                                    onClick = {
                                        advRepo.setTimePinFormulaMode(
                                            timeFormulaMode,
                                            (timeOffsetMin + 1).coerceAtMost(30)
                                        )
                                    }
                                ) { Text("+1m") }
                            }
                        }
                        Button(
                            onClick = {
                                onAuthenticatedOrConfigured(
                                    "TIME_DYNAMIC",
                                    "Formula: ${timeFormulaMode.title}"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_save_advanced_lock")
                        ) {
                            Text("Activate Dynamic Time Lock", fontWeight = FontWeight.ExtraBold)
                        }
                    } else {
                        // 4 PIN dots + compact numeric keypad for entering the live time PIN
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(4) { idx ->
                                val filled = idx < enteredTimePin.length
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(if (filled) accent else Color(0xFF1E293B))
                                        .border(1.dp, accent, CircleShape)
                                )
                            }
                        }

                        CompactNumericPad(
                            accent = accent,
                            onDigit = { d ->
                                if (enteredTimePin.length < 4) {
                                    enteredTimePin += d
                                    if (enteredTimePin.length == 4) {
                                        val ok = advRepo.verifyAdvancedLockInput(
                                            AdvancedLockType.TIME_PIN,
                                            enteredTimePin
                                        )
                                        if (ok) {
                                            localIsError = false
                                            localFeedback = "Live Time PIN Verified!"
                                            onAuthenticatedOrConfigured(enteredTimePin, null)
                                        } else {
                                            localIsError = true
                                            localFeedback = "Incorrect Time PIN (Expected ${timeFormulaMode.title})"
                                            enteredTimePin = ""
                                            onFailedAttempt("Incorrect Time PIN")
                                        }
                                    }
                                }
                            },
                            onClear = { enteredTimePin = "" }
                        )
                    }
                }

                // =============================================================
                // 2. GESTURE / SIGNATURE LOCK (FREEHAND DRAWING + FUZZY MATCH)
                // =============================================================
                AdvancedLockType.GESTURE_SIGNATURE -> {
                    val drawnPoints = remember { mutableStateListOf<Offset>() }
                    var detectedVector by remember { mutableStateOf("") }
                    val expectedGestureLen = remember(lockType, isSetupMode) {
                        advRepo.getExpectedStepCount(AdvancedLockType.GESTURE_SIGNATURE)
                    }

                    Text(
                        text = if (detectedVector.isEmpty()) {
                            "Draw your secret symbol on the pad (or tap Preset Shapes / Direction Pads)"
                        } else {
                            "Stroke Signature: $detectedVector"
                        },
                        fontSize = 12.sp,
                        color = Color(0xFFE2E8F0),
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF070B14))
                            .border(1.2.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                            .pointerInput(lockType, isSetupMode) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        drawnPoints.clear()
                                        drawnPoints.add(offset)
                                        localFeedback = null
                                    },
                                    onDrag = { change, _ ->
                                        drawnPoints.add(change.position)
                                        detectedVector = quantizeGesturePointsToSignature(drawnPoints)
                                    },
                                    onDragEnd = {
                                        detectedVector = quantizeGesturePointsToSignature(drawnPoints)
                                        if (!isSetupMode && detectedVector.isNotBlank()) {
                                            if (advRepo.verifyAdvancedLockInput(
                                                    AdvancedLockType.GESTURE_SIGNATURE,
                                                    detectedVector
                                                )
                                            ) {
                                                localIsError = false
                                                localFeedback = "Gesture Signature Verified!"
                                                onAuthenticatedOrConfigured(detectedVector, null)
                                            }
                                        }
                                    }
                                )
                            }
                            .testTag("canvas_gesture_signature")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stepX = size.width / 4f
                            val stepY = size.height / 4f
                            for (i in 1..3) {
                                drawLine(
                                    color = accent.copy(alpha = 0.12f),
                                    start = Offset(stepX * i, 0f),
                                    end = Offset(stepX * i, size.height),
                                    strokeWidth = 1f
                                )
                                drawLine(
                                    color = accent.copy(alpha = 0.12f),
                                    start = Offset(0f, stepY * i),
                                    end = Offset(size.width, stepY * i),
                                    strokeWidth = 1f
                                )
                            }

                            if (drawnPoints.size > 1) {
                                val strokePath = Path().apply {
                                    moveTo(drawnPoints.first().x, drawnPoints.first().y)
                                    for (idx in 1 until drawnPoints.size) {
                                        lineTo(drawnPoints[idx].x, drawnPoints[idx].y)
                                    }
                                }
                                drawPath(
                                    path = strokePath,
                                    color = accent.copy(alpha = 0.35f),
                                    style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = strokePath,
                                    brush = Brush.linearGradient(listOf(accent, Color.White, secondary)),
                                    style = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }

                    // 1-Tap Preset Gesture Shapes shown only in Setup Mode so unlock mode never exposes preset shortcuts
                    if (isSetupMode) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "C-Curve" to "E-SE-S-SW",
                                "L-Shape" to "S-E",
                                "Z-Bolt" to "E-SW-E",
                                "Check ✓" to "SE-NE"
                            ).forEach { (shapeName, vectorCode) ->
                                Surface(
                                    color = Color(0xFF1E293B),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, secondary.copy(alpha = 0.55f)),
                                    modifier = Modifier.clickable {
                                        detectedVector = vectorCode
                                    }
                                ) {
                                    Text(
                                        text = shapeName,
                                        color = Color(0xFFFFDF73),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick directional stroke builder chips for accessibility & deterministic testing
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("E", "SE", "S", "SW", "W", "NW", "N", "NE").forEach { dir ->
                            Surface(
                                color = Color(0xFF162038),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clickable {
                                        val parts = if (detectedVector.isEmpty()) emptyList() else detectedVector.split("-")
                                        if (parts.size < 4) {
                                            val updated = (parts + dir).joinToString("-")
                                            detectedVector = updated
                                            val newCount = parts.size + 1
                                            if (!isSetupMode && newCount >= expectedGestureLen) {
                                                if (advRepo.verifyAdvancedLockInput(
                                                        AdvancedLockType.GESTURE_SIGNATURE,
                                                        updated
                                                    )
                                                ) {
                                                    localIsError = false
                                                    localFeedback = "Gesture Signature Verified!"
                                                    onAuthenticatedOrConfigured(updated, null)
                                                }
                                            }
                                        }
                                    }
                                    .testTag("btn_gesture_dir_$dir")
                            ) {
                                Text(
                                    text = dir,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                drawnPoints.clear()
                                detectedVector = ""
                                localFeedback = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Clear")
                        }
                        Button(
                            onClick = {
                                if (detectedVector.isBlank()) {
                                    localIsError = true
                                    localFeedback = "Draw a gesture stroke first"
                                } else if (isSetupMode) {
                                    onAuthenticatedOrConfigured(detectedVector, "Signature: $detectedVector")
                                } else {
                                    if (advRepo.verifyAdvancedLockInput(AdvancedLockType.GESTURE_SIGNATURE, detectedVector)) {
                                        localIsError = false
                                        localFeedback = "Gesture Signature Verified!"
                                        onAuthenticatedOrConfigured(detectedVector, null)
                                    } else {
                                        localIsError = true
                                        localFeedback = "Signature mismatch. Try again."
                                        drawnPoints.clear()
                                        detectedVector = ""
                                        onFailedAttempt("Invalid gesture signature")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("btn_verify_gesture_signature")
                        ) {
                            Text(
                                text = if (isSetupMode) "Save Signature" else "Verify Signature",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // =============================================================
                // 3. KNOCK CODE LOCK (4 INVISIBLE STEALTH QUADRANTS + AUTO-UNLOCK)
                // =============================================================
                AdvancedLockType.KNOCK_CODE -> {
                    val knocks = remember { mutableStateListOf<Int>() }
                    var lastTappedQuad by remember { mutableIntStateOf(0) }
                    val expectedKnockSteps = remember(lockType, isSetupMode) {
                        advRepo.getExpectedStepCount(AdvancedLockType.KNOCK_CODE)
                    }

                    Text(
                        text = if (knocks.isEmpty()) {
                            if (isSetupMode) "Tap 4 to 6 knocks across the 4 Stealth Quadrants"
                            else "Tap your $expectedKnockSteps-knock rhythm across the 4 Quadrants"
                        } else {
                            "Knocks (${knocks.size}/${if (isSetupMode) 6 else expectedKnockSteps}): " +
                                (if (isSetupMode) knocks.joinToString("-") else "● ".repeat(knocks.size))
                        },
                        fontSize = 12.sp,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(listOf(1, 2), listOf(3, 4)).forEach { rowQuads ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowQuads.forEach { qNum ->
                                    val isRecentTap = lastTappedQuad == qNum && knocks.isNotEmpty()
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(80.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(
                                                if (isRecentTap) accent.copy(alpha = 0.22f)
                                                else Color(0xFF081120)
                                            )
                                            .border(
                                                if (isRecentTap) 2.dp else 1.2.dp,
                                                if (isRecentTap) accent else accent.copy(alpha = 0.45f),
                                                RoundedCornerShape(18.dp)
                                            )
                                            .clickable {
                                                if (knocks.size < 8) {
                                                    lastTappedQuad = qNum
                                                    knocks.add(qNum)
                                                    if (!isSetupMode && knocks.size == expectedKnockSteps) {
                                                        val canonical = knocks.joinToString("-")
                                                        if (advRepo.verifyAdvancedLockInput(
                                                                AdvancedLockType.KNOCK_CODE,
                                                                canonical
                                                            )
                                                        ) {
                                                            localIsError = false
                                                            localFeedback = "Knock Rhythm Verified!"
                                                            onAuthenticatedOrConfigured(canonical, null)
                                                        } else {
                                                            localIsError = true
                                                            localFeedback = "Wrong Knock Rhythm!"
                                                            knocks.clear()
                                                            lastTappedQuad = 0
                                                            onFailedAttempt("Invalid knock sequence")
                                                        }
                                                    }
                                                }
                                            }
                                            .testTag("quadrant_knock_$qNum"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.TouchApp,
                                                contentDescription = "Quadrant $qNum",
                                                tint = accent.copy(alpha = 0.75f),
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Text(
                                                text = "QUADRANT $qNum",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF94A3B8),
                                                letterSpacing = 1.2.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                knocks.clear()
                                lastTappedQuad = 0
                                localFeedback = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset")
                        }
                        Button(
                            onClick = {
                                val canonical = knocks.joinToString("-")
                                if (knocks.size < 4) {
                                    localIsError = true
                                    localFeedback = "Tap at least 4 knocks"
                                } else if (isSetupMode) {
                                    onAuthenticatedOrConfigured(canonical, "Knock Code: $canonical")
                                } else {
                                    if (advRepo.verifyAdvancedLockInput(AdvancedLockType.KNOCK_CODE, canonical)) {
                                        localIsError = false
                                        localFeedback = "Knock Rhythm Verified!"
                                        onAuthenticatedOrConfigured(canonical, null)
                                    } else {
                                        localIsError = true
                                        localFeedback = "Wrong Knock Rhythm!"
                                        knocks.clear()
                                        onFailedAttempt("Invalid knock sequence")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("btn_verify_knock_code")
                        ) {
                            Text(
                                text = if (isSetupMode) "Save Knock Code" else "Unlock Knock Code",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // =============================================================
                // 4. ROTARY SAFE COMBINATION LOCK (3-NUMBER BANK VAULT DIAL)
                // =============================================================
                AdvancedLockType.ROTARY_SAFE_COMBO -> {
                    var currentDialNumber by remember { mutableIntStateOf(20) }
                    val lockedStops = remember { mutableStateListOf<Int>() }

                    Text(
                        text = "Locked Stops (${lockedStops.size}/3): " +
                            if (lockedStops.isEmpty()) "None" else lockedStops.joinToString(" -> "),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFDF73)
                    )

                    // Interactive Vault Dial Wheel + Step Controls
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    val center = Offset(size.width / 2f, size.height / 2f)
                                    val pos = change.position
                                    val angleDeg = ((atan2(
                                        (pos.y - center.y).toDouble(),
                                        (pos.x - center.x).toDouble()
                                    ) * 180.0 / PI) + 450.0) % 360.0
                                    // Snap wheel drag to multiples of 5 for effortless precision
                                    val rawVal = ((angleDeg / 360.0) * 100.0).roundToInt().coerceIn(0, 99)
                                    val snapped = ((rawVal + 2) / 5 * 5) % 100
                                    if (snapped != currentDialNumber) {
                                        soundEngine.playDialTick(view)
                                    }
                                    currentDialNumber = snapped
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension * 0.46f
                            val c = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF2B210B), Color(0xFF0E0B06)),
                                    center = c,
                                    radius = r
                                ),
                                radius = r,
                                center = c
                            )
                            drawCircle(
                                color = Color(0xFFD4AF37),
                                radius = r,
                                center = c,
                                style = Stroke(width = 5f)
                            )
                            for (tick in 0 until 20) {
                                val a = (tick * 18.0 - 90.0) * PI / 180.0
                                val p1 = Offset(c.x + cos(a).toFloat() * (r * 0.78f), c.y + sin(a).toFloat() * (r * 0.78f))
                                val p2 = Offset(c.x + cos(a).toFloat() * (r * 0.94f), c.y + sin(a).toFloat() * (r * 0.94f))
                                drawLine(
                                    color = if (tick % 5 == 0) Color(0xFFFFDF73) else Color(0xFF9A7B2C),
                                    start = p1,
                                    end = p2,
                                    strokeWidth = if (tick % 5 == 0) 3.5f else 1.8f
                                )
                            }
                            // Active dial pointer marker
                            val activeAngle = ((currentDialNumber / 100.0) * 360.0 - 90.0) * PI / 180.0
                            val markerPos = Offset(
                                c.x + cos(activeAngle).toFloat() * (r * 0.72f),
                                c.y + sin(activeAngle).toFloat() * (r * 0.72f)
                            )
                            drawCircle(
                                color = Color(0xFFFFDF73),
                                radius = 7f,
                                center = markerPos
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format(Locale.US, "%02d", currentDialNumber),
                                fontSize = 30.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFDF73)
                            )
                            Text(
                                text = "SAFE DIAL",
                                fontSize = 9.sp,
                                color = Color(0xFFD4AF37),
                                letterSpacing = 1.4.sp
                            )
                        }
                    }

                    // Precision Step Buttons (-10, -1, +1, +10)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(-10 to "-10", -1 to "-1", 1 to "+1", 10 to "+10").forEach { (delta, label) ->
                            Surface(
                                color = Color(0xFF1A160B),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .clickable {
                                        currentDialNumber = (currentDialNumber + delta + 100) % 100
                                    }
                                    .testTag("btn_safe_dial_$label")
                            ) {
                                Text(
                                    text = label,
                                    color = Color(0xFFFFDF73),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                lockedStops.clear()
                                localFeedback = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset")
                        }
                        Button(
                            onClick = {
                                if (lockedStops.size < 3) {
                                    lockedStops.add(currentDialNumber)
                                }
                                if (lockedStops.size == 3) {
                                    val combo = lockedStops.joinToString("-")
                                    if (isSetupMode) {
                                        onAuthenticatedOrConfigured(combo, "Safe Stops: $combo")
                                    } else {
                                        if (advRepo.verifyAdvancedLockInput(AdvancedLockType.ROTARY_SAFE_COMBO, combo)) {
                                            localIsError = false
                                            localFeedback = "Vault Combination Unlocked!"
                                            onAuthenticatedOrConfigured(combo, null)
                                        } else {
                                            localIsError = true
                                            localFeedback = "Wrong Vault Combination ($combo)"
                                            lockedStops.clear()
                                            onFailedAttempt("Invalid rotary safe combination")
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD4AF37),
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .weight(1.6f)
                                .testTag("btn_lock_safe_stop")
                        ) {
                            Text(
                                text = if (lockedStops.size < 2) {
                                    "Lock Stop #${lockedStops.size + 1} (${currentDialNumber})"
                                } else {
                                    "Lock Final Stop #3 (${currentDialNumber})"
                                },
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // =============================================================
                // 5. VOLUME BUTTON SEQUENCE LOCK (HARDWARE KEY + AUTO-UNLOCK)
                // =============================================================
                AdvancedLockType.VOLUME_KEY_SEQUENCE -> {
                    val volSequence = remember { mutableStateListOf<String>() }
                    val focusRequester = remember { FocusRequester() }
                    val expectedVolSteps = remember(lockType, isSetupMode) {
                        advRepo.getExpectedStepCount(AdvancedLockType.VOLUME_KEY_SEQUENCE)
                    }

                    fun appendVolumeStep(dir: String) {
                        if (volSequence.size < 8) {
                            volSequence.add(dir)
                            if (!isSetupMode && volSequence.size == expectedVolSteps) {
                                val canonical = volSequence.joinToString("-")
                                if (advRepo.verifyAdvancedLockInput(
                                        AdvancedLockType.VOLUME_KEY_SEQUENCE,
                                        canonical
                                    )
                                ) {
                                    localIsError = false
                                    localFeedback = "Volume Sequence Verified!"
                                    onAuthenticatedOrConfigured(canonical, null)
                                } else {
                                    localIsError = true
                                    localFeedback = "Incorrect Volume Sequence!"
                                    volSequence.clear()
                                    onFailedAttempt("Invalid volume sequence")
                                }
                            }
                        }
                    }

                    // Activate Activity-level hardware volume key interception while on screen
                    DisposableEffect(lockType) {
                        advRepo.isVolumeCaptureActive = true
                        onDispose {
                            advRepo.isVolumeCaptureActive = false
                        }
                    }

                    // Listen to physical phone Volume Up / Volume Down events from Activity.dispatchKeyEvent
                    LaunchedEffect(lockType, isSetupMode) {
                        try {
                            focusRequester.requestFocus()
                        } catch (_: Exception) {
                        }
                        advRepo.hardwareVolumeKeyEvents.collect { hardwareDir ->
                            appendVolumeStep(hardwareDir)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .focusTarget()
                            .onKeyEvent { event ->
                                if (event.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                                    when (event.nativeKeyEvent.keyCode) {
                                        KeyEvent.KEYCODE_VOLUME_UP -> {
                                            appendVolumeStep("UP")
                                            true
                                        }
                                        KeyEvent.KEYCODE_VOLUME_DOWN -> {
                                            appendVolumeStep("DOWN")
                                            true
                                        }
                                        else -> false
                                    }
                                } else {
                                    false
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (volSequence.isEmpty()) {
                                    "Press phone Volume Up / Down buttons (or tap on-screen keys)"
                                } else {
                                    "Sequence (${volSequence.size}/${if (isSetupMode) 6 else expectedVolSteps}): " +
                                        volSequence.joinToString(" -> ")
                                },
                                fontSize = 12.sp,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { appendVolumeStep("UP") },
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("btn_vol_up")
                                ) {
                                    Text("VOLUME UP (+)", fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                                Button(
                                    onClick = { appendVolumeStep("DOWN") },
                                    colors = ButtonDefaults.buttonColors(containerColor = secondary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .testTag("btn_vol_down")
                                ) {
                                    Text("VOLUME DOWN (-)", fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        volSequence.clear()
                                        localFeedback = null
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Clear")
                                }
                                Button(
                                    onClick = {
                                        val canonical = volSequence.joinToString("-")
                                        if (volSequence.size < 4) {
                                            localIsError = true
                                            localFeedback = "Enter at least 4 Volume steps"
                                        } else if (isSetupMode) {
                                            onAuthenticatedOrConfigured(canonical, "Volume: $canonical")
                                        } else {
                                            if (advRepo.verifyAdvancedLockInput(AdvancedLockType.VOLUME_KEY_SEQUENCE, canonical)) {
                                                localIsError = false
                                                localFeedback = "Volume Sequence Verified!"
                                                onAuthenticatedOrConfigured(canonical, null)
                                            } else {
                                                localIsError = true
                                                localFeedback = "Incorrect Volume Sequence!"
                                                volSequence.clear()
                                                onFailedAttempt("Invalid volume sequence")
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.Black),
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .testTag("btn_verify_volume_sequence")
                                ) {
                                    Text(
                                        text = if (isSetupMode) "Save Sequence" else "Verify Volume Lock",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // =============================================================
                // 6. COLOR & MUSICAL PIANO TILE LOCK (SYNTH AUDIO + AUTO-UNLOCK)
                // =============================================================
                AdvancedLockType.COLOR_PIANO_SEQUENCE -> {
                    val selectedColors = remember { mutableStateListOf<String>() }
                    val expectedColorSteps = remember(lockType, isSetupMode) {
                        advRepo.getExpectedStepCount(AdvancedLockType.COLOR_PIANO_SEQUENCE)
                    }
                    val colorTiles = remember {
                        listOf(
                            Triple("RED", "Ruby (Sa)", Color(0xFFEF4444)),
                            Triple("GOLD", "Amber (Re)", Color(0xFFF59E0B)),
                            Triple("GREEN", "Emerald (Ga)", Color(0xFF10B981)),
                            Triple("CYAN", "Cyan (Ma)", Color(0xFF06B6D4)),
                            Triple("BLUE", "Sapphire (Pa)", Color(0xFF3B82F6)),
                            Triple("PURPLE", "Violet (Dha)", Color(0xFFA855F7))
                        )
                    }

                    Text(
                        text = if (selectedColors.isEmpty()) {
                            "Tap $expectedColorSteps Color / Piano Tiles in your secret melody order"
                        } else {
                            "Melody (${selectedColors.size}/$expectedColorSteps): " + selectedColors.joinToString(" -> ")
                        },
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        colorTiles.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { (code, label, tileColor) ->
                                    val isLastPicked = selectedColors.lastOrNull() == code
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(62.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isLastPicked) tileColor.copy(alpha = 0.55f)
                                                else tileColor.copy(alpha = 0.28f)
                                            )
                                            .border(
                                                if (isLastPicked) 2.2.dp else 1.5.dp,
                                                tileColor,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                playPianoTileTone(code, enabled = true)
                                                if (selectedColors.size < 6) {
                                                    selectedColors.add(code)
                                                    if (!isSetupMode && selectedColors.size == expectedColorSteps) {
                                                        val canonical = selectedColors.joinToString("-")
                                                        if (advRepo.verifyAdvancedLockInput(AdvancedLockType.COLOR_PIANO_SEQUENCE, canonical)) {
                                                            localIsError = false
                                                            localFeedback = "Color & Piano Sequence Verified!"
                                                            onAuthenticatedOrConfigured(canonical, null)
                                                        } else {
                                                            localIsError = true
                                                            localFeedback = "Wrong Color Sequence!"
                                                            selectedColors.clear()
                                                            onFailedAttempt("Invalid color sequence")
                                                        }
                                                    }
                                                }
                                            }
                                            .testTag("tile_color_piano_$code"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                selectedColors.clear()
                                localFeedback = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset")
                        }
                        if (isSetupMode) {
                            Button(
                                onClick = {
                                    if (selectedColors.size >= 4) {
                                        val canonical = selectedColors.take(4).joinToString("-")
                                        onAuthenticatedOrConfigured(canonical, "Color Melody: $canonical")
                                    } else {
                                        localIsError = true
                                        localFeedback = "Select 4 color tiles"
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                                modifier = Modifier.weight(1.4f)
                            ) {
                                Text("Save Color Lock", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // =============================================================
                // 7. GRAVITY / TILT SENSOR LOCK (BUBBLE RADAR + AUTO-UNLOCK)
                // =============================================================
                AdvancedLockType.GRAVITY_TILT_MOTION -> {
                    val tiltSteps = remember { mutableStateListOf<String>() }
                    var liveTiltReadout by remember { mutableStateOf("Flat / Neutral") }
                    var lastRecordedDir by remember { mutableStateOf<String?>(null) }
                    var bubbleX by remember { mutableFloatStateOf(0f) }
                    var bubbleY by remember { mutableFloatStateOf(0f) }
                    val expectedTiltSteps = remember(lockType, isSetupMode) {
                        advRepo.getExpectedStepCount(AdvancedLockType.GRAVITY_TILT_MOTION)
                    }

                    fun recordTiltStep(dir: String) {
                        if (tiltSteps.size < 4) {
                            tiltSteps.add(dir)
                            if (!isSetupMode && tiltSteps.size == expectedTiltSteps) {
                                val canonical = tiltSteps.joinToString("-")
                                if (advRepo.verifyAdvancedLockInput(
                                        AdvancedLockType.GRAVITY_TILT_MOTION,
                                        canonical
                                    )
                                ) {
                                    localIsError = false
                                    localFeedback = "Gravity Tilt Sequence Verified!"
                                    onAuthenticatedOrConfigured(canonical, null)
                                } else {
                                    localIsError = true
                                    localFeedback = "Wrong Tilt Sequence!"
                                    tiltSteps.clear()
                                    onFailedAttempt("Invalid tilt sequence")
                                }
                            }
                        }
                    }

                    // Real Android Accelerometer Sensor Integration (with graceful fallback on sensorless phones)
                    DisposableEffect(lockType, isSetupMode) {
                        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
                        val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                        if (accel == null) {
                            liveTiltReadout = "Touch Pads Active (No Hardware Tilt Sensor)"
                        }
                        val listener = object : SensorEventListener {
                            override fun onSensorChanged(event: SensorEvent?) {
                                val values = event?.values ?: return
                                if (values.size < 2) return
                                val x = values[0]
                                val y = values[1]
                                bubbleX = (-x / 7f).coerceIn(-1f, 1f)
                                bubbleY = ((y - 2f) / 7f).coerceIn(-1f, 1f)
                                val detected = when {
                                    x > 4.2f -> "LEFT"
                                    x < -4.2f -> "RIGHT"
                                    y < -3.0f -> "UP"
                                    y > 7.2f -> "DOWN"
                                    else -> null
                                }
                                if (detected == null) {
                                    lastRecordedDir = null
                                    liveTiltReadout = "Neutral (${String.format(Locale.US, "%.1f, %.1f", x, y)})"
                                } else {
                                    liveTiltReadout = "Tilted $detected"
                                    if (detected != lastRecordedDir && tiltSteps.size < 4) {
                                        lastRecordedDir = detected
                                        recordTiltStep(detected)
                                    }
                                }
                            }

                            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                        }
                        if (sensorManager != null && accel != null) {
                            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
                        }
                        onDispose {
                            sensorManager?.unregisterListener(listener)
                        }
                    }

                    // Live 2D Bubble-Level Radar + Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF071324))
                                .border(1.2.dp, accent.copy(alpha = 0.65f), CircleShape)
                        ) {
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val maxR = size.minDimension * 0.36f
                            drawCircle(color = accent.copy(alpha = 0.25f), radius = maxR, center = c, style = Stroke(width = 1.5f))
                            drawLine(accent.copy(alpha = 0.2f), Offset(c.x, 0f), Offset(c.x, size.height), 1f)
                            drawLine(accent.copy(alpha = 0.2f), Offset(0f, c.y), Offset(size.width, c.y), 1f)
                            val bPos = Offset(c.x + bubbleX * maxR, c.y + bubbleY * maxR)
                            drawCircle(color = accent, radius = 9f, center = bPos)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sensor: $liveTiltReadout",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = "Steps (${tiltSteps.size}/$expectedTiltSteps): " +
                                    if (tiltSteps.isEmpty()) "Tilt phone or tap pads" else tiltSteps.joinToString(" -> "),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("LEFT", "UP", "RIGHT", "DOWN").forEach { dir ->
                            Button(
                                onClick = { recordTiltStep(dir) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF162440)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_tilt_$dir")
                            ) {
                                Text(dir, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                tiltSteps.clear()
                                localFeedback = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset")
                        }
                        Button(
                            onClick = {
                                val canonical = tiltSteps.joinToString("-")
                                if (tiltSteps.size < 4) {
                                    localIsError = true
                                    localFeedback = "Complete 4 tilt directions"
                                } else if (isSetupMode) {
                                    onAuthenticatedOrConfigured(canonical, "Tilt Sequence: $canonical")
                                } else {
                                    if (advRepo.verifyAdvancedLockInput(AdvancedLockType.GRAVITY_TILT_MOTION, canonical)) {
                                        localIsError = false
                                        localFeedback = "Gravity Tilt Sequence Verified!"
                                        onAuthenticatedOrConfigured(canonical, null)
                                    } else {
                                        localIsError = true
                                        localFeedback = "Wrong Tilt Sequence!"
                                        tiltSteps.clear()
                                        onFailedAttempt("Invalid tilt sequence")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("btn_verify_tilt_lock")
                        ) {
                            Text(
                                text = if (isSetupMode) "Save Tilt Lock" else "Verify Tilt Lock",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // =============================================================
                // 8. PICTURE TOUCH-POINT LOCK (3 SECRET SPOTS IN PHOTO SCENE)
                // =============================================================
                AdvancedLockType.PICTURE_TOUCH_POINTS -> {
                    val touchedSpots = remember { mutableStateListOf<String>() }
                    val rows = listOf("A", "B", "C", "D")
                    val cols = listOf(1, 2, 3)
                    val landmarkNames = remember {
                        mapOf(
                            "A1" to "Core", "A2" to "Laser", "A3" to "Turret",
                            "B1" to "Gate", "B2" to "Nexus", "B3" to "Portal",
                            "C1" to "Prism", "C2" to "Orb", "C3" to "Relay",
                            "D1" to "Vault", "D2" to "Sentinel", "D3" to "Keystone"
                        )
                    }

                    Text(
                        text = "Touch 3 Secret Spots on the Cyber-Vault Scene (${touchedSpots.size}/3): " +
                            if (isSetupMode) touchedSpots.joinToString(" -> ") else "● ".repeat(touchedSpots.size),
                        fontSize = 12.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF0A192F), Color(0xFF1E1B4B), Color(0xFF0F172A))
                                )
                            )
                            .border(1.2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rows.forEach { rLabel ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    cols.forEach { cNum ->
                                        val spotCode = "$rLabel$cNum"
                                        val pickOrder = touchedSpots.indexOf(spotCode)
                                        val isPicked = pickOrder >= 0
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isPicked) accent.copy(alpha = 0.35f)
                                                    else Color.White.copy(alpha = 0.05f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isPicked) accent else Color.White.copy(alpha = 0.16f),
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    if (touchedSpots.size < 3) {
                                                        touchedSpots.add(spotCode)
                                                        if (!isSetupMode && touchedSpots.size == 3) {
                                                            val canonical = touchedSpots.joinToString("-")
                                                            if (advRepo.verifyAdvancedLockInput(AdvancedLockType.PICTURE_TOUCH_POINTS, canonical)) {
                                                                localIsError = false
                                                                localFeedback = "Picture Touch-Points Verified!"
                                                                onAuthenticatedOrConfigured(canonical, null)
                                                            } else {
                                                                localIsError = true
                                                                localFeedback = "Wrong Touch Points!"
                                                                touchedSpots.clear()
                                                                onFailedAttempt("Invalid picture touch points")
                                                            }
                                                        }
                                                    }
                                                }
                                                .testTag("spot_picture_$spotCode"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isPicked) "#${pickOrder + 1} $spotCode"
                                                else "$spotCode ${landmarkNames[spotCode].orEmpty()}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPicked) Color.White else Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                touchedSpots.clear()
                                localFeedback = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset")
                        }
                        if (isSetupMode) {
                            Button(
                                onClick = {
                                    if (touchedSpots.size == 3) {
                                        val canonical = touchedSpots.joinToString("-")
                                        onAuthenticatedOrConfigured(canonical, "Touch Spots: $canonical")
                                    } else {
                                        localIsError = true
                                        localFeedback = "Select 3 spots on the picture"
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                                modifier = Modifier.weight(1.4f)
                            ) {
                                Text("Save 3 Touch Spots", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // =============================================================
                // 9. MATH / BRAIN PUZZLE LOCK (SECRET KEY EQUATION + AUTO-UNLOCK)
                // =============================================================
                AdvancedLockType.MATH_PUZZLE_KEY -> {
                    val challengeCandidates = remember {
                        listOf(Pair(12, 2), Pair(8, 3), Pair(15, 2), Pair(10, 4), Pair(6, 5))
                    }
                    var challengeIdx by remember { mutableIntStateOf(0) }
                    val challengePair = challengeCandidates[challengeIdx % challengeCandidates.size]
                    var enteredAnswer by remember { mutableStateOf("") }
                    val secretK = remember(isSetupMode) { advRepo.getMathSecretKeyNumber() }

                    Surface(
                        color = Color(0xFF18120B),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isSetupMode) {
                                        "SET YOUR SECRET KEY NUMBER (K)"
                                    } else {
                                        "SOLVE USING YOUR SECRET KEY (K)"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                                if (!isSetupMode) {
                                    Text(
                                        text = "New Puzzle ↻",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFDF73),
                                        modifier = Modifier.clickable {
                                            challengeIdx++
                                            enteredAnswer = ""
                                            localFeedback = null
                                        }
                                    )
                                }
                            }
                            Text(
                                text = if (isSetupMode) {
                                    "K = ${enteredAnswer.ifEmpty { secretK.toString() }}"
                                } else {
                                    "${challengePair.first} + (K × ${challengePair.second}) = ${enteredAnswer.ifEmpty { "?" }}"
                                },
                                fontSize = 24.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    CompactNumericPad(
                        accent = accent,
                        onDigit = { d ->
                            if (enteredAnswer.length < 4) {
                                enteredAnswer += d
                                // Auto-unlock immediately when the typed answer equals the expected math solution
                                if (!isSetupMode && advRepo.verifyAdvancedLockInput(
                                        type = AdvancedLockType.MATH_PUZZLE_KEY,
                                        candidateInput = enteredAnswer,
                                        mathChallengePair = challengePair
                                    )
                                ) {
                                    localIsError = false
                                    localFeedback = "Equation Solved! Unlocking..."
                                    onAuthenticatedOrConfigured(enteredAnswer, null)
                                }
                            }
                        },
                        onClear = { enteredAnswer = "" }
                    )

                    Button(
                        onClick = {
                            if (enteredAnswer.isBlank()) {
                                localIsError = true
                                localFeedback = "Enter a number first"
                            } else if (isSetupMode) {
                                onAuthenticatedOrConfigured(enteredAnswer, "Secret Key K = $enteredAnswer")
                            } else {
                                val ok = advRepo.verifyAdvancedLockInput(
                                    type = AdvancedLockType.MATH_PUZZLE_KEY,
                                    candidateInput = enteredAnswer,
                                    mathChallengePair = challengePair
                                )
                                if (ok) {
                                    localIsError = false
                                    localFeedback = "Equation Solved! Unlocking..."
                                    onAuthenticatedOrConfigured(enteredAnswer, null)
                                } else {
                                    localIsError = true
                                    localFeedback = "Wrong Answer! Formula: ${challengePair.first} + (K × ${challengePair.second})"
                                    enteredAnswer = ""
                                    onFailedAttempt("Wrong math puzzle answer")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_submit_math_puzzle")
                    ) {
                        Text(
                            text = if (isSetupMode) "Save Secret Key (K)" else "Submit Answer",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // =============================================================
                // 10. DUAL-FACTOR (2FA) COMBO LOCK (STAGE 1 PATTERN + STAGE 2 PIN)
                // =============================================================
                AdvancedLockType.DUAL_FACTOR_COMBO -> {
                    var stage1Pattern by remember { mutableStateOf("") }
                    var stage1Done by remember { mutableStateOf(false) }
                    var stage2Pin by remember { mutableStateOf("") }

                    Text(
                        text = if (!stage1Done) {
                            if (isSetupMode) "STAGE 1 OF 2: Tap or Draw 4 Pattern Nodes (Default: 0 -> 1 -> 2 -> 5)"
                            else "STAGE 1 OF 2: Enter Your 4-Node Secret Pattern"
                        } else {
                            if (isSetupMode) "STAGE 2 OF 2: Enter 4-Digit PIN (Default: 2580)"
                            else "STAGE 2 OF 2: Enter Your 4-Digit Secret PIN"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        textAlign = TextAlign.Center
                    )

                    if (!stage1Done) {
                        val pickedNodes = remember { mutableStateListOf<Int>() }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8)).forEach { rowNodes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                                ) {
                                    rowNodes.forEach { nodeIdx ->
                                        val selected = pickedNodes.contains(nodeIdx)
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(if (selected) accent else Color(0xFF162035))
                                                .border(1.5.dp, accent, CircleShape)
                                                .clickable {
                                                    if (!pickedNodes.contains(nodeIdx)) {
                                                        pickedNodes.add(nodeIdx)
                                                        if (pickedNodes.size == 4) {
                                                            stage1Pattern = pickedNodes.joinToString("-")
                                                            stage1Done = true
                                                        }
                                                    }
                                                }
                                                .testTag("node_2fa_pattern_$nodeIdx"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = nodeIdx.toString(),
                                                color = if (selected) Color.Black else Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            if (pickedNodes.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { pickedNodes.clear() },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text("Reset Pattern (${pickedNodes.size}/4)")
                                }
                            }
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(4) { idx ->
                                val filled = idx < stage2Pin.length
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (filled) accent else Color(0xFF1E293B))
                                        .border(1.dp, accent, CircleShape)
                                )
                            }
                        }
                        CompactNumericPad(
                            accent = accent,
                            onDigit = { d ->
                                if (stage2Pin.length < 4) {
                                    stage2Pin += d
                                    if (stage2Pin.length == 4) {
                                        val combined = "$stage1Pattern|$stage2Pin"
                                        if (isSetupMode) {
                                            onAuthenticatedOrConfigured(combined, "2FA: Pattern($stage1Pattern) + PIN($stage2Pin)")
                                        } else {
                                            if (advRepo.verifyAdvancedLockInput(AdvancedLockType.DUAL_FACTOR_COMBO, combined)) {
                                                localIsError = false
                                                localFeedback = "Dual-Factor (Pattern + PIN) Verified!"
                                                onAuthenticatedOrConfigured(combined, null)
                                            } else {
                                                localIsError = true
                                                localFeedback = "2FA Mismatch! Restarting Stage 1..."
                                                stage1Pattern = ""
                                                stage2Pin = ""
                                                stage1Done = false
                                                onFailedAttempt("Invalid 2FA combination")
                                            }
                                        }
                                    }
                                }
                            },
                            onClear = { stage2Pin = "" }
                        )
                    }
                }

                // =============================================================
                // 11. SLIDER EQUALIZER / COMBINATION TUMBLER LOCK
                // =============================================================
                AdvancedLockType.SLIDER_TUMBLER_MIXER -> {
                    val sliders = remember(isSetupMode) {
                        if (isSetupMode) mutableStateListOf(3, 7, 2, 8)
                        else mutableStateListOf(0, 0, 0, 0)
                    }

                    fun checkAutoTumblerUnlock() {
                        if (!isSetupMode) {
                            val canonical = sliders.joinToString("-")
                            if (advRepo.verifyAdvancedLockInput(
                                    AdvancedLockType.SLIDER_TUMBLER_MIXER,
                                    canonical
                                )
                            ) {
                                localIsError = false
                                localFeedback = "Equalizer Tumblers Aligned!"
                                onAuthenticatedOrConfigured(canonical, null)
                            }
                        }
                    }

                    Text(
                        text = "Tumbler Code: [ ${sliders.joinToString(" - ")} ]",
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (idx in 0 until 4) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "CH${idx + 1}:${sliders[idx]}",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    modifier = Modifier.width(46.dp)
                                )
                                Surface(
                                    color = Color(0xFF181E34),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                    modifier = Modifier.clickable {
                                        sliders[idx] = (sliders[idx] - 1).coerceAtLeast(0)
                                        checkAutoTumblerUnlock()
                                    }
                                ) {
                                    Text(
                                        text = "-",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Slider(
                                    value = sliders[idx].toFloat(),
                                    onValueChange = {
                                        sliders[idx] = it.roundToInt().coerceIn(0, 9)
                                    },
                                    onValueChangeFinished = {
                                        checkAutoTumblerUnlock()
                                    },
                                    valueRange = 0f..9f,
                                    steps = 8,
                                    colors = SliderDefaults.colors(
                                        thumbColor = accent,
                                        activeTrackColor = accent
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("slider_tumbler_$idx")
                                )
                                Surface(
                                    color = Color(0xFF181E34),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                    modifier = Modifier.clickable {
                                        sliders[idx] = (sliders[idx] + 1).coerceAtMost(9)
                                        checkAutoTumblerUnlock()
                                    }
                                ) {
                                    Text(
                                        text = "+",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val canonical = sliders.joinToString("-")
                            if (isSetupMode) {
                                onAuthenticatedOrConfigured(canonical, "Sliders: $canonical")
                            } else {
                                if (advRepo.verifyAdvancedLockInput(AdvancedLockType.SLIDER_TUMBLER_MIXER, canonical)) {
                                    localIsError = false
                                    localFeedback = "Equalizer Tumblers Aligned!"
                                    onAuthenticatedOrConfigured(canonical, null)
                                } else {
                                    localIsError = true
                                    localFeedback = "Tumblers misaligned ($canonical)"
                                    onFailedAttempt("Invalid slider tumbler code")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_verify_slider_tumbler")
                    ) {
                        Text(
                            text = if (isSetupMode) "Save Tumbler Code" else "Engage Tumbler Lock",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // =============================================================
                // 12. CALCULATOR & FAKE CRASH DISGUISE LOCK
                // =============================================================
                AdvancedLockType.CALCULATOR_CRASH_DISGUISE -> {
                    var calcBuffer by remember { mutableStateOf("") }
                    var crashPinUnlocked by remember { mutableStateOf(false) }

                    if (isSetupMode) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DisguiseLockVariant.entries.forEach { v ->
                                FilterChip(
                                    selected = disguiseVariant == v,
                                    onClick = { advRepo.setDisguiseVariant(v) },
                                    label = { Text(v.title, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    if (disguiseVariant == DisguiseLockVariant.FAKE_CRASH && !crashPinUnlocked && !isSetupMode) {
                        // Fake System Crash Dialog Disguise
                        Surface(
                            color = Color(0xFF1E222A),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier
                                        .size(36.dp)
                                        .combinedClickable(
                                            onClick = { crashPinUnlocked = true },
                                            onLongClick = { crashPinUnlocked = true }
                                        )
                                        .testTag("icon_fake_crash_secret_trigger")
                                )
                                Text(
                                    text = "Unfortunately, App has stopped",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    modifier = Modifier
                                        .combinedClickable(
                                            onClick = { crashPinUnlocked = true },
                                            onLongClick = { crashPinUnlocked = true }
                                        )
                                        .testTag("title_fake_crash_secret_trigger")
                                )
                                Text(
                                    text = "System runtime exception 0x80040111. Tap or long-press the error header to enter recovery PIN.",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        // Working Calculator Display + Real Math Operators + Secret '=' Unlock Trigger
                        Surface(
                            color = Color(0xFF06120B),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = if (isSetupMode) "ENTER SECRET CALCULATOR PIN" else "SCIENTIFIC CALCULATOR",
                                    fontSize = 10.sp,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = calcBuffer.ifEmpty { "0" },
                                    fontSize = 26.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }

                        if (!isSetupMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("+", "-", "×", "÷").forEach { op ->
                                    Surface(
                                        color = Color(0xFF0F2419),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp)
                                            .clickable {
                                                if (calcBuffer.isNotEmpty() && calcBuffer.last().isDigit()) {
                                                    calcBuffer += op
                                                }
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = op,
                                                color = accent,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        CompactNumericPad(
                            accent = accent,
                            onDigit = { d ->
                                if (calcBuffer.length < 12) {
                                    calcBuffer += d
                                    // Auto-unlock immediately when the typed digits match the secret Calculator PIN
                                    if (!isSetupMode && advRepo.verifyAdvancedLockInput(
                                            AdvancedLockType.CALCULATOR_CRASH_DISGUISE,
                                            calcBuffer
                                        )
                                    ) {
                                        localIsError = false
                                        localFeedback = "Secret Calculator Code Verified!"
                                        onAuthenticatedOrConfigured(calcBuffer, null)
                                    }
                                }
                            },
                            onClear = { calcBuffer = "" }
                        )

                        Button(
                            onClick = {
                                if (isSetupMode) {
                                    if (calcBuffer.length < 4) {
                                        localIsError = true
                                        localFeedback = "Enter at least 4 digits"
                                    } else {
                                        onAuthenticatedOrConfigured(calcBuffer, "Calculator Secret: $calcBuffer + '='")
                                    }
                                } else {
                                    if (advRepo.verifyAdvancedLockInput(AdvancedLockType.CALCULATOR_CRASH_DISGUISE, calcBuffer)) {
                                        localIsError = false
                                        localFeedback = "Secret Calculator Code Verified!"
                                        onAuthenticatedOrConfigured(calcBuffer, null)
                                    } else {
                                        val mathResult = evaluateCalculatorExpression(calcBuffer)
                                        localIsError = false
                                        localFeedback = "Result: $calcBuffer = $mathResult"
                                        calcBuffer = mathResult
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_calculator_equals_unlock")
                        ) {
                            Text(
                                text = if (isSetupMode) "Save Secret PIN ($calcBuffer)" else "= (Evaluate / Unlock)",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactNumericPad(
    accent: Color,
    onDigit: (String) -> Unit,
    onClear: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("C", "0", "⌫")
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    Surface(
                        color = Color(0xFF131C31),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clickable {
                                when (key) {
                                    "C", "⌫" -> onClear()
                                    else -> onDigit(key)
                                }
                            }
                            .testTag("compact_pad_key_$key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = key,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> StateFlow<T>.collectAsStateWithLifecycleCompat(): androidx.compose.runtime.State<T> {
    val state = remember(this) { mutableStateOf(this.value) }
    LaunchedEffect(this) {
        this@collectAsStateWithLifecycleCompat.collect { state.value = it }
    }
    return state
}

// ============================================================================
// CATALOG CARDS & SETUP / PREVIEW MODAL FOR AUTH SETTINGS & CHOOSE AUTH SCREEN
// ============================================================================

@Composable
fun AdvancedLockTypeCard(
    lockType: AdvancedLockType,
    isActive: Boolean,
    secretHint: String,
    onConfigureAndActivate: () -> Unit,
    onQuickActivateDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(lockType.accentColorHex)
    val secondary = Color(lockType.secondaryColorHex)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onConfigureAndActivate() }
            .testTag("card_advanced_lock_${lockType.storageKey}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) Color(0xFF132042) else Color(0xFF0D1428)
        ),
        border = BorderStroke(
            width = if (isActive) 1.8.dp else 1.dp,
            color = if (isActive) accent else accent.copy(alpha = 0.38f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(accent, secondary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = lockType.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = lockType.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = lockType.hindiSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = accent
                        )
                    }
                }

                Surface(
                    color = if (isActive) Color(0xFF10B981).copy(alpha = 0.22f) else accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (isActive) Color(0xFF10B981) else accent.copy(alpha = 0.55f)
                    )
                ) {
                    Text(
                        text = if (isActive) "ACTIVE LOCK" else "NEW TYPE",
                        color = if (isActive) Color(0xFF34D399) else accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = lockType.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1)
            )

            Text(
                text = "Configured Secret: $secretHint",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFFFDF73)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onConfigureAndActivate,
                    border = BorderStroke(1.dp, accent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("btn_configure_${lockType.storageKey}")
                ) {
                    Text("Setup & Test", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onQuickActivateDefault,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) Color(0xFF10B981) else accent,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("btn_activate_${lockType.storageKey}")
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.Key,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isActive) "Active" else "Activate Lock",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * Full-screen interactive Setup & Live Test Modal for any of the 12 [AdvancedLockType]s.
 */
@Composable
fun AdvancedLockSetupAndPreviewDialog(
    lockType: AdvancedLockType,
    onDismiss: () -> Unit,
    onActivated: (AdvancedLockType) -> Unit
) {
    val context = LocalContext.current
    val (soundEngine, view) = rememberAppSoundPlayer()
    val advRepo = remember { AdvancedLockTypeRepository.getInstance(context) }
    val themeRepo = remember { com.example.data.ThemeRepository.getInstance(context) }

    var isSetupTab by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var playGoldenKeyCelebration by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF5050814))
                .testTag("dialog_advanced_lock_setup_preview")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lockType.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = lockType.hindiSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(lockType.accentColorHex)
                        )
                    }
                    IconButton(onClick = {
                        soundEngine.playClick(view)
                        onDismiss()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                // Mode Switcher: Live Test Unlock vs Custom Setup
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = !isSetupTab,
                        onClick = {
                            isSetupTab = false
                            statusBanner = null
                        },
                        label = { Text("Live Test Unlock", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = isSetupTab,
                        onClick = {
                            isSetupTab = true
                            statusBanner = null
                        },
                        label = { Text("Customize Secret", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (statusBanner != null) {
                    Surface(
                        color = Color(0xFF064E3B),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF34D399)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusBanner!!,
                            color = Color(0xFFA7F3D0),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                AdvancedLockInteractiveStage(
                    lockType = lockType,
                    isSetupMode = isSetupTab,
                    onAuthenticatedOrConfigured = { canonical, displayLabel ->
                        if (isSetupTab) {
                            advRepo.saveSecretForType(
                                type = lockType,
                                canonicalSecret = canonical,
                                customDisplayLabel = displayLabel,
                                activateNow = true
                            )
                            statusBanner = "Saved & Activated: ${displayLabel ?: canonical}"
                            isSetupTab = false
                            onActivated(lockType)
                        } else {
                            statusBanner = "Unlocked Successfully! Triggering Golden Key Unlock..."
                            playGoldenKeyCelebration = true
                        }
                    }
                )

                // Quick Activate button
                Button(
                    onClick = {
                        advRepo.setActiveAdvancedLockType(lockType, ensureMasterArmed = true)
                        onActivated(lockType)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD4AF37),
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_modal_activate_advanced_lock")
                ) {
                    Icon(imageVector = Icons.Default.Key, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Set as Active App Lock (${lockType.title.substringAfter(". ")})",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (playGoldenKeyCelebration) {
                GoldenKeyUnlockOverlay(
                    visible = true,
                    config = themeRepo.getGoldenKeyUnlockConfig().copy(enabled = true),
                    pinLength = 4,
                    appTitle = lockType.title,
                    isPreviewMode = true,
                    onAnimationFinished = { playGoldenKeyCelebration = false },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
