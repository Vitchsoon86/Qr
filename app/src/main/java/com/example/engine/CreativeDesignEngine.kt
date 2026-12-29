package com.example.engine

import com.example.model.QrDesignSpec
import com.example.model.StudioInput

/**
 * Abstraction for the creative QR studio engine.
 * Backed by [LocalCreativeStudioEngine] (100% free, zero-cost, offline SVG/vector engine).
 * Firebase AI Logic can be plugged in here later only if the user chooses to enable it.
 */
interface CreativeDesignEngine {
    val isOfflineFreeEngine: Boolean
    suspend fun generateThreeProposals(input: StudioInput, seedOffset: Int = 0): List<QrDesignSpec>
}
