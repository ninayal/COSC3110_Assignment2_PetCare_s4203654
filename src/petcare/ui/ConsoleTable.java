package petcare.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Prints records as aligned columns, one record on each line.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class ConsoleTable {

    private static final String GAP = "  ";

    private final String[] headers;
    private final List<Cell[]> rows = new ArrayList<>();

    ConsoleTable(String... headers) {
        this.headers = headers;
    }

    // Plain values are white. Pass a Cell to give a value its own colour.
    void row(Object... values) {
        Cell[] cells = new Cell[values.length];

        for (int i = 0; i < values.length; i++) {
            cells[i] = values[i] instanceof Cell cell
                    ? cell : text(values[i], ConsoleColors.WHITE);
        }
        rows.add(cells);
    }

    static Cell text(Object value, String colour) {
        return new Cell(String.valueOf(value), colour, false);
    }

    // Money is lined up on the right so the digits can be compared.
    static Cell money(double amount) {
        return new Cell(ConsoleDisplay.money(amount),
                ConsoleColors.CREAM, true);
    }

    void print() {
        int[] widths = columnWidths();
        Cell[] titles = new Cell[headers.length];

        for (int i = 0; i < headers.length; i++) {
            titles[i] = text(headers[i], ConsoleColors.BOLD);
        }
        System.out.println(line(titles, widths));
        System.out.println(rule(widths));
        rows.forEach(row -> System.out.println(line(row, widths)));
        System.out.println(rule(widths));
    }

    private int[] columnWidths() {
        int[] widths = new int[headers.length];

        for (int i = 0; i < headers.length; i++) {
            widths[i] = headers[i].length();

            for (Cell[] row : rows) {
                widths[i] = Math.max(widths[i], row[i].text().length());
            }
        }
        return widths;
    }

    // Padding is added before colouring, so colour codes do not shift text.
    private String line(Cell[] cells, int[] widths) {
        List<String> parts = new ArrayList<>();

        for (int i = 0; i < cells.length; i++) {
            String format = "%" + (cells[i].right() ? "" : "-")
                    + widths[i] + "s";
            parts.add(ConsoleColors.colour(
                    String.format(format, cells[i].text()),
                    cells[i].colour()));
        }
        return String.join(GAP, parts);
    }

    private String rule(int[] widths) {
        int length = GAP.length() * (widths.length - 1);

        for (int width : widths) {
            length += width;
        }
        return ConsoleColors.divider("-".repeat(length));
    }

    record Cell(String text, String colour, boolean right) {
    }
}
