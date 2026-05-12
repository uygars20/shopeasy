package shopeasy;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class ShopEasyPropertyTest {

    private final PriceCalculator calculator = new PriceCalculator();

    /**
     * Property: Monotonicity
     * Mantık: Sabit fiyat ve vergi oranında, indirim oranı arttıkça final fiyat asla artmamalıdır.
     * Yakalayabileceği Buglar: İndirim hesaplama formülündeki mantık hataları.
     */
    @Property
    void increasingDiscountNeverIncreasesPrice(
        @ForAll @Positive double basePrice,
        @ForAll @DoubleRange(min = 0, max = 90) double lowDiscount,
        @ForAll @DoubleRange(min = 91, max = 100) double highDiscount,
        @ForAll @DoubleRange(min = 0, max = 100) double tax
    ) {
        double priceWithLowDisc = calculator.calculate(basePrice, lowDiscount, tax);
        double priceWithHighDisc = calculator.calculate(basePrice, highDiscount, tax);

        assertThat(priceWithHighDisc).isLessThanOrEqualTo(priceWithLowDisc);
    }

    /**
     * Property: Boundedness
     * Mantık: Final fiyat her zaman 0'dan büyük veya eşit olmalı ve (basePrice * max olası vergi) değerini aşmamalıdır.
     * Yakalayabileceği Buglar: Taşma (overflow) hataları veya negatif fiyat döndüren mantık hataları.
     */
    @Property
    void finalPriceIsAlwaysWithinLogicalBounds(
        @ForAll @DoubleRange(min = 0, max = 10000) double basePrice,
        @ForAll @DoubleRange(min = 0, max = 100) double discount,
        @ForAll @DoubleRange(min = 0, max = 100) double tax
    ) {
        double result = calculator.calculate(basePrice, discount, tax);
        
        assertThat(result).isGreaterThanOrEqualTo(0);
        assertThat(result).isLessThanOrEqualTo(basePrice * 2.0); // Vergi max %100 olduğu için
    }

    /**
     * Property: Cart Commutativity (Custom @Provide Kullanımı)
     * Mantık: Sepete önce A ürününü sonra B ürününü eklemekle, önce B'yi sonra A'yı eklemek toplamı değiştirmemeli.
     * Yakalayabileceği Buglar: Sepet toplama mantığındaki veya state (durum) yönetimindeki hatalar.
     */
    @Property
    void addingItemsIsCommutative(@ForAll("products") List<Product> products) {
        ShoppingCart cart1 = new ShoppingCart();
        ShoppingCart cart2 = new ShoppingCart();

        // Cart 1: A sonra B
        cart1.addItem(products.get(0), 1);
        cart1.addItem(products.get(1), 1);

        // Cart 2: B sonra A
        cart2.addItem(products.get(1), 1);
        cart2.addItem(products.get(0), 1);

        assertThat(cart1.total()).isEqualTo(cart2.total());
    }

    @Provide
    Arbitrary<List<Product>> products() {
        Arbitrary<String> ids = Arbitraries.strings().alpha().ofLength(5);
        Arbitrary<Double> prices = Arbitraries.doubles().between(1.0, 1000.0);
        
        Arbitrary<Product> productArb = Combinators.combine(ids, prices).as(
            (id, price) -> new Product(id, "TestProduct", price, 100)
        );
        
        return productArb.list().ofSize(2);
    }
}