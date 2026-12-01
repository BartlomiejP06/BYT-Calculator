package calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {

    private static final double DELTA = 1e-9;

    private Calculator calculator;

    // A fresh Calculator for every test, so the tests do not depend on each other
    @BeforeEach
    void setUp() {
        calculator = new Calculator();
    }

    // add

    // Adding two positive numbers
    @Test
    void addReturnsSumOfTwoPositiveNumbers() {
        assertEquals(5.0, calculator.add(2.0, 3.0), DELTA);
    }

    // Negative numbers and zero, catches a wrong operator or sign handling
    @ParameterizedTest(name = "{0} + {1} = {2}")
    @CsvSource({
            "-2, -3, -5",
            "-2, 5, 3",
            "2, -5, -3",
            "7, 0, 7",
            "0, 7, 7",
            "0, 0, 0",
            "5, -5, 0"
    })
    void addHandlesNegativesAndZero(double a, double b, double expected) {
        assertEquals(expected, calculator.add(a, b), DELTA);
    }

    // Decimal numbers, 0.1 + 0.2 is only equal to 0.3 with a delta
    @Test
    void addHandlesDecimals() {
        assertAll(
                () -> assertEquals(0.3, calculator.add(0.1, 0.2), DELTA),
                () -> assertEquals(4.0, calculator.add(1.5, 2.5), DELTA),
                () -> assertEquals(-0.75, calculator.add(-0.5, -0.25), DELTA)
        );
    }

    // Addition is commutative, a swapped or ignored argument would show up
    @Test
    void addIsCommutative() {
        assertEquals(calculator.add(3.5, -8), calculator.add(-8, 3.5), DELTA);
    }

    // subtract

    // Subtraction is not commutative, catches the bug b - a instead of a - b
    @ParameterizedTest(name = "{0} - {1} = {2}")
    @CsvSource({
            "5, 3, 2",
            "3, 5, -2",
            "10, 1, 9"
    })
    void subtractUsesCorrectArgumentOrder(double a, double b, double expected) {
        assertEquals(expected, calculator.subtract(a, b), DELTA);
    }

    // Negative numbers, zero and equal numbers, catches sign errors
    @ParameterizedTest(name = "{0} - {1} = {2}")
    @CsvSource({
            "-3, -5, 2",
            "-3, 5, -8",
            "3, -5, 8",
            "0, 4, -4",
            "4, 0, 4",
            "6, 6, 0"
    })
    void subtractHandlesNegativesAndZero(double a, double b, double expected) {
        assertEquals(expected, calculator.subtract(a, b), DELTA);
    }

    // Decimal numbers, catches truncation to integers
    @Test
    void subtractHandlesDecimals() {
        assertAll(
                () -> assertEquals(2.0, calculator.subtract(2.5, 0.5), DELTA),
                () -> assertEquals(0.1, calculator.subtract(0.3, 0.2), DELTA)
        );
    }

    // multiply

    // Multiplying two positive numbers, 3 * 4 = 12 differs from 3 + 4, so a wrong operator is caught
    @Test
    void multiplyReturnsProductOfTwoPositiveNumbers() {
        assertEquals(12.0, calculator.multiply(3, 4), DELTA);
    }

    // The product is negative only if exactly one factor is negative
    @ParameterizedTest(name = "{0} * {1} = {2}")
    @CsvSource({
            "-3, 4, -12",
            "3, -4, -12",
            "-3, -4, 12"
    })
    void multiplyFollowsSignRules(double a, double b, double expected) {
        assertEquals(expected, calculator.multiply(a, b), DELTA);
    }

    // Zero gives zero on either side and 1 is the neutral element, catches special-case bugs
    @ParameterizedTest(name = "{0} * {1} = {2}")
    @CsvSource({
            "5, 0, 0",
            "0, 5, 0",
            "-5, 0, 0",
            "0, 0, 0",
            "1, 9, 9",
            "9, 1, 9"
    })
    void multiplyHandlesZeroAndOne(double a, double b, double expected) {
        assertEquals(expected, calculator.multiply(a, b), DELTA);
    }

    // Decimal numbers, 0.5 * 0.5 = 0.25 would be 0 with integer arithmetic
    @ParameterizedTest(name = "{0} * {1} = {2}")
    @CsvSource({
            "2.5, 4, 10",
            "0.5, 0.5, 0.25",
            "-1.5, 2, -3"
    })
    void multiplyHandlesDecimals(double a, double b, double expected) {
        assertEquals(expected, calculator.multiply(a, b), DELTA);
    }

    // divide

    // Exact and non-exact results, 7 / 2 = 3.5 catches integer division
    @ParameterizedTest(name = "{0} / {1} = {2}")
    @CsvSource({
            "10, 2, 5",
            "7, 2, 3.5",
            "1, 3, 0.3333333333333333",
            "1, 8, 0.125"
    })
    void divideReturnsQuotient(double a, double b, double expected) {
        assertEquals(expected, calculator.divide(a, b), DELTA);
    }

    // a / b is not b / a, catches a swapped numerator and denominator
    @Test
    void divideUsesCorrectArgumentOrder() {
        assertAll(
                () -> assertEquals(4.0, calculator.divide(8, 2), DELTA),
                () -> assertEquals(0.25, calculator.divide(2, 8), DELTA)
        );
    }

    // Signs and a decimal divisor, the quotient is negative only if exactly one operand is negative
    @ParameterizedTest(name = "{0} / {1} = {2}")
    @CsvSource({
            "-9, 3, -3",
            "9, -3, -3",
            "-9, -3, 3",
            "1, 0.5, 2",
            "-1, 0.25, -4"
    })
    void divideHandlesSignsAndDecimalDivisor(double a, double b, double expected) {
        assertEquals(expected, calculator.divide(a, b), DELTA);
    }

    // Zero divided by a non-zero number is valid and must not throw
    @ParameterizedTest(name = "0 / {0} = 0")
    @ValueSource(doubles = {5, -5, 0.001})
    void divideZeroByNonZeroIsZero(double b) {
        assertEquals(0.0, calculator.divide(0, b), DELTA);
    }

    // Division by zero is undefined, the spec requires IllegalArgumentException
    @ParameterizedTest(name = "{0} / 0 throws")
    @ValueSource(doubles = {5, -5, 1e-9, 1e9})
    void divideByZeroThrowsIllegalArgumentException(double a) {
        assertThrows(IllegalArgumentException.class, () -> calculator.divide(a, 0));
    }

    // 0 / 0 is not a number, it must also throw IllegalArgumentException
    @Test
    void divideZeroByZeroThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.divide(0, 0));
    }

    // Negative zero is still zero, dividing by -0.0 must throw as well
    @Test
    void divideByNegativeZeroThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.divide(1, -0.0));
    }

    // power

    // Positive exponents, catches multiplication instead of power (2 * 3 = 6, not 8)
    @ParameterizedTest(name = "{0} ^ {1} = {2}")
    @CsvSource({
            "2, 3, 8",
            "2, 10, 1024",
            "3, 2, 9",
            "1.5, 2, 2.25",
            "10, 5, 100000"
    })
    void powerWithPositiveExponent(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // 2^3 = 8 but 3^2 = 9, catches swapped base and exponent
    @Test
    void powerUsesBaseAndExponentInCorrectOrder() {
        assertAll(
                () -> assertEquals(8.0, calculator.power(2, 3), DELTA),
                () -> assertEquals(9.0, calculator.power(3, 2), DELTA)
        );
    }

    // Any non-zero number to the power 0 is 1
    @ParameterizedTest(name = "{0} ^ 0 = 1")
    @ValueSource(doubles = {5, -3, 0.5, 1000})
    void powerWithExponentZeroIsOne(double base) {
        assertEquals(1.0, calculator.power(base, 0), DELTA);
    }

    // Exponent 1 returns the base itself
    @ParameterizedTest(name = "{0} ^ 1 = {0}")
    @ValueSource(doubles = {5, -3, 0.5})
    void powerWithExponentOneIsBase(double base) {
        assertEquals(base, calculator.power(base, 1), DELTA);
    }

    // A negative base gives a negative result for an odd exponent and a positive one for an even exponent
    @ParameterizedTest(name = "{0} ^ {1} = {2}")
    @CsvSource({
            "-2, 3, -8",
            "-2, 2, 4",
            "-1, 7, -1",
            "-1, 8, 1"
    })
    void powerOfNegativeBaseDependsOnParityOfExponent(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // Base 0 and base 1 are special cases: 0^n = 0 and 1^n = 1 for n > 0
    @ParameterizedTest(name = "{0} ^ {1} = {2}")
    @CsvSource({
            "0, 5, 0",
            "0, 1, 0",
            "1, 100, 1"
    })
    void powerOfZeroAndOne(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // Negative exponents, x^(-n) = 1 / x^n, a simple loop would wrongly return 1
    @ParameterizedTest(name = "{0} ^ {1} = {2}")
    @CsvSource({
            "2, -2, 0.25",
            "10, -1, 0.1",
            "-2, -1, -0.5",
            "-2, -2, 0.25",
            "0.5, -2, 4"
    })
    void powerWithNegativeExponent(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // 0 to a negative power is 1 / 0, which is undefined, the spec requires IllegalArgumentException
    @ParameterizedTest(name = "0 ^ {0} throws")
    @ValueSource(ints = {-1, -2, -10})
    void powerOfZeroToNegativeExponentThrowsIllegalArgumentException(int exponent) {
        assertThrows(IllegalArgumentException.class, () -> calculator.power(0, exponent));
    }

    // sqrt

    // Perfect squares, zero and one
    @ParameterizedTest(name = "sqrt({0}) = {1}")
    @CsvSource({
            "16, 4",
            "9, 3",
            "1, 1",
            "0, 0",
            "144, 12"
    })
    void sqrtOfPerfectSquares(double x, double expected) {
        assertEquals(expected, calculator.sqrt(x), DELTA);
    }

    // Non-perfect squares and numbers between 0 and 1, catches integer arithmetic
    @ParameterizedTest(name = "sqrt({0}) = {1}")
    @CsvSource({
            "2, 1.4142135623730951",
            "0.25, 0.5",
            "0.01, 0.1",
            "10, 3.1622776601683795"
    })
    void sqrtOfNonPerfectSquaresAndFractions(double x, double expected) {
        assertEquals(expected, calculator.sqrt(x), DELTA);
    }

    // The square root of a negative number is not real, the spec requires IllegalArgumentException
    @ParameterizedTest(name = "sqrt({0}) throws")
    @ValueSource(doubles = {-4, -1, -0.25, -1e-9, -1000})
    void sqrtOfNegativeNumberThrowsIllegalArgumentException(double x) {
        assertThrows(IllegalArgumentException.class, () -> calculator.sqrt(x));
    }

    // factorial

    // 0! and 1! are both 1, a common off-by-one place
    @ParameterizedTest(name = "{0}! = 1")
    @ValueSource(ints = {0, 1})
    void factorialOfZeroAndOneIsOne(int n) {
        assertEquals(1L, calculator.factorial(n));
    }

    // Typical values, starting from 2 where the loop first multiplies
    @ParameterizedTest(name = "{0}! = {1}")
    @CsvSource({
            "2, 2",
            "3, 6",
            "4, 24",
            "5, 120",
            "10, 3628800",
            "15, 1307674368000"
    })
    void factorialOfTypicalValues(int n, long expected) {
        assertEquals(expected, calculator.factorial(n));
    }

    // 20! is the largest factorial that fits in a long, tests the boundary of the valid range
    @Test
    void factorialOfTwentyIsLargestValueThatFitsInLong() {
        assertEquals(2432902008176640000L, calculator.factorial(20));
    }

    // 21! does not fit in a long, the spec requires ArithmeticException instead of a wrapped-around number
    @ParameterizedTest(name = "{0}! throws ArithmeticException")
    @ValueSource(ints = {21, 22, 25, 50, 100, 1000})
    void factorialTooLargeThrowsArithmeticException(int n) {
        assertThrows(ArithmeticException.class, () -> calculator.factorial(n));
    }

    // The factorial of a negative number is undefined, the spec requires IllegalArgumentException
    @ParameterizedTest(name = "{0}! throws IllegalArgumentException")
    @ValueSource(ints = {-1, -2, -20, Integer.MIN_VALUE})
    void factorialOfNegativeNumberThrowsIllegalArgumentException(int n) {
        assertThrows(IllegalArgumentException.class, () -> calculator.factorial(n));
    }
}
