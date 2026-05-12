package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ContractTest {

    private ShoppingCart cart;
    private PriceCalculator calculator;
    private Product product;

    @BeforeEach
    void setUp() {
        cart       = new ShoppingCart();
        calculator = new PriceCalculator();
        product    = new Product("P001", "Widget", 10.0, 50);
    }

    // --- ShoppingCart.addItem Contracts ---

    @Test
    void addItem_validInputs_shouldSatisfyContracts() {
        assertThatCode(() -> cart.addItem(product, 1))
            .doesNotThrowAnyException();
    }

    @Test
    void addItem_nullProduct_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.addItem(null, 1))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Product cannot be null");
    }

    @Test
    void addItem_zeroOrNegativeQuantity_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.addItem(product, 0))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Quantity must be > 0");

        assertThatThrownBy(() -> cart.addItem(product, -1))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Quantity must be > 0");
    }

    // --- ShoppingCart.applyDiscount Contracts ---

    @Test
    void applyDiscount_validInputs_shouldSatisfyContracts() {
        cart.addItem(product, 2); // total = 20.0
        assertThatCode(() -> cart.applyDiscount(10.0))
            .doesNotThrowAnyException();
    }

    @Test
    void applyDiscount_invalidDiscountRate_shouldViolatePreCondition() {
        cart.addItem(product, 1);
        
        assertThatThrownBy(() -> cart.applyDiscount(-1.0))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Discount rate must be between 0 and 100");

        assertThatThrownBy(() -> cart.applyDiscount(101.0))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Discount rate must be between 0 and 100");
    }

    // --- PriceCalculator.calculate Contracts ---

    @Test
    void calculate_validInputs_shouldSatisfyContracts() {
        assertThatCode(() -> calculator.calculate(100.0, 10.0, 18.0))
            .doesNotThrowAnyException();
    }

    @Test
    void calculate_negativeBasePrice_shouldViolatePreCondition() {
        assertThatThrownBy(() -> calculator.calculate(-10.0, 10.0, 18.0))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Base price cannot be negative");
    }

    @Test
    void calculate_invalidDiscountRate_shouldViolatePreCondition() {
        assertThatThrownBy(() -> calculator.calculate(100.0, -5.0, 18.0))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Discount rate must be between 0 and 100");

        assertThatThrownBy(() -> calculator.calculate(100.0, 150.0, 18.0))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Discount rate must be between 0 and 100");
    }

    @Test
    void calculate_invalidTaxRate_shouldViolatePreCondition() {
        assertThatThrownBy(() -> calculator.calculate(100.0, 10.0, -1.0))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Tax rate must be between 0 and 100");

        assertThatThrownBy(() -> calculator.calculate(100.0, 10.0, 105.0))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("Tax rate must be between 0 and 100");
    }
}