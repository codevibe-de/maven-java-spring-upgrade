# Übung zu Kapitel „210 Daten modellieren“: Record Patterns und `when`-Guards

Ausgangsstand ist dieser Branch, `214_record-patterns_exercise`: der Stand nach Commit 213, die drei Preisregeln sind Records. Die Lösung liegt in `214_record-patterns_solution`.

Seit Commit 213 sind `PercentageDiscount`, `FixedAmountDiscount` und `FreeDelivery` Records. Die beiden `switch` im Paket `pizza.pricing` (Modul `pizza-app`) binden aber noch die ganze Regel und holen den Wert danach über den Accessor, z. B. `percentage.percent()`.

Testen nach jedem Schritt:

```bash
./mvnw -q -pl pizza-app -am test -Dtest='PriceCalculatorTest,PriceRuleDescriberTest' -Dsurefire.failIfNoSpecifiedTests=false
```

## a) Record Patterns

➡️ Öffnen Sie `PriceRuleDescriber.describe` und ersetzen Sie die Typ-Patterns durch Record Patterns, die die Regel direkt im `case` zerlegen, z. B. `case PercentageDiscount(BigDecimal percent) -> …`.

➡️ Probieren Sie `var` statt `BigDecimal` im Pattern. Was ist lesbarer?

## b) `when`-Guards

➡️ Der Zweig für `FreeDelivery` in `describe` entscheidet mit `if` und zwei `yield`. Ziehen Sie die Bedingung als `when`-Guard in einen eigenen `case` und fangen Sie den Rest mit einem zweiten `case FreeDelivery(…)` ab.

➡️ Vertauschen Sie die beiden `FreeDelivery`-Zweige. Was meldet der Compiler, und warum?

➡️ Dasselbe in `PriceCalculator.calculateTotal`: Record Patterns für alle drei Regeln, der Mindestbestellwert von `FreeDelivery` als `when`-Guard.

## c) Review wie bei einem Merge Request

➡️ Vergleichen Sie Ihren Stand mit `214_record-patterns_solution` (IntelliJ: „Git“ → „Compare with Branch…“).

- Brauchen die `switch` einen `default`? Warum nicht?
- Welche Variable wird gebunden, aber nicht gebraucht? Wie schreibt man das ab Java 22?
- Was passiert, wenn morgen eine vierte Preisregel dazukommt?
