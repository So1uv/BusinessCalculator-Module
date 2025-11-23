package com.calculator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class InvestmentCalculationsTest {

    private InvestmentCalculations calculator;

    @BeforeEach
    void setUp() {
        calculator = new InvestmentCalculations();
    }

    @Test
    void testCompoundInterestBasicCalculation() {
        double result = calculator.calculateCompoundInterest(10000, 5, 10, 1, 0);
        double expected = 10000 * Math.pow(1.05, 10);
        assertEquals(expected, result, 0.01, "Basic compound interest calculation failed");
    }

    @Test
    void testCompoundInterestWithMonthlyContributions() {
        double result = calculator.calculateCompoundInterest(5000, 7, 5, 12, 200);
        assertTrue(result > 5000, "Final value should be greater than principal");
        assertTrue(result > 5000 + (200 * 12 * 5), "Final value should include interest earnings");
    }

    @Test
    void testNegativeValuesThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.calculateCompoundInterest(-1000, 5, 10, 12, 0);
        }, "Negative principal should throw IllegalArgumentException");

        assertThrows(IllegalArgumentException.class, () -> {
            calculator.calculateCompoundInterest(1000, -5, 10, 12, 0);
        }, "Negative rate should throw IllegalArgumentException");
    }

    @Test
    void testDivisionByZeroInROI() {
        assertThrows(ArithmeticException.class, () -> {
            calculator.calculateROI(1000, 0);
        }, "Division by zero in ROI should throw ArithmeticException");
    }

    @Test
    void testSimpleInterestCalculation() {
        double result = calculator.calculateSimpleInterest(1000, 10, 5);
        double expected = 1000 * (1 + 0.1 * 5);
        assertEquals(expected, result, 0.01, "Simple interest calculation failed");
    }
}
