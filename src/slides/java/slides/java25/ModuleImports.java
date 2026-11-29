package slides.java25;

import module java.base;   // Java 25: every package exported by java.base, e.g. java.util, java.time, java.nio.file

/// Module import declarations (final in Java 25).
///
/// Run: `java -cp target/classes slides.java25.ModuleImports`
public class ModuleImports {

    public static void main(String[] args) {
        List<String> pizzas = List.of("Margherita", "Salami", "Funghi");
        Map<Integer, List<String>> byLength = pizzas.stream()
                .collect(Collectors.groupingBy(String::length));
        Path report = Path.of("reports", LocalDate.of(2026, 12, 1) + ".csv");
        System.out.println(byLength + " -> " + report);
    }
}
