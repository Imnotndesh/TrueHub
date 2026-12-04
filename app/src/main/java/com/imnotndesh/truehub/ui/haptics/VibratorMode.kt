package com.imnotndesh.truehub.ui.haptics

enum class Polarity { POSITIVE, NEGATIVE, NEUTRAL }

enum class Severity { SUBTLE, NORMAL, STRONG }

data class Profile(val polarity: Polarity, val severity: Severity)

data class HapticPulse(val onMs: Long, val amplitude: Int, val gapMs: Long = 0L)

data class WaveformSpec(val timings: LongArray, val amplitudes: IntArray, val repeat: Int = -1) {
    override fun equals(other: Any?): Boolean =
        other is WaveformSpec &&
            timings.contentEquals(other.timings) &&
            amplitudes.contentEquals(other.amplitudes) &&
            repeat == other.repeat

    override fun hashCode(): Int {
        var result = timings.contentHashCode()
        result = 31 * result + amplitudes.contentHashCode()
        result = 31 * result + repeat
        return result
    }
}

enum class VibratorMode(
    val pulses: List<HapticPulse>,
    val repeatFrom: Int = -1,
    val profile: Profile
) {
    SUCCESS_TICK(
        pulses = listOf(
            HapticPulse(onMs = 40, amplitude = 200, gapMs = 20),
            HapticPulse(onMs = 30, amplitude = 95, gapMs = 20),
            HapticPulse(onMs = 55, amplitude = 255, gapMs = 0)
        ),
        profile = Profile(Polarity.POSITIVE, Severity.NORMAL)
    ),

    ERROR_ALERT(
        pulses = listOf(
            HapticPulse(onMs = 55, amplitude = 220, gapMs = 80),
            HapticPulse(onMs = 55, amplitude = 220, gapMs = 80),
            HapticPulse(onMs = 55, amplitude = 220, gapMs = 0)
        ),
        profile = Profile(Polarity.NEGATIVE, Severity.STRONG)
    ),

    WARNING_SOFT(
        pulses = listOf(
            HapticPulse(onMs = 25, amplitude = 60, gapMs = 20),
            HapticPulse(onMs = 35, amplitude = 110, gapMs = 20),
            HapticPulse(onMs = 40, amplitude = 170, gapMs = 20),
            HapticPulse(onMs = 40, amplitude = 130, gapMs = 20),
            HapticPulse(onMs = 30, amplitude = 80, gapMs = 0)
        ),
        profile = Profile(Polarity.NEGATIVE, Severity.NORMAL)
    ),

    PROGRESS_HEARTBEAT(
        pulses = listOf(
            HapticPulse(onMs = 28, amplitude = 70, gapMs = 1800)
        ),
        repeatFrom = 0,
        profile = Profile(Polarity.NEUTRAL, Severity.SUBTLE)
    ),

    CONFIRM_TAP(
        pulses = listOf(
            HapticPulse(onMs = 15, amplitude = 160, gapMs = 0)
        ),
        profile = Profile(Polarity.NEUTRAL, Severity.SUBTLE)
    ),

    NAVIGATION_POP(
        pulses = listOf(
            HapticPulse(onMs = 20, amplitude = 110, gapMs = 0)
        ),
        profile = Profile(Polarity.NEUTRAL, Severity.SUBTLE)
    );

    val isRepeating: Boolean get() = repeatFrom >= 0
}

fun VibratorMode.toWaveformSpec(): WaveformSpec = buildWaveform(pulses, repeatFrom)

fun buildWaveform(pulses: List<HapticPulse>, repeatFrom: Int = -1): WaveformSpec {
    require(pulses.isNotEmpty()) { "pulses must not be empty" }
    val timings = java.util.ArrayList<Long>(2 + 2 * pulses.size)
    val amplitudes = java.util.ArrayList<Int>(2 + 2 * pulses.size)
    timings.add(0L); amplitudes.add(0)
    for (pulse in pulses) {
        require(pulse.onMs > 0) { "onMs must be > 0" }
        require(pulse.amplitude in 0..255) { "amplitude must be within 0..255" }
        timings.add(pulse.onMs); amplitudes.add(pulse.amplitude)
        timings.add(pulse.gapMs); amplitudes.add(0)
    }
    return WaveformSpec(timings.toLongArray(), amplitudes.toIntArray(), repeatFrom)
}
