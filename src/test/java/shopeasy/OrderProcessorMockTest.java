package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderProcessorMockTest {

    @Mock
    private InventoryService inventoryService;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderProcessor orderProcessor;

    private ShoppingCart cart;
    private Product laptop;

    @BeforeEach
    void setUp() {
        laptop = new Product("L01", "Laptop", 1000.0, 5);
        cart = new ShoppingCart();
        cart.addItem(laptop, 1);
    }

    /** Happy path: inventory available, payment succeeds -> Order object returned. */
    @Test
    void process_happyPath_shouldReturnOrder() {
        when(inventoryService.isAvailable(laptop, 1)).thenReturn(true);
        when(paymentGateway.charge("user123", 1000.0)).thenReturn(true);

        Order result = orderProcessor.process("user123", cart);

        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(1000.0);
        verify(paymentGateway).charge("user123", 1000.0);
    }

    /** Inventory failure: isAvailable() returns false, no payment attempted. */
    @Test
    void process_inventoryUnavailable_shouldNotChargeAndReturnNull() {
        when(inventoryService.isAvailable(laptop, 1)).thenReturn(false);

        Order result = orderProcessor.process("user123", cart);

        assertThat(result).isNull();
        // Payment should never be called if inventory check fails
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }

    /** Payment failure: isAvailable() returns true, charge() returns false -> Order not created. */
    @Test
    void process_paymentFails_shouldReturnNull() {
        when(inventoryService.isAvailable(laptop, 1)).thenReturn(true);
        when(paymentGateway.charge("user123", 1000.0)).thenReturn(false);

        Order result = orderProcessor.process("user123", cart);

        assertThat(result).isNull();
    }

    /** Partial quantity: if requested quantity is not available in inventory. */
    @Test
    void process_partialQuantity_shouldReturnNull() {
        cart.clear();
        cart.addItem(laptop, 10); // Requesting 10
        
        // Mocking that 10 is not available
        when(inventoryService.isAvailable(laptop, 10)).thenReturn(false);

        Order result = orderProcessor.process("user123", cart);

        assertThat(result).isNull();
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }
}