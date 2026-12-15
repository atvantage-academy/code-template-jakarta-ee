package de.schulung.imports.boundary.batch;

import de.schulung.imports.domain.LegacyTicket;

/**
 * The CSV format of the legacy system: one header line,
 * then one ticket per line, the fields separated by a
 * semicolon, without quotes, in UTF-8.
 * <pre>
 * TICKET_NR;BETREFF;BESCHREIBUNG;STATUS;PRIO;FAELLIG_AM
 * ALT-000001;Drucker streikt;Papierstau;NEU;1;31.01.2027
 * </pre>
 */
final class LegacyCsvFormat {

  static final String HEADER =
      "TICKET_NR;BETREFF;BESCHREIBUNG;STATUS;PRIO;FAELLIG_AM";
  private static final String SEPARATOR = ";";
  private static final int FIELDS = 6;

  private LegacyCsvFormat() {
  }

  static void checkHeader(String line) {
    if (!HEADER.equals(line)) {
      throw new IllegalStateException(
          "not a file of the legacy system, header: "
              + line);
    }
  }

  /**
   * @param number the number of the line in the file -
   *               for the message if it is broken
   */
  static LegacyTicket parse(String line, long number) {
    // -1: keep empty fields at the end of the line
    String[] fields = line.split(SEPARATOR, -1);
    if (fields.length != FIELDS) {
      throw new MalformedCsvLineException(number,
          fields.length + " instead of " + FIELDS
              + " fields");
    }
    return new LegacyTicket(
        fields[0], fields[1], fields[2],
        fields[3], fields[4], fields[5]);
  }
}
