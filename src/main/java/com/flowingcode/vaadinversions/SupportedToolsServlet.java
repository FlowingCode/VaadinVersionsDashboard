package com.flowingcode.vaadinversions;

import com.flowingcode.vaadinversions.model.SupportedTools;
import com.flowingcode.vaadinversions.model.SupportedVersions;
import com.flowingcode.vaadinversions.model.VersionNumber;
import com.flowingcode.vaadinversions.service.SupportedToolsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.context.support.SpringBeanAutowiringSupport;

@WebServlet("/tools")
public class SupportedToolsServlet extends HttpServlet {

  private static final String PARAM_ALL = "all";

  private static final String PARAM_PNPM = "pnpm";
  private static final String PARAM_NPM = "npm";
  private static final String PARAM_NODE = "node";
  private static final String PARAM_BUN = "bun";
  private static final String PARAM_SUPPORTED = "supported";
  private static final String PARAM_DEFAULT = "default";
  private static final String PARAM_SHOULD_WORK = "shouldwork";

  private static final long serialVersionUID = 1L;

  // Each tool occupies a 3-bit group (one octal digit): bit 0/1/2 within the group is
  // supported/default/should-work respectively. MASK_SUPPORTED/DEFAULT/SHOULD_WORK select that
  // bit across every tool group; MASK_NODE/NPM/PNPM/BUN select every bit within one tool's group.
  private static final int MASK_SUPPORTED = 01111;
  private static final int MASK_DEFAULT = 02222;
  private static final int MASK_SHOULD_WORK = 04444;

  private static final int MASK_NODE = 0007;
  private static final int MASK_NPM = 0070;
  private static final int MASK_PNPM = 0700;
  private static final int MASK_BUN = 07000;


  private static final int DEFAULT_MASK = MASK_SUPPORTED;
  private static final int MASK_ALL = 07777;

  @Override
  public void init() throws ServletException {
    SpringBeanAutowiringSupport.processInjectionBasedOnServletContext(this, getServletContext());
  }

  @Getter
  @AllArgsConstructor
  public static class Rows {
    private List<Cell> headers1;
    private List<Cell> headers2;
    private List<Row> rows;
  }

  @Getter
  @AllArgsConstructor
  public static class Row {
    private String version;
    private List<Cell> columns;
  }

  @Getter
  @RequiredArgsConstructor
  public static class Cell {
    private final String text;
    private int size = 1;
  }

  public class Parameters {

    private final Set<String> parameters;

    private Parameters(HttpServletRequest request) {
      String[] params = request.getRequestURL().toString().split(";");
      parameters = new LinkedHashSet<>();
      for (int i = 1; i < params.length; i++) {
        parameters.add(params[i]);
      }
      normalize();
    }

    public Parameters(Parameters other) {
      parameters = new LinkedHashSet<>(other.parameters);
    }

    public Parameters add(String name) {
      var copy = new Parameters(this);
      copy.parameters.add(name);
      return copy;
    }

    public Parameters del(String name) {
      var copy = new Parameters(this);
      copy.parameters.remove(name);
      return copy;
    }

    @Override
    public String toString() {
      var copy = new Parameters(this);
      copy.canonical();
      StringBuilder sb = new StringBuilder();
      copy.parameters.forEach(name -> sb.append(';').append(name));
      return sb.toString();
    }

    private void normalize() {
      int mask = getMask();
      parameters.remove(PARAM_ALL);

      addIf(mask, MASK_NPM, PARAM_NPM);
      addIf(mask, MASK_PNPM, PARAM_PNPM);
      addIf(mask, MASK_NODE, PARAM_NODE);
      addIf(mask, MASK_BUN, PARAM_BUN);

      addIf(mask, MASK_SUPPORTED, PARAM_SUPPORTED);
      addIf(mask, MASK_DEFAULT, PARAM_DEFAULT);
      addIf(mask, MASK_SHOULD_WORK, PARAM_SHOULD_WORK);
    }

    private void removeAll() {
      parameters.remove(PARAM_ALL);
      parameters.remove(PARAM_NODE);
      parameters.remove(PARAM_NPM);
      parameters.remove(PARAM_PNPM);
      parameters.remove(PARAM_BUN);
      parameters.remove(PARAM_SUPPORTED);
      parameters.remove(PARAM_DEFAULT);
      parameters.remove(PARAM_SHOULD_WORK);
    }

    private void canonical() {
      int mask = getMask();

      if (mask == MASK_ALL) {
        removeAll();
        parameters.add(PARAM_ALL);
        return;
      }

      if (mask == DEFAULT_MASK) {
        removeAll();
        return;
      }

      normalize();
      removeAllIfPresent(PARAM_NODE, PARAM_NPM, PARAM_PNPM, PARAM_BUN);
      removeAllIfPresent(PARAM_SUPPORTED, PARAM_DEFAULT, PARAM_SHOULD_WORK);

      return;
    }

    private void removeAllIfPresent(String... params) {
      for (String param : params) {
        if (!has(param)) {
          return;
        }
      }
      for (String param : params) {
        parameters.remove(param);
      }
    }

    private void addIf(int mask, int x, String param) {
      if ((mask & x) != 0) {
        parameters.add(param);
      }
    }

    public boolean has(String name) {
      return parameters.contains(name);
    }

    public long count(String... names) {
      return Stream.of(names).filter(this::has).count();
    }

    public boolean none(String... names) {
      return Stream.of(names).noneMatch(this::has);
    }


    private int getMask() {
      if (has(PARAM_ALL)) {
        return MASK_ALL;
      }

      int mask1 = 0;
      mask1 |= has(PARAM_SUPPORTED) ? MASK_SUPPORTED : 0;
      mask1 |= has(PARAM_DEFAULT) ? MASK_DEFAULT : 0;
      mask1 |= has(PARAM_SHOULD_WORK) ? MASK_SHOULD_WORK : 0;

      int mask2 = 0;
      mask2 |= has(PARAM_NODE) ? MASK_NODE : 0;
      mask2 |= has(PARAM_NPM) ? MASK_NPM : 0;
      mask2 |= has(PARAM_PNPM) ? MASK_PNPM : 0;
      mask2 |= has(PARAM_BUN) ? MASK_BUN : 0;

      if (mask1 == 0 && mask2 == 0) {
        return DEFAULT_MASK;
      } else {
        return (mask1 == 0 ? MASK_ALL : mask1) & (mask2 == 0 ? MASK_ALL : mask2);
      }
    }

  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    var parameters = new Parameters(request);

    request.setAttribute("params", parameters);
    request.setAttribute("data", getRows(parameters.getMask()));
    response.setHeader("Cache-Control", "max-age=7200");
    request.setAttribute("lastUpdated", new Date());
    request.getRequestDispatcher("/WEB-INF/tools.jsp").forward(request, response);

  }

  private Rows getRows(int mask) throws IOException {

    Map<VersionNumber, SupportedTools> map = SupportedToolsService.getSupportedTools();

    List<String> prev = null;
    VersionNumber[] range = null;
    Map<VersionNumber[], List<String>> maps = new LinkedHashMap<>();

    Collector<Cell, ?, List<Cell>> toList = Collectors.toCollection(ArrayList::new);

    List<Cell> headers1 = filter(List.of("Node", "NPM", "PNPM", "Bun").stream()
        .flatMap(x->Stream.of(x,x,x))
        .map(Cell::new).collect(toList), mask);

    List<Cell> headers2 = filter(Stream.of(List.of("Supported", "Default", "Should Work"))
        .flatMap(x->Stream.of(x,x,x,x))
        .flatMap(List::stream)
        .map(Cell::new).collect(toList), mask);

    for (var e : map.entrySet()) {
      List<String> columns = filter(Arrays.asList(
          e.getValue().getNode().getSupportedVersion(),
          e.getValue().getNode().getDefaultVersion(),
          e.getValue().getNode().getShouldWorkVersion(),
          e.getValue().getNpm().getSupportedVersion(),
          e.getValue().getNpm().getDefaultVersion(),
          e.getValue().getNpm().getShouldWorkVersion(),
          e.getValue().getPnpm().getSupportedVersion(),
          e.getValue().getPnpm().getDefaultVersion(),
          e.getValue().getPnpm().getShouldWorkVersion(),
          get(e.getValue().getBun(), SupportedVersions::getSupportedVersion),
          get(e.getValue().getBun(), SupportedVersions::getDefaultVersion),
          get(e.getValue().getBun(), SupportedVersions::getShouldWorkVersion)
      ), mask);

      if (columns.equals(prev)) {
        range[1] = e.getKey();
        continue;
      } else if (range != null) {
        maps.put(range, prev);
      }
      range = new VersionNumber[] {e.getKey(), e.getKey()};
      prev = columns;
    }
    if (range != null) {
      maps.put(range, prev);
    }

    List<Row> rows = new ArrayList<>();
    for (var e : maps.entrySet()) {
      String version = e.getKey()[0] + "-" + e.getKey()[1];
      var cells = e.getValue().stream().map(Cell::new).collect(toList);
      rows.add(new Row(version, cells));
    }

    Collections.reverse(rows);

    // rowspans and remove empty columns
    for (int i = headers1.size(); i-- > 0;) {
      final int j = i;
      var cells = rows.stream().map(row -> row.columns.get(j)).collect(toList);
      var it = merge(cells).iterator();
      rows.stream().forEach(row -> row.columns.set(j, it.next()));
      if (cells.stream().allMatch(cell -> cell == null || cell.text == null)) {
        headers1.remove(j);
        headers2.remove(j);
        rows.stream().forEach(row -> row.columns.remove(j));
      }
    }

    return new Rows(merge(headers1), headers2, rows);
  }

  /** Bun support is absent from older Vaadin releases, so {@code SupportedTools.getBun()} may be null. */
  private static String get(SupportedVersions versions, Function<SupportedVersions, String> getter) {
    return versions == null ? null : getter.apply(versions);
  }

  private <T> List<T> filter(List<T> columns, int mask) {
    if (mask != -1) {
      if (!(columns instanceof ArrayList)) {
        columns = new ArrayList<>(columns);
      }
      for (int i = columns.size(); i-- > 0;) {
        if ((mask & (1 << i)) == 0) {
          columns.remove(i);
        }
      }
    }
    return columns;
  }

  private List<Cell> merge(List<Cell> cells) {
    if (!cells.isEmpty()) {
      Cell prev = cells.get(0);
      for (int i = 1; i < cells.size(); i++) {
        Cell curr = cells.get(i);
        if (Objects.equals(prev.text, curr.text)) {
          prev.size++;
          cells.set(i, null);
        } else {
          prev = curr;
        }
      }
    }
    return cells;
  }

}
