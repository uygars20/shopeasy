package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

class PriceCalculatorSpecTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    // Covers valid partitions and on-point boundaries (0, 100, max limits)
    @ParameterizedTest(name = "Valid: base={0}, disc={1}%, tax={2}% => expected={3}")
    @CsvSource({
        "100.0, 10.0, 20.0, 108.0",
        "0.0, 20.0, 10.0, 0.0",
        "100.0, 0.0, 10.0, 110.0",
        "100.0, 10.0, 0.0, 90.0",
        "100.0, 100.0, 10.0, 0.0",
        "100.0, 10.0, 100.0, 180.0",
        "1000000.0, 50.0, 20.0, 600000.0"
    })
    void validInputsShouldCalculateCorrectly(double base, double disc, double tax, double expected) {
        assertThat(calculator.calculate(base, disc, tax))
            .isCloseTo(expected, within(0.001));
    }

    // Covers exceptional inputs and off-point boundaries (<0 or >100)
    @ParameterizedTest(name = "Invalid: base={0}, disc={1}%, tax={2}% should fail")
    @CsvSource({
        "-1.0, 10.0, 10.0",
        "100.0, -1.0, 10.0",
        "100.0, 101.0, 10.0",
        "100.0, 10.0, -1.0",
        "100.0, 10.0, 101.0"
    })
    void invalidInputsShouldThrowException(double base, double disc, double tax) {
        assertThatThrownBy(() -> calculator.calculate(base, disc, tax))
            .isInstanceOf(AssertionError.class);
    }
}