package de.schulung.imports.boundary.batch;

import jakarta.batch.api.BatchProperty;
import jakarta.batch.api.chunk.AbstractItemReader;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads the CSV file of the legacy system, one legacy
 * ticket per call. The job knows it by its CDI name
 * (ref="legacyCsvReader" in legacy-import.xml).
 * <p>
 * The checkpoint is the number of lines read. The job
 * repository stores it with every chunk; after a restart,
 * open() gets it back and skips what was read before.
 */
@Named
@Dependent
public class LegacyCsvReader extends AbstractItemReader {

  @Inject
  @BatchProperty
  String inputFile;

  private BufferedReader in;
  // The lines read after the header
  private long linesRead;

  @Override
  public void open(Serializable checkpoint)
      throws IOException {
    in = Files.newBufferedReader(
        Path.of(inputFile), StandardCharsets.UTF_8);
    LegacyCsvFormat.checkHeader(in.readLine());
    long done = checkpoint == null ? 0 : (Long) checkpoint;
    while (linesRead < done && in.readLine() != null) {
      linesRead++;
    }
  }

  @Override
  public Object readItem() throws IOException {
    String line;
    do {
      line = in.readLine();
      if (line == null) {
        // The end: the step finishes
        return null;
      }
      linesRead++;
    } while (line.isBlank());
    // +1: the header is line 1 of the file
    return LegacyCsvFormat.parse(line, linesRead + 1);
  }

  @Override
  public Serializable checkpointInfo() {
    return linesRead;
  }

  @Override
  public void close() throws IOException {
    if (in != null) {
      in.close();
    }
  }
}
