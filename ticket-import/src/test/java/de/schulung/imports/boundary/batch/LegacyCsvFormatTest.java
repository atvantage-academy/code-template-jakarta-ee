package de.schulung.imports.boundary.batch;

import de.schulung.imports.domain.LegacyTicket;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LegacyCsvFormatTest {

  @Test
  void parsesALineWithEmptyFieldsAtTheEnd() {
    assertThat(LegacyCsvFormat.parse(
        "ALT-000001;Drucker streikt;;NEU;;", 2))
        .isEqualTo(new LegacyTicket("ALT-000001",
            "Drucker streikt", "", "NEU", "", ""));
  }

  @Test
  void rejectsASemicolonInAField() {
    assertThatThrownBy(() -> LegacyCsvFormat.parse(
        "ALT-000001;Drucker;Fehler; bitte prüfen;NEU;;", 7))
        .isInstanceOf(MalformedCsvLineException.class)
        .hasMessage("line 7: 7 instead of 6 fields");
  }

  @Test
  void rejectsAFileWithAnotherHeader() {
    assertThatThrownBy(() ->
        LegacyCsvFormat.checkHeader("ID;TITLE"))
        .isInstanceOf(IllegalStateException.class);
  }
}
