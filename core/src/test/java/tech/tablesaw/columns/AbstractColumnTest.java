package tech.tablesaw.columns;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import tech.tablesaw.api.DateColumn;
import tech.tablesaw.api.DoubleColumn;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;
import tech.tablesaw.columns.numbers.DoubleColumnType;

public class AbstractColumnTest {

  @Test
  public void fillMissing_defaultValue() {
    DoubleColumn col1 =
        DoubleColumn.create(
            "col1",
            new double[] {
              0.0,
              1.0,
              DoubleColumnType.missingValueIndicator(),
              2.0,
              DoubleColumnType.missingValueIndicator()
            });
    DoubleColumn expected = DoubleColumn.create("expected", new double[] {0.0, 1.0, 7.0, 2.0, 7.0});
    assertArrayEquals(
        expected.asDoubleArray(), col1.set(col1.isMissing(), 7.0).asDoubleArray(), 0.0001);
  }

  @Test
  public void fillMissing_columnArg() {
    DoubleColumn col1 =
        DoubleColumn.create(
            "col1",
            new double[] {
              0.0,
              1.0,
              DoubleColumnType.missingValueIndicator(),
              2.0,
              DoubleColumnType.missingValueIndicator()
            });
    DoubleColumn col2 = DoubleColumn.create("col1", new double[] {7.0, 7.0, 3.0, 7.0, 4.0});
    DoubleColumn expected = DoubleColumn.create("expected", new double[] {0.0, 1.0, 3.0, 2.0, 4.0});
    assertArrayEquals(
        expected.asDoubleArray(), col1.set(col1.isMissing(), col2).asDoubleArray(), 0.0001);
  }

  @Test
  public void doWithEach() throws Exception {

    Table table = Table.read().csv("../data/bush.csv").first(5);

    DateColumn dc1 = table.dateColumn("date");

    DateColumn dc2 = DateColumn.create("100 days later");

    dc1.forEach(localDate -> dc2.append(localDate.plusDays(100)));

    assertEquals(dc1.get(0).plusDays(100), dc2.get(0));
  }

  @Test
  void columnsOfDifferentTypesCanBeCreatedAtTheSameTime() throws Exception {
    List<URL> urls = new ArrayList<>();
    for (String path : System.getProperty("java.class.path").split(File.pathSeparator)) {
      urls.add(new File(path).toURI().toURL());
    }
    ExecutorService executor =
        Executors.newCachedThreadPool(
            task -> {
              Thread thread = new Thread(task);
              thread.setDaemon(true);
              return thread;
            });
    // Only the first use of the classes matters, so each try loads them again
    for (int i = 0; i < 10; i++) {
      ClassLoader loader =
          new URLClassLoader(urls.toArray(new URL[0]), ClassLoader.getPlatformClassLoader());
      CyclicBarrier start = new CyclicBarrier(2);
      List<Future<Object>> columns = new ArrayList<>();
      for (Class<?> type : Arrays.asList(StringColumn.class, DoubleColumn.class)) {
        columns.add(
            executor.submit(
                () -> {
                  start.await();
                  Class<?> column = Class.forName(type.getName(), true, loader);
                  return column.getMethod("create", String.class).invoke(null, "name");
                }));
      }
      for (Future<Object> column : columns) {
        assertNotNull(column.get(20, TimeUnit.SECONDS));
      }
    }
    executor.shutdown();
  }
}
