package shopeasy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A mutable shopping cart that holds CartItems.
 */
public class ShoppingCart {

    private final List<CartItem> items = new ArrayList<>();

    public void addItem(Product product, int quantity) {
        // Pre-condition (Task 3)
        assert product != null : "Product cannot be null";
        assert quantity > 0 : "Quantity must be > 0";
        
        int initialItemCount = itemCount();

        for (CartItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                // Post-condition (Task 3)
                assert itemCount() >= initialItemCount : "Item count should not decrease";
                return;
            }
        }
        items.add(new CartItem(product, quantity));
        // Post-condition (Task 3)
        assert itemCount() >= initialItemCount : "Item count should not decrease";
    }

    public void removeItem(String productId) {
        items.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    public void updateQuantity(String productId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(quantity);
                return;
            }
        }
        throw new IllegalArgumentException("Product not found in cart: " + productId);
    }

    public double applyDiscount(double discountRate) {
        // Pre-condition (Task 3)
        assert discountRate >= 0 && discountRate <= 100 : "Discount rate must be between 0 and 100";
        
        double rawTotal = total();
        double discounted = rawTotal - (rawTotal * discountRate / 100);

        // Post-condition (Task 3)
        assert discountRate == 0 || discounted < rawTotal : "Discounted total must be less than raw total if rate > 0";
        
        // Invariant check
        assert total() >= 0 : "Total cannot be negative";
        
        return discounted;
    }

    public double total() {
        double sum = 0;
        for (CartItem item : items) {
            sum += item.subtotal();
        }
        return sum;
    }

    public int itemCount() {
        return items.size();
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void clear() {
        items.clear();
        assert total() == 0 : "Total must be 0 after clear";
    }

    @Override
    public String toString() {
        return String.format("ShoppingCart{items=%d, total=%.2f}", items.size(), total());
    }
}