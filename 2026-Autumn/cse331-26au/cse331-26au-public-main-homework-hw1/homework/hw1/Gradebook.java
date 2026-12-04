import java.io.FileNotFoundException;
import java.io.PrintStream;

/**
 * Reads a gradebook spread across three CSV files and writes each student's
 * weighted course grade.
 *
 * Usage:
 *   java Gradebook [-o OUTFILE] ASSIGNMENTS_FILE CATEGORIES_FILE GRADES_FILE
 *
 * Inputs:
 *   ASSIGNMENTS_FILE  filename of the CSV file describing the assignments'
 *                     categories
 *   CATEGORIES_FILE   filename of the CSV file describing the categories'
 *                     drop policy and weight
 *   GRADES_FILE       filename of the CSV file containing student grades
 *
 * All three CSV files have a header row, consisting of the column names.
 *
 * The assignments file has two columns: assignment and category. There is one
 * non-header row for each assignment in the course. The first column is the
 * name of the assignment. The second column is that assignment's category. (See
 * assignments.csv for an example.)
 *
 * The categories file has three columns: category, weight, and drop. There is
 * one non-header row for each category. The first column is the name of the
 * category. The second column is that category's percentage contribution to the
 * course grade. And the third column is the number of assignment grades to drop
 * from that category.
 *
 * The grades file has N+1 columns, where N is the number of assignments. The
 * first column's name is "student". Subsequent columns then give the names of
 * all the assignments in the course. It has one non-header row per student. The
 * student's row contains their name in the first column and then their grades
 * in all the assignments in subsequent columns. (See grades.csv for an
 * example.)
 *
 * There are a number of requirements on the input data:
 * - Each file has the expected header row.
 * - In each input file, every row must have the same number of columns.
 * - The values in the weight column of the categories sum to 100.
 * - Every non-student column in the grades file names an assignment in the
 *   assignments file.
 * - Every category named by the assignments file exists in the categories file.
 * - The number of assignments to be dropped from a category must be strictly
 *   less than the total number of assignments in that category.
 * - Every category has at least one assignment in it.
 * - The values in the weight and drop columns of the categories file must
 *   be non-negative integers.
 * - All grades must be integers between 0 and 100 (inclusive on both ends).
 *
 * If any of these conditions is not met, an error is printed and the program
 * exits.
 *
 * For each student, their course grade is computed as follows:
 *   - Apply each category's drop policy by dropping the number of
 *     assignments specified in the categories file.
 *   - Compute the per-category average grade excluding dropped assignments.
 *   - The course grade is the weighted sum of the category averages using
 *     the weights specified in the categories file.
 *
 * The course grade is a decimal number between 0 and 100, rounded to exactly
 * two decimal places.
 *
 * The output is itself a CSV: a header row "student,grade", then one row per
 * student giving the student's name and course grade (for example, "Maya,91.17"),
 * in the same order the students appear in the grades file. By default the output
 * is printed to standard output; if "-o OUTFILE" is given, it is written to
 * OUTFILE instead. (See expected_output.csv for the output on the example input.)
 */
public class Gradebook {

    /**
     * Returns the index of a minimum element in a range.
     *
     * @requires 0 <= lo < hi <= a.length
     * @return an index i with lo <= i < hi holding the smallest value in
     *     a[lo..hi]. If the smallest value appears more than once, any of those
     *     occurrences might be returned.
     */
    public static int indexOfMin(int[] a, int lo, int hi) {
        // You are *not* required to implement this method.
        throw new UnsupportedOperationException(
            "indexOfMin is provided by the staff at grading time");
    }

    /**
     * Drops the k lowest-valued scores from the used prefix scores[0..n].
     *
     * @requires 0 <= k <= n <= scores.length
     * @modifies scores
     * @effects removes the k smallest values of scores[0..n], leaving the
     *     remaining n-k values in scores[0..n-k] in an unspecified order;
     *     the values of scores[n-k..n] are unspecified
     */
    public static void dropLowest(int[] scores, int n, int k) {
        // TODO: implement this method to meet the specification above.
        // You must call indexOfMin() given above.
        // throw new RuntimeException("dropLowest is not implemented yet");

        //drop smallest value k times
        for (int i=0; i<k; i++) {
            //drop from 0 to n, n has to be excluded because "n <= scores.length" from specs
            int minI = indexOfMin(scores, 0, n);
            //if minI is not already at the end
            if (minI != n-1) {
                //change element at minI to the last element
                scores[minI] = scores[n-1];
            }
            n--;
        }
    }

    /**
     * Computes every student's weighted course grade.
     *
     * @param assignments the data from the ASSIGNMENTS_FILE, including its header
     * @param categories the data from the CATEGORIES_FILE, including its header
     * @param grades the data from the GRADES_FILE, including its header
     * @requires all three grids are rectangular
     * @requires every assignment named in the grades header appears in assignments
     * @requires every category named in the assignments file exists in the
     *     categories file
     * @requires every score cell parses as an int between 0 and 100
     * @requires every weight is a nonnegative int and the weights sum to 100
     * @requires every drop parses as a non-negative int
     * @requires for each category c, the requested number of assignments to drop
     *     from c must be strictly less than the total number of assignments in c
     * @return a new array of length grades.length - 1, where the ith element is
     *     the course grade of the student in grades row i+1
     */
    public static double[] computeCourseGrades(
        String[][] assignments, String[][] categories, String[][] grades
    ) {
        // You are *not* required to implement this method.
        throw new UnsupportedOperationException(
            "computeCourseGrades is provided by the staff at grading time");
    }

    public static void main(String[] args) {
        // TODO: implement this method to meet the specification above.
        // throw new RuntimeException("main is not implemented yet");

        // Hint: refer to Histogram.java to see how to handle command line
        // options, parse a CSV file, validate inputs, and write outputs to a
        // file or stdout depending on whether an output file was given.

        String outfile = null;
        String afile = null;
        String cfile = null;
        String gfile = null;

        //Arguments: java Gradebook -o (0) file (1) ...
        int assignI = 0;
        if (args.length == 0) {
            fail("No Arguments Passed!");
        }
        //if there is -o or not
        if (args[0].equals("-o")) {
            assignI = 2;
            if (args.length != 5) {
                fail("Invalid CSV File Arguments. Need one output file AND 3 csv files.");
            }
            //set outfile name
            outfile = args[1];
        } else {
            //check if all the csv file names are in the input
            if (args.length != 3) {
                fail("Invalid CSV File Arguments. Need 3 csv files in total.");
            }
        }

        afile = args[assignI];
        cfile = args[assignI+1];
        gfile = args[assignI+2];

        //get csv file info (like Histogram.java)
        String[][] assignments = null;
        try {
            assignments = Csv.parseCsv(afile);
        } catch (BadCsvException e) {
            fail(e.getMessage());
        }
        String[][] categories = null;
        try {
            categories = Csv.parseCsv(cfile);
        } catch (BadCsvException e) {
            fail(e.getMessage());
        }
        String[][] grades = null;
        try {
            grades = Csv.parseCsv(gfile);
        } catch (BadCsvException e) {
            fail(e.getMessage());
        }

        //check if the grids have correct headers
        if (assignments[0].length != 2 || !assignments[0][0].equals("assignment") || !assignments[0][1].equals("category")) {
            fail("Assignment file needs correct headers!");
        }
        if (categories[0].length != 3 || !categories[0][0].equals("category") || !categories[0][1].equals("weight") || !categories[0][2].equals("drop")) {
            fail("Categories file needs correct headers!");
        }
        if (!grades[0][0].equals("student")) {
            fail("Grades file needs correct header!");
        }

        //check if the grade row length is the same as assignment column length
        int gradesColumnN = grades[0].length;
        int assignmentsRowN = assignments.length;
        if (gradesColumnN != assignmentsRowN) {
            fail("Number of columns in grades file is not the same as number of rows in assignments file");
        }

        //Check if grids are retangular
        isGridRectangular(assignments);
        isGridRectangular(categories);
        isGridRectangular(grades);

        //check is every assignment named in the grades header appears in assignments
        for (int i=1; i < gradesColumnN; i++) {
            String gradeTmp = grades[0][i];
            boolean flag = false;
            for (int j=1; j < assignmentsRowN; j++) {
                if (gradeTmp.equals(assignments[j][0])) {
                    flag = true;
                    break;
                }
            }

            if (!flag) {
                fail("The assignment"+gradeTmp+"from grades file does not appear in assignments!");
            }

            for (int j=i+1; j<assignmentsRowN; j++) {
                //check for duplicate assingments in assignments
                if (assignments[i][0].equals(assignments[j][0])) {
                    fail("Duplicate name of assignments in assignments file.");
                }
                //check for duplicate assignments in grades
                if (grades[0][i].equals(grades[0][j])) {
                    fail("Duplicate name of assignment in grades file.");
                }
            }
        }

        //check is every category named in the assignments file exists in the categories file
        int categoriesRowN = categories.length;
        for (int i=1; i<assignmentsRowN; i++) {
            String categoryTmp = assignments[i][1];
            boolean flag = false;
            for (int j=1; j<categoriesRowN; j++) {
                //check if the categoryTmp is actually in categories
                if (categoryTmp.equals(categories[j][0])) {
                    flag = true;
                    break;
                }
            }
            if (!flag) fail("There is at least one category in the assignments file that does not exist in the categories file.");
        }

        //check if every score cell parses as an int between 0 and 100
        int gradesRowN = grades.length;
        for (int r=1; r<gradesRowN; r++) {
            for (int c=1; c<gradesColumnN; c++) {
                int gradeTmp = parseFlagInt(grades[r][c], "All values in grades file except those at the first row and column");
                if (!(0 <= gradeTmp && gradeTmp <= 100)) {
                    fail("One or more of the grades are not in between 0 and 100 (inclusive)");
                }
            }
        }

        //check if every weight is a nonnegative int and the weights sum to 100
        //also check if every drop parses as a non-negative int here
        long weightSum = 0;
        for (int i=1; i<categoriesRowN; i++) {
            int weightTmp = parseFlagInt(categories[i][1], "All weight(s) in the categories file");
            if (weightTmp < 0) {
                fail("Every weight should be a nonnegative integer.");
            }
            weightSum += weightTmp;

            //check for duplicate category?
            for (int j=i+1; j<categoriesRowN; j++) {
                if (categories[i][0].equals(categories[j][0])) {
                    fail("Duplicate categories in categories file!");
                }
            }

            //check the drop - if it pases as nonnegative int
            int dropTmp = parseFlagInt(categories[i][2], "All drop(s) in the categories file");
            if (dropTmp < 0) {
                fail("Every drop should be a nonnegative integer.");
            }

            //check if the number of assignments for each category to drop is less than each category c (the last @requires)
            int cnt = 0;
            String curCategory = categories[i][0];
            for (int j=1; j<assignmentsRowN; j++) {
                if (curCategory.equals(assignments[j][1])) {
                    cnt++;
                }
            }
            //check if the number of assignments for the categories is strictly more than the drop number
            if (dropTmp == cnt) {
                fail("Every assignment is dropped for "+curCategory);
            } else if (dropTmp > cnt) {
                fail("More dropped assignments than the number of assignments for "+curCategory);
            }
        }

        //check the final sum of weights
        if (weightSum != 100) {
            fail("all weights in categories file should add up to 100.");
        }

        double[] courseGrades = computeCourseGrades(assignments, categories, grades);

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

        out.println("student,grade");
        int nStudents = courseGrades.length;
        for (int i = 0; i < nStudents; i++) {

            out.printf("%s,%.2f%n", grades[i+1][0], courseGrades[i]);
        }

        if (closeOut) {
            out.close();
        }
    }

    //helper method to check if grids are rectangular, needs grid to be != null
    private static void isGridRectangular(Object[][] grid) {
        int rowL = grid.length;
        int colL = grid[0].length;
        for (int i=0; i<rowL; i++) {
            if (grid[i].length != colL) {
                fail("Grid is not Rectangular!");
            }
        }
    }

    //helper method from Histogram.java
    private static int parseFlagInt(String value, String flag) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            fail(flag + " must be an integer, got: " + value);
            return 0;
        }
    }

    //Just made this like Histogram.java to take care of error
    private static void fail(String message) {
        System.err.println("Gradebook: " + message);
        System.exit(1);
    }

}
