package de.schulung.tickets;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Where the integration tests find the server. A system property
 * (set by mvn verify) wins over it.properties (dev mode, IDE).
 */
final class TestServer {

  private static final Properties DEFAULTS = load();

  private TestServer() {
  }

  static String appUrl() {
    return get("app.url");
  }

  static String healthUrl() {
    return get("health.url");
  }

  static String dbUrl() {
    return get("db.url");
  }

  static String serverLog() {
    return get("server.log");
  }

  private static String get(String key) {
    return System.getProperty(key, DEFAULTS.getProperty(key));
  }

  private static Properties load() {
    Properties properties = new Properties();
    try (InputStream in = TestServer.class
        .getResourceAsStream("/it.properties")) {
      properties.load(in);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return properties;
  }
}
