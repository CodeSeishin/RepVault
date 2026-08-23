package com.shadowhokageforge.repvault.session

import com.shadowhokageforge.repvault.core.time.SystemTimeSource
import com.shadowhokageforge.repvault.core.time.TimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RestTimerPhase {
    data object Idle : RestTimerPhase
    data class Running(val remainingSeconds: Int) : RestTimerPhase
    /** One tick at zero, consumed by [RestTimerStore.acknowledgeExpired] once the ring/vibrate fires. */
    data object Expired : RestTimerPhase
}

/**
 * Background-capable rest timer state (plan §3). Holds only the target end timestamp internally
 * and derives [phase] from a 1s tick - never accumulates - mirroring [ActiveWorkoutStore]'s
 * elapsed-time pattern so it reads correctly across backgrounding. A single [phase] StateFlow
 * (rather than separate remaining/expired flows) keeps start/expire/skip transitions atomic and
 * race-free for the one collector that matters: [com.shadowhokageforge.repvault.service.RestTimerService].
 * No Android dependencies here - the service is what turns [phase] into a notification/sound.
 */
class RestTimerStore(
    private val scope: CoroutineScope,
    private val timeSource: TimeSource = SystemTimeSource,
) {
    private val _phase = MutableStateFlow<RestTimerPhase>(RestTimerPhase.Idle)
    val phase: StateFlow<RestTimerPhase> = _phase.asStateFlow()

    private var endsAtEpochMillis: Long? = null

    init {
        scope.launch {
            while (true) {
                delay(1000)
                tick()
            }
        }
    }

    fun start(durationSeconds: Int) {
        if (durationSeconds <= 0) return
        endsAtEpochMillis = timeSource.nowEpochMillis() + durationSeconds * 1000L
        tick()
    }

    fun skip() {
        endsAtEpochMillis = null
        _phase.value = RestTimerPhase.Idle
    }

    /** Called once the service has rung/vibrated for an [RestTimerPhase.Expired] tick. */
    fun acknowledgeExpired() {
        if (_phase.value == RestTimerPhase.Expired) _phase.value = RestTimerPhase.Idle
    }

    private fun tick() {
        val endsAt = endsAtEpochMillis ?: return
        val remainingMs = endsAt - timeSource.nowEpochMillis()
        if (remainingMs <= 0) {
            endsAtEpochMillis = null
            _phase.value = RestTimerPhase.Expired
        } else {
            _phase.value = RestTimerPhase.Running(((remainingMs + 999) / 1000).toInt())
        }
    }
}
