import java.io.*;
/** User Manual for Histogram.java
 * 
 * Histogram.java is a Java program that reads in a CSV file and prints out to the console or an
 * output file (optional), a historgram with text-based bars. Each row of the histogram shows a
 * certain range of values, the frequency of the values in the range, and a bar of asterisks "*"
 * where its length is proportional to the frequency of values in the range. The output starts with
 * a header line saying,
 * "Histogram of <name of specified column> (<# of values in the column>, <# of bins>)", 
 * and then comes the actual Histogram rows with the ranges, :, frequencies, and bars of aterisks.
 * 
 * To run the program, use the following command:
 *  javac Histogram.java
 *  java Histogram [Optional Factors] <csv file>
 * 
 * Optional Factors:
 * --bins <int>: int to set the number of histogram bins (# of intervals over the whole range),
 *            default is 10.
 * --column <int>: int to set the column index of the CSV file (first is 0) for the histogram to
 *            be generated from, default is 0.
 * --width <int>: int to set the maximum width (with asterisks) of the histogram bars, default is 40.
 * -o <fileName>: file name (string) to direct the histogram output to, default is null (printed to console).
 * 
 * Example usages:
 *  java Histogram data.csv
 *  java Histogram --bins 8 --column 2 --width 60 data.csv
 *  java Histogram --bins 4 --column 3 --width 50 data.csv -o random.txt
 * 
 * Input (CSV file):
 *  The CSV file should be made of one header row (at index 0), and 1+ data rows in the next rows.
 *  The data rows below the header should be containing integer values, for the column index specified
 *  by --column. All values of the specified column cannot be the same.
 *  Example CSV file (grades.csv):
 *      student,quiz1,quiz2,quiz3,quiz4,hw1,hw2,hw3,proj1,proj2,midterm,final
 *      Maya,95,88,72,91,90,85,88,92,94,89,93
 *      Jordan,100,60,95,98,70,88,91,85,90,95,99
 *      Priya,80,82,78,85,95,90,40,88,91,84,80
 *      Diego,99,97,100,95,100,98,96,99,100,97,98
 *      Chloe,70,65,90,55,88,92,30,95,60,78,82
 *      Marcus,88,90,86,92,91,87,93,97,95,90,94
 * 
 * Output Example for the example CSV file above, with the command,
 *  "java Histogram --bins 8 --column 2 --width 50 grades.csv":
 *  Histogram of "quiz2"  (6 values, 8 bins)
 *   [ 60.00,  64.63):   1  *************************
 *   [ 64.63,  69.25):   1  *************************
 *   [ 69.25,  73.88):   0  
 *   [ 73.88,  78.50):   0  
 *   [ 78.50,  83.13):   1  *************************
 *   [ 83.13,  87.75):   0  
 *   [ 87.75,  92.38):   2  **************************************************
 *   [ 92.38,  97.00]:   1  *************************
 * 
 * The program will print an error message if:
 *   - Missing or invalid CSV file
 *   - Missing or invalid values for the optional factors
 *   - The specified column contains non-integer values or is empty
 *   - The specified column index is out of range
 *   - The specified number of bins is not positive
 *   - The specified width is not positive
 *   - The specified column index is negative
 *   - All values in the specified column are equal: "cannot histogram a zero-width range"
 *   - Wrong command line arguments such as unknown optional factors or too many file arguments
*/
public class Histogram {

    public static void main(String[] args) {
        int bins = 10;
        int column = 0;
        int width = 40;
        String outfile = null;
        String filename = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.equals("--bins")) {
                requireValue(args, i, "--bins");
                i++;
                bins = parseFlagInt(args[i], "--bins");
            } else if (arg.equals("--column")) {
                requireValue(args, i, "--column");
                i++;
                column = parseFlagInt(args[i], "--column");
            } else if (arg.equals("--width")) {
                requireValue(args, i, "--width");
                i++;
                width = parseFlagInt(args[i], "--width");
            } else if (arg.equals("-o")) {
                requireValue(args, i, "-o");
                i++;
                outfile = args[i];
            } else if (arg.startsWith("-")) {
                fail("unknown option: " + arg);
            } else if (filename == null) {
                filename = arg;
            } else {
                fail("too many file arguments: " + arg);
            }
        }

        if (filename == null) {
            fail("missing CSV file argument");
        }
        if (bins <= 0) {
            fail("--bins must be positive, got " + bins);
        }
        if (width <= 0) {
            fail("--width must be positive, got " + width);
        }
        if (column < 0) {
            fail("--column must be non-negative, got " + column);
        }

        String[][] grid = null;
        try {
            grid = Csv.parseCsv(filename);
        } catch (BadCsvException e) {
            fail(e.getMessage());
        }

        if (column >= grid[0].length) {
            fail("--column " + column + " is out of range (file has "
                + grid[0].length + " column(s))");
        }

        String label = grid[0][column];
        int n = grid.length - 1;
        if (n <= 0) {
            fail("no data rows to histogram");
        }

        double[] values = new double[n];
        for (int r = 1; r < grid.length; r++) {
            String cell = grid[r][column];
            try {
                values[r - 1] = Integer.parseInt(cell);
            } catch (NumberFormatException e) {
                fail("row " + (r + 1) + ", column " + column + ": not an integer: "
                    + cell);
            }
        }

        double lo = min(values, n);
        double hi = max(values, n);
        if (lo == hi) {
            fail("all values equal " + (long) lo
                + "; cannot histogram a zero-width range");
        }

        int[] counts = binCounts(values, n, lo, hi, bins);

        PrintStream out = System.out;
        boolean closeOut = false;
        if (outfile != null) {
            try {
                out = new PrintStream(outfile);
            } catch (FileNotFoundException e) {
                fail("could not write " + outfile);
            }
            closeOut = true;
        }
        printHistogram(counts, lo, hi, label, n, width, out);
        if (closeOut) {
            out.close();
        }
    }

    public static int[] binCounts(double[] values, int n, double lo, double hi,
                                  int bins) {
        int[] counts = new int[bins];
        double binWidth = (hi - lo) / bins;
        for (int i = 0; i < n; i++) {
            int b = (int) ((values[i] - lo) / binWidth);
            if (b >= bins) {
                b = bins - 1;
            }
            counts[b]++;
        }
        return counts;
    }

    public static void printHistogram(int[] counts, double lo, double hi,
                                      String label, int total, int maxBarWidth,
                                      PrintStream out) {
        int bins = counts.length;
        double binWidth = (hi - lo) / bins;

        int maxCount = 0;
        for (int c : counts) {
            if (c > maxCount) {
                maxCount = c;
            }
        }

        out.printf("Histogram of \"%s\"  (%d values, %d bins)%n",
            label, total, bins);
        for (int i = 0; i < bins; i++) {
            double binLo = lo + i * binWidth;
            double binHi = (i == bins - 1) ? hi : lo + (i + 1) * binWidth;
            char close = (i == bins - 1) ? ']' : ')';
            int barLen = (maxCount == 0) ? 0
                : (int) Math.round((double) counts[i] / maxCount * maxBarWidth);
            out.printf(" [%6.2f, %6.2f%c:%4d  %s%n",
                binLo, binHi, close, counts[i], "*".repeat(barLen));
        }
    }

    private static double min(double[] a, int n) {
        double m = a[0];
        for (int i = 1; i < n; i++) {
            if (a[i] < m) {
                m = a[i];
            }
        }
        return m;
    }

    private static double max(double[] a, int n) {
        double m = a[0];
        for (int i = 1; i < n; i++) {
            if (a[i] > m) {
                m = a[i];
            }
        }
        return m;
    }

    private static void requireValue(String[] args, int i, String flag) {
        if (i + 1 >= args.length) {
            fail("missing value for " + flag);
        }
    }

    private static int parseFlagInt(String value, String flag) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            fail(flag + " must be an integer, got: " + value);
            return 0;
        }
    }

    private static void fail(String message) {
        System.err.println("Histogram: " + message);
        System.exit(1);
    }
}
