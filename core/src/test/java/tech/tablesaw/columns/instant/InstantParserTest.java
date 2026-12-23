package tech.tablesaw.columns.instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import tech.tablesaw.api.ColumnType;
import tech.tablesaw.api.InstantColumn;
import tech.tablesaw.api.Table;
import tech.tablesaw.io.csv.CsvReadOptions;

public class InstantParserTest {

  private static final InstantParser parser = new InstantParser(ColumnType.INSTANT);

  @Test
  public void string() {
    Instant instant = Instant.parse("2019-05-31T03:45:04.021Z");
    assertEquals(instant, parser.parse(instant.toString()));
  }

  @Test
  public void unformattedString() {
    Instant instant = Instant.parse("2019-05-31T03:45:04.021Z");
    InstantColumn col = InstantColumn.create("instantCol", new Instant[] {instant});
    assertEquals(instant, parser.parse(col.getUnformattedString(0)));
  }

  @Test
  public void canParse() {
    assertFalse(parser.canParse("foobar"));
    assertTrue(parser.canParse(Instant.now().toString()));
  }

  @Test
  public void missingValues() {
    InstantColumn col = InstantColumn.create("instantCol");
    col.appendCell("2019-05-31T03:45:04.021Z").appendCell("").appendCell("NA");
    assertEquals(2, col.countMissing());
  }

  @Test
  public void missingValueIndicatorFromReadOptions() {
    CsvReadOptions options =
        CsvReadOptions.builderFromString("id,at\n1,2019-05-31T03:45:04.021Z\n2,-\n")
            .columnTypes(new ColumnType[] {ColumnType.INTEGER, ColumnType.INSTANT})
            .missingValueIndicator("-")
            .build();
    InstantColumn col = Table.read().usingOptions(options).instantColumn("at");
    assertEquals(Instant.parse("2019-05-31T03:45:04.021Z"), col.get(0));
    assertTrue(col.isMissing(1));
  }
}
