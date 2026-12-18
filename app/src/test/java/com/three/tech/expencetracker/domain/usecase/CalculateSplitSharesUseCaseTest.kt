package com.three.tech.expencetracker.domain.usecase

import com.three.tech.expencetracker.domain.model.SplitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateSplitSharesUseCaseTest {

    private val useCase = CalculateSplitSharesUseCase()

    @Test
    fun `equal split handles indivisible cents without drift`() {
        val result = useCase.calculate(
            totalAmount = 100.0,
            splitType = SplitType.EQUAL,
            participantInputs = mapOf(1L to 1.0, 2L to 1.0, 3L to 1.0)
        )
        assertTrue(result is SplitCalculationResult.Success)
        val shares = (result as SplitCalculationResult.Success).shares
        assertEquals(33.34, shares[0].amountOwed, 0.001)
        assertEquals(33.33, shares[1].amountOwed, 0.001)
        assertEquals(33.33, shares[2].amountOwed, 0.001)
        assertEquals(100.0, shares.sumOf { it.amountOwed }, 0.001)
    }

    @Test
    fun `percentage split validates 100 percent sum`() {
        val invalid = useCase.calculate(
            totalAmount = 200.0,
            splitType = SplitType.PERCENTAGE,
            participantInputs = mapOf(1L to 40.0, 2L to 40.0)
        )
        assertTrue(invalid is SplitCalculationResult.Error)

        val valid = useCase.calculate(
            totalAmount = 200.0,
            splitType = SplitType.PERCENTAGE,
            participantInputs = mapOf(1L to 75.0, 2L to 25.0)
        )
        assertTrue(valid is SplitCalculationResult.Success)
        val shares = (valid as SplitCalculationResult.Success).shares
        assertEquals(150.0, shares[0].amountOwed, 0.001)
        assertEquals(50.0, shares[1].amountOwed, 0.001)
    }

    @Test
    fun `shares split distributes proportionally by weights`() {
        val result = useCase.calculate(
            totalAmount = 120.0,
            splitType = SplitType.SHARES,
            participantInputs = mapOf(1L to 2.0, 2L to 1.0)
        )
        assertTrue(result is SplitCalculationResult.Success)
        val shares = (result as SplitCalculationResult.Success).shares
        assertEquals(80.0, shares[0].amountOwed, 0.001)
        assertEquals(40.0, shares[1].amountOwed, 0.001)
    }
}
