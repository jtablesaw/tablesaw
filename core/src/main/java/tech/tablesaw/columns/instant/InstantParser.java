package tech.tablesaw.columns.instant;

import com.google.common.collect.Lists;
import java.time.Instant;
import tech.tablesaw.api.ColumnType;
import tech.tablesaw.columns.AbstractColumnParser;
import tech.tablesaw.io.ReadOptions;

public class InstantParser extends AbstractColumnParser<Instant> {

  public InstantParser(ColumnType columnType) {
    super(columnType);
  }

  public InstantParser(ColumnType columnType, ReadOptions readOptions) {
    super(columnType);
    if (readOptions.missingValueIndicators().length > 0) {
      missingValueStrings = Lists.newArrayList(readOptions.missingValueIndicators());
    }
  }

  @Override
  public boolean canParse(String s) {
    if (isMissing(s)) {
      return true;
    }
    try {
      parse(s);
      return true;
    } catch (RuntimeException e) {
      return false;
    }
  }

  @Override
  public Instant parse(String value) {
    if (isMissing(value)) {
      return null;
    }
    return Instant.parse(value);
  }
}
