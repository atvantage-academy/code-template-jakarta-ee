package de.schulung.imports.boundary.batch;

import de.schulung.imports.domain.LegacyTicket;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class LegacyCsvReaderTest {

  @TempDir
  Path dir;

  private LegacyCsvReader readerFor(String... lines)
      throws IOException {
    Path file = dir.resolve("legacy.csv");
    Files.writeString(file, LegacyCsvFormat.HEADER + "\n"
        + String.join("\n", lines) + "\n");
    LegacyCsvReader reader = new LegacyCsvReader();
    reader.inputFile = file.toString();
    return reader;
  }

  private static String idOf(Object item) {
    return ((LegacyTicket) item).legacyId();
  }

  @Test
  void readsLineByLineUntilTheEnd() throws IOException {
    LegacyCsvReader reader = readerFor(
        "ALT-1;Eins;;NEU;;", "", "ALT-2;Zwei;;NEU;;");
    reader.open(null);
    assertThat(idOf(reader.readItem())).isEqualTo("ALT-1");
    assertThat(idOf(reader.readItem())).isEqualTo("ALT-2");
    assertThat(reader.readItem()).isNull();
    reader.close();
  }

  @Test
  void continuesAfterTheCheckpoint() throws IOException {
    LegacyCsvReader first = readerFor(
        "ALT-1;Eins;;NEU;;", "ALT-2;Zwei;;NEU;;",
        "ALT-3;Drei;;NEU;;");
    first.open(null);
    first.readItem();
    first.readItem();
    // What the job repository stores with the chunk
    var checkpoint = first.checkpointInfo();
    first.close();

    LegacyCsvReader restarted = new LegacyCsvReader();
    restarted.inputFile = first.inputFile;
    restarted.open(checkpoint);
    assertThat(idOf(restarted.readItem()))
        .isEqualTo("ALT-3");
    restarted.close();
  }
}
