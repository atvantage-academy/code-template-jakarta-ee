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
 * java tools/LegacyCsvGenerator.java --rows 10000 --broken 101
 * </pre>
 * Options: --rows (default 1000), --broken (default 20),
 * --seed (default 42) and --out (default
 * target/legacy-tickets.csv). The same seed gives the same
 * tickets; due dates count from today.
 * <p>
 * Exactly --broken lines are broken on purpose, as in real
 * life: no title, an unknown status, an impossible date, a
 * semicolon in the description. The import skips each of
 * them. They are spread over the file; all other lines stay
 * the same, however many are broken.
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
    Integer brokenOption = null;
    long seed = 42;
    Path out = Path.of("target", "legacy-tickets.csv");
    for (int i = 0; i + 1 < args.length; i += 2) {
      switch (args[i]) {
        case "--rows" -> rows = Integer.parseInt(args[i + 1]);
        case "--broken" ->
            brokenOption = Integer.valueOf(args[i + 1]);
        case "--seed" -> seed = Long.parseLong(args[i + 1]);
        case "--out" -> out = Path.of(args[i + 1]);
        default -> throw new IllegalArgumentException(
            "unknown option " + args[i]);
      }
    }
    // A number, not a percentage: so you can hit the skip
    // limit of the job exactly.
    int broken = brokenOption == null
        ? Math.min(20, rows)
        : brokenOption;
    if (broken < 0 || broken > rows) {
      throw new IllegalArgumentException(
          "--broken must be between 0 and " + rows);
    }
    Random random = new Random(seed);
    // Its own source of random numbers: what is broken must
    // not change the other tickets.
    Random breaking = new Random(seed);
    LocalDate today = LocalDate.now();
    if (out.getParent() != null) {
      Files.createDirectories(out.getParent());
    }
    int remaining = broken;
    try (PrintWriter writer = new PrintWriter(
        Files.newBufferedWriter(out, StandardCharsets.UTF_8))) {
      writer.println(HEADER);
      for (int n = 1; n <= rows; n++) {
        // Of the lines that are left, as many as are still
        // to be broken - in the end, it is exactly --broken
        boolean breakIt =
            breaking.nextInt(rows - n + 1) < remaining;
        remaining -= breakIt ? 1 : 0;
        writer.println(line(
            n, random, today, breakIt ? breaking : null));
      }
    }
    System.out.printf("%d tickets, %d of them broken: %s%n",
        rows, broken, out.toAbsolutePath());
  }

  static String line(
      int n,
      Random random,
      LocalDate today,
      Random breaking // null: the line is fine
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
    if (breaking != null) {
      // The import ignores done tickets before it checks them
      status = "NEU";
      switch (breaking.nextInt(4)) {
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
