package tech.tablesaw.api;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class ColumnTypeTest {

  /** The result depends on which class is initialized first, so each try needs new classes. */
  private URLClassLoader newClassLoader() throws Exception {
    List<URL> urls = new ArrayList<>();
    for (String path : System.getProperty("java.class.path").split(File.pathSeparator)) {
      urls.add(new File(path).toURI().toURL());
    }
    return new URLClassLoader(urls.toArray(new URL[0]), ClassLoader.getPlatformClassLoader());
  }

  @Test
  void eachTypeHasOnlyOneInstance() throws Exception {
    for (ColumnType type : ColumnType.values()) {
      try (URLClassLoader loader = newClassLoader()) {
        Class<?> typeClass = loader.loadClass(type.getClass().getName());
        Object instance = typeClass.getMethod("instance").invoke(null);
        Class<?> columnType = loader.loadClass(ColumnType.class.getName());
        assertSame(instance, columnType.getField(type.name()).get(null), type.name());
      }
    }
  }

  @Test
  void theDefaultParsersKnowTheirType() throws Exception {
    try (URLClassLoader loader = newClassLoader()) {
      Class<?> columnType = Class.forName(ColumnType.class.getName(), true, loader);
      for (ColumnType type : ColumnType.values()) {
        if (type != ColumnType.SKIP) {
          Object instance = columnType.getField(type.name()).get(null);
          Object parser = instance.getClass().getField("DEFAULT_PARSER").get(null);
          Object parserType = parser.getClass().getMethod("columnType").invoke(parser);
          assertNotNull(parserType, type.name());
          assertSame(instance, parserType, type.name());
        }
      }
    }
  }
}
