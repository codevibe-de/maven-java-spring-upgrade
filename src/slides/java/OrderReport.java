/// Compact source file with an instance main method (final in Java 25): no class, no `static`,
/// no `String[] args`, `java.base` imported automatically, `IO` for console output.
///
/// Run directly from source: `java java/OrderReport.java`
void main() {
    var orders = List.of("Margherita", "Salami", "Funghi");
    IO.println("Bestellungen: " + orders.size());
    for (var pizza : orders) {
        IO.println("- " + pizza);
    }
}
