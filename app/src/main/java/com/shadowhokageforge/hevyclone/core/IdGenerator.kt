package com.shadowhokageforge.hevyclone.core

import java.util.UUID

object IdGenerator {
    fun newItemKey(): String = "i" + UUID.randomUUID().toString().replace("-", "").take(10)
    fun newRoutineId(): String = "r" + UUID.randomUUID().toString().replace("-", "").take(10)
    fun newWorkoutId(): String = "w" + UUID.randomUUID().toString().replace("-", "").take(10)
}
