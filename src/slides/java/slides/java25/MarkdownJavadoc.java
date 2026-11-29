package slides.java25;

import java.math.BigDecimal;

/// Javadoc in Markdown (final in Java 23): `///` instead of `/** ... */`, Markdown instead of HTML.
///
/// Before Java 23:
/// ```
/// /**
///  * Computes the <b>total price</b> of an order.
///  * <ul>
///  *   <li>prices in {@code BigDecimal}</li>
///  * </ul>
///  */
/// ```
public final class MarkdownJavadoc {

    private MarkdownJavadoc() {
    }

    /// Computes the **total price** of an order.
    ///
    /// - prices in `BigDecimal`, never `double`
    /// - the delivery fee is added once, see [#DELIVERY_FEE]
    ///
    /// @param goodsTotal the sum of all items
    /// @return goods total plus delivery fee
    public static BigDecimal totalPrice(BigDecimal goodsTotal) {
        return goodsTotal.add(DELIVERY_FEE);
    }

    /// Flat delivery fee in EUR.
    public static final BigDecimal DELIVERY_FEE = new BigDecimal("2.50");
}
