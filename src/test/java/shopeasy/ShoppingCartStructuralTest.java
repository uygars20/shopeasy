package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ShoppingCartStructuralTest {

    private ShoppingCart cart;
    private Product p1;
    private Product p2;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
        p1 = new Product("P001", "Laptop", 1000.0, 10);
        p2 = new Product("P002", "Mouse", 50.0, 50);
    }

    @Test
    void addItem_whenProductIsNew_shouldAddAsNewItem() {
        cart.addItem(p1, 1);
        
        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.total()).isEqualTo(1000.0);
    }

    @Test
    void addItem_whenProductAlreadyExists_shouldIncreaseQuantity() {
        cart.addItem(p1, 1);
        cart.addItem(p1, 2); // Same product
        
        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(3);
        assertThat(cart.total()).isEqualTo(3000.0);
    }

    @Test
    void removeItem_whenProductExists_shouldRemoveIt() {
        cart.addItem(p1, 1);
        cart.addItem(p2, 1);
        
        cart.removeItem("P001");
        
        assertThat(cart.itemCount()).isEqualTo(1);
        assertThat(cart.getItems().get(0).getProduct().getId()).isEqualTo("P002");
    }

    @Test
    void removeItem_whenProductDoesNotExist_shouldDoNothing() {
        cart.addItem(p1, 1);
        
        cart.removeItem("P999"); // Non-existent ID
        
        assertThat(cart.itemCount()).isEqualTo(1);
    }

    @Test
    void updateQuantity_withValidQuantityAndExistingProduct_shouldUpdate() {
        cart.addItem(p1, 1);
        
        cart.updateQuantity("P001", 5);
        
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
        assertThat(cart.total()).isEqualTo(5000.0);
    }

    @Test
    void updateQuantity_withZeroOrNegativeQuantity_shouldThrowException() {
        assertThatThrownBy(() -> cart.updateQuantity("P001", 0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Quantity must be > 0");
            
        assertThatThrownBy(() -> cart.updateQuantity("P001", -1))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Quantity must be > 0");
    }

    @Test
    void updateQuantity_whenProductNotFound_shouldThrowException() {
        cart.addItem(p1, 1);
        
        assertThatThrownBy(() -> cart.updateQuantity("P999", 2))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Product not found in cart");
    }

    @Test
    void applyDiscount_shouldCalculateCorrectly() {
        cart.addItem(p1, 1); // 1000.0
        cart.addItem(p2, 2); // 100.0
        // total = 1100.0
        
        double discounted = cart.applyDiscount(10.0); // 10% discount
        
        assertThat(discounted).isEqualTo(990.0);
        assertThat(cart.total()).isEqualTo(1100.0); // raw total should not change
    }

    @Test
    void clear_shouldRemoveAllItems() {
        cart.addItem(p1, 1);
        cart.addItem(p2, 1);
        
        cart.clear();
        
        assertThat(cart.itemCount()).isEqualTo(0);
        assertThat(cart.total()).isEqualTo(0.0);
    }

    @Test
    void toString_shouldReturnFormattedString() {
        cart.addItem(p1, 2); // 2000.0
        
        String result = cart.toString();
        
        String expected = String.format("ShoppingCart{items=1, total=%.2f}", 2000.0);
        assertThat(result).isEqualTo(expected);
    }
}