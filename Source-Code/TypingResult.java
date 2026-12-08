import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Model class: stores the result of ONE typing test.
 * WHY a separate class: the user interface should only show data, and this
 * class only holds data. Keeping them apart makes both easy to explain.
 */
public class TypingResult {
    private final String date;      // when the test was taken
    private final int duration;     // test length in seconds
    private final double wpm;       // words per minute
    private final double accuracy;  // percentage of correct characters
    private final int errors;       // number of wrong characters

    public TypingResult(String date, int duration, double wpm, double accuracy, int errors) {
        this.date = date;
        this.duration = duration;
        this.wpm = wpm;
        this.accuracy = accuracy;
        this.errors = errors;
    }

    // WHY private fields + public getters: this is encapsulation. Other classes
    // can read the values but cannot change them by mistake.
    public String getDate() { return date; }
    public int getDuration() { return duration; }
    public double getWpm() { return wpm; }
    public double getAccuracy() { return accuracy; }
    public int getErrors() { return errors; }

    public String getRating() {
        return ratingFor(wpm);
    }

    public static String ratingFor(double wpm) {
        if (wpm < 20) return "Beginner";
        if (wpm < 40) return "Average";
        if (wpm < 60) return "Good";
        if (wpm < 80) return "Fast";
        return "Expert";
    }

    public static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM HH:mm"));
    }

    // Object -> one line of the CSV file.
    // WHY Locale.US: on some computers a decimal number is written as 45,5
    // (comma). That comma would break the CSV format, so we force a dot.
    public String toCSV() {
        return date + "," + duration + ","
                + String.format(Locale.US, "%.2f", wpm) + ","
                + String.format(Locale.US, "%.2f", accuracy) + ","
                + errors;
    }

    // One line of the CSV file -> Object.
    // WHY throw an exception on a bad line: the caller can catch it and skip
    // only that line, instead of the whole program crashing.
    public static TypingResult fromCSV(String line) {
        String[] p = line.split(",");
        if (p.length != 5)
            throw new IllegalArgumentException("Invalid record: " + line);
        int duration = Integer.parseInt(p[1].trim());
        double wpm = Double.parseDouble(p[2].trim());
        double accuracy = Double.parseDouble(p[3].trim());
        int errors = Integer.parseInt(p[4].trim());
        if (duration <= 0 || wpm < 0 || accuracy < 0 || accuracy > 100 || errors < 0)
            throw new IllegalArgumentException("Invalid values: " + line);
        return new TypingResult(p[0].trim(), duration, wpm, accuracy, errors);
    }
}
