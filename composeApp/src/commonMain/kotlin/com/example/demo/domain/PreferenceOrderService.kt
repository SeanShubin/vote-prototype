package com.example.demo.domain

/**
 * Domain service for manipulating preference orders.
 * Handles the business logic of reordering candidate preferences,
 * including sliding candidates to new positions.
 */
class PreferenceOrderService {

    /**
     * Updates a preference order by placing a candidate at a specific position.
     * If the candidate already exists at a different position, performs a slide
     * operation to move it while shifting other candidates.
     *
     * @param currentOrder The current preference order (list of candidate indices)
     * @param targetPosition The position where the candidate should be placed
     * @param candidateIndex The candidate index to place (-1 for empty)
     * @return Updated preference order with the candidate placed at target position
     */
    fun updatePreference(
        currentOrder: List<Int>,
        targetPosition: Int,
        candidateIndex: Int
    ): List<Int> {
        // Validate target position
        if (targetPosition !in currentOrder.indices) {
            return currentOrder
        }

        // Find if this candidate already exists elsewhere in the order
        val existingPosition = currentOrder.indexOf(candidateIndex)

        // If candidate exists elsewhere and we're trying to place it at a different position
        if (existingPosition != -1 && existingPosition != targetPosition && candidateIndex >= 0) {
            return slideCandidate(currentOrder, existingPosition, targetPosition, candidateIndex)
        }

        // Normal update - no duplicate or same position
        return currentOrder.toMutableList().apply {
            set(targetPosition, candidateIndex)
        }
    }

    /**
     * Slides a candidate from one position to another, shifting other candidates
     * to fill the gap.
     *
     * @param order The current preference order
     * @param fromPosition The current position of the candidate
     * @param toPosition The target position for the candidate
     * @param candidateIndex The candidate being moved
     * @return Updated preference order with the candidate slid to new position
     */
    private fun slideCandidate(
        order: List<Int>,
        fromPosition: Int,
        toPosition: Int,
        candidateIndex: Int
    ): List<Int> {
        val mutableOrder = order.toMutableList()

        if (fromPosition < toPosition) {
            // Moving candidate from left to right
            // Shift everything between fromPosition and toPosition to the left
            for (i in fromPosition until toPosition) {
                mutableOrder[i] = mutableOrder[i + 1]
            }
            mutableOrder[toPosition] = candidateIndex
        } else {
            // Moving candidate from right to left (fromPosition > toPosition)
            // Shift everything between toPosition and fromPosition to the right
            for (i in fromPosition downTo toPosition + 1) {
                mutableOrder[i] = mutableOrder[i - 1]
            }
            mutableOrder[toPosition] = candidateIndex
        }

        return mutableOrder
    }
}
