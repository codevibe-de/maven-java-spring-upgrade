package slides.patterns;

/// Primitive types in patterns, `instanceof` and `switch` (preview in Java 25, JEP 507).
///
/// Run: `java --enable-preview -cp target/classes slides.patterns.PrimitivePatterns`
public class PrimitivePatterns {

    static String describe(int httpStatus) {
        return switch (httpStatus) {
            case 200 -> "OK";
            case int status when status >= 500 -> "Serverfehler " + status;
            case int status when status >= 400 -> "Clientfehler " + status;
            case int status -> "Sonstiges " + status;
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(503));

        int pizzas = 300;
        if (pizzas instanceof byte b) {                     // matches only if no information is lost
            System.out.println("passt in ein byte: " + b);
        } else {
            System.out.println(pizzas + " passt nicht in ein byte");
        }
    }
}
