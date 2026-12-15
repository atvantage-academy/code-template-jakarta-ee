import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/**
 * Generates a CSV file as the legacy system exports it -
 * test data for the import. A single file: Java runs it
 * from source, without a build.
 * <pre>
 * java tools/LegacyCsvGenerator.java
 * java tools/LegacyCsvGenerator.java --rows 5000 --seed 7
 * </pre>
 * Options: --rows (default 1000), --seed (default 42) and
 * --out (default target/legacy-tickets.csv). The same seed
 * gives the same tickets; due dates count from today.
 * <p>
 * About 2 % of the lines are broken on purpose, as in real
 * life: no title, an unknown status, an impossible date, a
 * semicolon in the description.
 */
public class LegacyCsvGenerator {

  static final String HEADER =
      "TICKET_NR;BETREFF;BESCHREIBUNG;STATUS;PRIO;FAELLIG_AM";
  static final DateTimeFormatter DATE =
      DateTimeFormatter.ofPattern("dd.MM.yyyy");

  static final List<String> THINGS = List.of(
      "Drucker im 2. OG", "VPN-Zugang", "Laptop",
      "E-Mail-Postfach", "Monitor", "Telefonanlage",
      "Zeiterfassung", "Projektor in Raum 3.14",
      "WLAN in Gebäude B", "Scanner am Empfang",
      "Dateiablage", "Kalender");
  static final List<String> PROBLEMS = List.of(
      "funktioniert nicht", "ist sehr langsam",
      "meldet einen Fehler", "muss eingerichtet werden",
      "fehlt", "zeigt nur noch Streifen",
      "verlangt ständig ein neues Passwort",
      "startet immer wieder neu");
  static final List<String> SINCE = List.of(
      "Seit Montag", "Seit dem letzten Update",
      "Seit heute früh", "Seit dem Umzug",
      "Immer wieder");
  static final List<String> TEAMS = List.of(
      "Buchhaltung", "Vertrieb", "Einkauf", "Personal",
      "Entwicklung", "Empfang");

  public static void main(String[] args) throws IOException {
    int rows = 1000;
    long seed = 42;
    Path out = Path.of("target", "legacy-tickets.csv");
    for (int i = 0; i + 1 < args.length; i += 2) {
      switch (args[i]) {
        case "--rows" -> rows = Integer.parseInt(args[i + 1]);
        case "--seed" -> seed = Long.parseLong(args[i + 1]);
        case "--out" -> out = Path.of(args[i + 1]);
        default -> throw new IllegalArgumentException(
            "unknown option " + args[i]);
      }
    }
    Random random = new Random(seed);
    LocalDate today = LocalDate.now();
    if (out.getParent() != null) {
      Files.createDirectories(out.getParent());
    }
    int broken = 0;
    try (PrintWriter writer = new PrintWriter(
        Files.newBufferedWriter(out, StandardCharsets.UTF_8))) {
      writer.println(HEADER);
      for (int n = 1; n <= rows; n++) {
        boolean breakIt = random.nextInt(100) < 2;
        broken += breakIt ? 1 : 0;
        writer.println(line(n, random, today, breakIt));
      }
    }
    System.out.printf("%d tickets, %d of them broken: %s%n",
        rows, broken, out.toAbsolutePath());
  }

  static String line(
      int n,
      Random random,
      LocalDate today,
      boolean breakIt
  ) {
    String id = "ALT-%06d".formatted(n);
    String title = pick(random, THINGS) + " "
        + pick(random, PROBLEMS);
    String description = random.nextInt(5) == 0
        ? ""
        : pick(random, SINCE) + ". Betroffen: "
            + pick(random, TEAMS) + ".";
    String status = weighted(random);
    String priority = List.of("", "1", "2", "2", "3")
        .get(random.nextInt(5));
    String dueDate = dueDate(random, today);
    if (breakIt) {
      switch (random.nextInt(4)) {
        case 0 -> title = "";
        case 1 -> status = "WARTEND";
        case 2 -> dueDate = "31.02." + (today.getYear() + 1);
        default -> description = "Fehler; bitte prüfen";
      }
    }
    return String.join(";",
        id, title, description, status, priority, dueDate);
  }

  // NEU half of the time, IN_ARBEIT and ERLEDIGT a quarter
  static String weighted(Random random) {
    int value = random.nextInt(4);
    return value < 2 ? "NEU"
        : value == 2 ? "IN_ARBEIT"
        : "ERLEDIGT";
  }

  // Often none, sometimes one that has passed
  static String dueDate(Random random, LocalDate today) {
    int value = random.nextInt(10);
    if (value < 3) {
      return "";
    }
    LocalDate date = value == 3
        ? today.minusDays(1 + random.nextInt(60))
        : today.plusDays(1 + random.nextInt(180));
    return date.format(DATE);
  }

  static String pick(Random random, List<String> values) {
    return values.get(random.nextInt(values.size()));
  }
}
