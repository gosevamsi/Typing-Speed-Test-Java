import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TypingTestApp extends Application {

    private static final String RESULTS_FILE = "results.csv";     // history of all tests
    private static final String PASSAGES_FILE = "passages.txt";   // text to type, one passage per line

    // Used only if passages.txt is missing. The program then creates the file itself.
    private static final String[] DEFAULT_PASSAGES = {
        "Typing is a skill that gets better with regular practice. Keep your eyes on the screen and let your fingers find the keys. Speed will come after accuracy, so stay calm and do not rush.",
        "A good programmer writes code that other people can read. Use clear names, keep every method short and add comments where the idea is not obvious. Clean code saves a lot of time later.",
        "Java was created in the nineteen nineties and is still used all over the world. It runs on many systems without any change, which is why companies use it for banks, mobile apps and large websites.",
        "The library was silent except for the soft sound of turning pages. Students sat at long wooden tables with their books open, preparing for the exams that were only a few days away.",
        "Practice does not make perfect, perfect practice makes perfect. Type slowly at first, correct your mistakes and then increase the speed little by little until the keys feel natural.",
        "Rain started falling just as the bus reached the college gate. Everyone ran towards the main building holding their bags over their heads, laughing and shouting as the puddles splashed around them.",
        "Computers store every file as a long series of zeros and ones. Programs read these values, change them and write them back, which is exactly what happens when we save and open a document.",
        "A strong team is not a group of people who never argue. It is a group that listens, shares the work fairly and keeps working together until the project is finished on time."
    };

    // ---------- Colours and style sheet ----------
    // WHY the style sheet is written inside the program: then only the .java files
    // have to be submitted. At start-up it is saved to a temporary file and added to the Scene.
    private static final String CSS = """
        .root, .dialog-pane {
            -fx-base: #27272a;
            -fx-background: #18181b;
            -fx-control-inner-background: #1f1f23;
            -fx-control-inner-background-alt: #27272a;
            -fx-accent: #a855f7;
            -fx-focus-color: #a855f7;
            -fx-faint-focus-color: transparent;
            -fx-selection-bar: #7e22ce;
            -fx-selection-bar-non-focused: #6b21a8;
            -fx-font-family: "Segoe UI", "Arial";
            -fx-font-size: 13px;
        }
        .root { -fx-background-color: #18181b; }
        .header { -fx-background-color: #202023; -fx-padding: 12 24 12 24;
                  -fx-border-color: transparent transparent #a855f7 transparent; -fx-border-width: 0 0 2 0; }
        .header-title { -fx-text-fill: #f4f4f5; -fx-font-size: 22px; -fx-font-weight: bold; }
        .header-sub { -fx-text-fill: #a1a1aa; -fx-font-size: 12px; }
        .card { -fx-background-color: #27272a; -fx-background-radius: 8; -fx-padding: 16;
                -fx-border-color: #34343a; -fx-border-radius: 8;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.30), 8, 0, 0, 1); }
        .stat-card { -fx-padding: 10 16 10 16; }
        .result-banner { -fx-background-color: #1f1f23; -fx-background-radius: 8; -fx-padding: 10 14 10 14;
                         -fx-border-color: #3f3f46; -fx-border-radius: 8; }
        .result-text { -fx-text-fill: #f4f4f5; -fx-font-size: 15px; -fx-font-weight: bold; }
        .hint { -fx-text-fill: #71717a; -fx-font-size: 12px; }
        .card-title { -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #f4f4f5; }
        .stat-title { -fx-text-fill: #a1a1aa; -fx-font-size: 11px; -fx-font-weight: bold; }
        .stat-value { -fx-font-size: 22px; -fx-font-weight: bold; }
        .passage-box { -fx-background-color: #1f1f23; -fx-background-radius: 8; -fx-padding: 16; }
        .typing-input { -fx-font-size: 18px; -fx-padding: 10 12 10 12; }
        .message { -fx-text-fill: #a1a1aa; -fx-font-size: 13px; }
        .text-field { -fx-background-color: #1f1f23; -fx-text-fill: #f4f4f5; -fx-prompt-text-fill: #71717a;
                      -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #3f3f46; }
        .text-field:focused { -fx-border-color: #a855f7; }
        .combo-box { -fx-background-color: #1f1f23; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #3f3f46; }
        .button { -fx-background-radius: 6; -fx-cursor: hand; -fx-font-weight: bold;
                  -fx-padding: 7 14 7 14; -fx-text-fill: white; }
        .btn-primary { -fx-background-color: #9333ea; } .btn-primary:hover { -fx-background-color: #7e22ce; }
        .btn-danger  { -fx-background-color: #e11d48; } .btn-danger:hover  { -fx-background-color: #be123c; }
        .progress-bar > .track { -fx-background-color: #3f3f46; -fx-background-radius: 4; }
        .progress-bar > .bar { -fx-background-color: #a855f7; -fx-background-radius: 4; }
        .table-view { -fx-background-color: transparent; -fx-border-color: #3f3f46; -fx-border-radius: 6;
                      -fx-table-cell-border-color: #323236; }
        .table-view .column-header-background { -fx-background-color: #3b0764; }
        .table-view .column-header, .table-view .filler {
            -fx-background-color: #3b0764; -fx-size: 32; -fx-border-color: transparent transparent #a855f7 transparent; }
        .table-view .column-header .label { -fx-text-fill: #d8b4fe; -fx-font-weight: bold; }
        .table-row-cell { -fx-cell-size: 30; }
        .table-row-cell .table-cell { -fx-text-fill: #e4e4e7; }
        .table-view .placeholder .label { -fx-text-fill: #a1a1aa; }
        .chart-title { -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #f4f4f5; }
        .axis { -fx-tick-label-fill: #a1a1aa; }
        .chart-plot-background { -fx-background-color: transparent; }
        .chart-horizontal-grid-lines { -fx-stroke: #3f3f46; }
        .chart-vertical-grid-lines { -fx-stroke: transparent; }
        .chart-series-line { -fx-stroke: #a855f7; -fx-stroke-width: 2.5px; }
        .chart-line-symbol { -fx-background-color: #a855f7, #18181b; }
        .status-bar { -fx-background-color: #09090b; -fx-padding: 6 18 6 18; }
        .status-text { -fx-text-fill: #a1a1aa; -fx-font-size: 12px; }
        .dialog-pane { -fx-background-color: #27272a; }
        .dialog-pane .label { -fx-text-fill: #e4e4e7; }
        .dialog-pane:header .header-panel { -fx-background-color: #3b0764; }
        .dialog-pane:header .header-panel .label { -fx-text-fill: #d8b4fe; -fx-font-weight: bold; }
        .dialog-pane > .button-bar > .container { -fx-background-color: #27272a; }
        .dialog-pane .button { -fx-background-color: #9333ea; -fx-text-fill: white; }
        .dialog-pane .button:hover { -fx-background-color: #7e22ce; }
        """;

    // ---------- Data ----------
    private final List<String> passages = new ArrayList<>();
    // WHY ObservableList: the table updates by itself whenever this list changes.
    private final ObservableList<TypingResult> history = FXCollections.observableArrayList();
    private final Random random = new Random();

    // ---------- State of the current test ----------
    private String passage = "";       // the text the user has to type
    private boolean running = false;   // true after the first key is pressed
    private boolean finished = false;  // true when time is over or text is complete
    private int durationSeconds = 30;
    private int remaining = 30;
    private long startNanos;           // time when the first key was pressed
    private Timeline timer;

    // ---------- Screen controls ----------
    private final Label timeValue = new Label("30s");
    private final Label wpmValue = new Label("0");
    private final Label accuracyValue = new Label("100%");
    private final Label errorsValue = new Label("0");
    private final Label bestValue = new Label("-");
    private final TextFlow passageFlow = new TextFlow();
    private final TextField input = new TextField();
    private final ProgressBar progressBar = new ProgressBar(1.0);
    private final Label messageLabel = new Label();
    private final HBox resultBanner = new HBox(14);          // shown only after a test is finished
    private final Label ratingBadge = new Label();
    private final Label resultText = new Label();
    private final ComboBox<String> durationBox =
            new ComboBox<>(FXCollections.observableArrayList("15 sec", "30 sec", "60 sec"));
    private final Label statusLabel = new Label();
    private final NumberAxis xAxis = new NumberAxis(1, 2, 1);
    private final NumberAxis yAxis = new NumberAxis();
    private final LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
    private String cssUri;

    @Override
    public void start(Stage stage) {
        prepareStyleSheet();
        loadPassages();
        loadHistory();

        // ---------- Header ----------
        Label title = new Label("Typing Speed Test");
        title.getStyleClass().add("header-title");
        Label subtitle = new Label("Measure your typing speed and accuracy  |  Track your progress");
        subtitle.getStyleClass().add("header-sub");
        VBox header = new VBox(2, title, subtitle);
        header.getStyleClass().add("header");

        // ---------- Five summary cards ----------
        HBox statsRow = new HBox(14,
                statCard("TIME LEFT", timeValue, "#f4f4f5"),
                statCard("SPEED (WPM)", wpmValue, "#c084fc"),
                statCard("ACCURACY", accuracyValue, "#34d399"),
                statCard("ERRORS", errorsValue, "#fb7185"),
                statCard("BEST WPM", bestValue, "#fbbf24"));
        statsRow.setPadding(new Insets(14, 16, 2, 16));
        VBox top = new VBox(header, statsRow);

        // ---------- Typing card (left / centre) ----------
        durationBox.setValue("30 sec");
        durationBox.setOnAction(e -> {
            // "30 sec" -> split at the space -> "30" -> number 30
            durationSeconds = Integer.parseInt(durationBox.getValue().split(" ")[0]);
            newTest();
        });
        Button restartBtn = new Button("New Test");
        restartBtn.getStyleClass().add("btn-primary");
        restartBtn.setOnAction(e -> newTest());
        HBox controls = new HBox(10, new Label("Duration:"), durationBox, restartBtn);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox passageBox = new VBox(passageFlow);
        passageBox.getStyleClass().add("passage-box");
        passageBox.setMinHeight(230);

        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(10);
        input.setPromptText("Click here and start typing the text above...");
        input.getStyleClass().add("typing-input");
        // WHY TextFormatter: it can reject a change BEFORE it reaches the text box.
        //  1) The user can never type more letters than the passage has.
        //  2) Pasting is blocked (a paste adds many characters at once), so nobody can
        //     cheat by copying the passage. Backspace is still allowed.
        input.setTextFormatter(new TextFormatter<String>(change -> {
            boolean tooLong = change.getControlNewText().length() > passage.length();
            boolean pasted = change.getText().length() > 1;
            return (tooLong || pasted) ? null : change;
        }));
        // WHY a listener on textProperty and not a key-pressed event: the text property also
        // changes for Backspace and Paste, and it always holds the complete current text.
        input.textProperty().addListener((obs, oldText, newText) -> onTyping(newText));
        messageLabel.getStyleClass().add("message");
        resultText.getStyleClass().add("result-text");
        resultBanner.getChildren().addAll(ratingBadge, resultText);
        resultBanner.getStyleClass().add("result-banner");
        resultBanner.setAlignment(Pos.CENTER_LEFT);
        resultBanner.setVisible(false);
        resultBanner.setManaged(false);      // takes no space while hidden

        Label typingTitle = new Label("Type the text below");
        typingTitle.getStyleClass().add("card-title");
        HBox legend = new HBox(18,
                legendItem("Correct", "#34d399"), legendItem("Wrong", "#fb7185"),
                legendItem("Next letter", "#fbbf24"), legendItem("Not typed", "#a1a1aa"));
        Region legendSpacer = new Region();
        HBox.setHgrow(legendSpacer, Priority.ALWAYS);
        Label escHint = new Label("Esc = new test");
        escHint.getStyleClass().add("hint");
        legend.getChildren().addAll(legendSpacer, escHint);
        VBox typingCard = new VBox(12, typingTitle, controls, passageBox, progressBar, input,
                messageLabel, resultBanner, legend);
        typingCard.getStyleClass().add("card");
        HBox.setHgrow(typingCard, Priority.ALWAYS);

        // ---------- History table + chart (right) ----------
        TableView<TypingResult> table = new TableView<>(history);
        table.setPlaceholder(new Label("No tests yet. Finish a test to see it here."));
        TableColumn<TypingResult, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(105);
        TableColumn<TypingResult, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDuration() + "s"));
        timeCol.setPrefWidth(48);
        TableColumn<TypingResult, String> wpmCol = new TableColumn<>("WPM");
        wpmCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getWpm())));
        wpmCol.setPrefWidth(55);
        TableColumn<TypingResult, String> accCol = new TableColumn<>("Acc %");
        accCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getAccuracy())));
        accCol.setPrefWidth(58);
        TableColumn<TypingResult, Number> errCol = new TableColumn<>("Err");
        errCol.setCellValueFactory(new PropertyValueFactory<>("errors"));
        errCol.setPrefWidth(42);
        TableColumn<TypingResult, String> rateCol = new TableColumn<>("Rating");
        rateCol.setCellValueFactory(new PropertyValueFactory<>("rating"));
        rateCol.setPrefWidth(70);
        // WHY a cell factory: PropertyValueFactory only supplies the text. To colour the
        // text we must control how the cell is drawn.
        rateCol.setCellFactory(col -> new TableCell<TypingResult, String>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(value);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: " + ratingColor(value) + ";");
                }
            }
        });
        table.getColumns().addAll(dateCol, timeCol, wpmCol, accCol, errCol, rateCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        Button clearBtn = new Button("Clear History");
        clearBtn.getStyleClass().add("btn-danger");
        clearBtn.setOnAction(e -> clearHistory());
        Label historyTitle = new Label("Test History");
        historyTitle.getStyleClass().add("card-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox historyHead = new HBox(historyTitle, spacer, clearBtn);
        historyHead.setAlignment(Pos.CENTER_LEFT);
        VBox historyCard = new VBox(10, historyHead, table);
        historyCard.getStyleClass().add("card");
        VBox.setVgrow(historyCard, Priority.ALWAYS);

        chart.setTitle("Speed Progress (last 10 tests)");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        xAxis.setLabel("Test number");
        yAxis.setLabel("WPM");
        xAxis.setMinorTickVisible(false);
        yAxis.setForceZeroInRange(false);    // let the y-axis start near the lowest speed
        chart.setPrefHeight(185);
        chart.setMinHeight(185);
        VBox chartCard = new VBox(chart);
        chartCard.getStyleClass().add("card");

        VBox rightCol = new VBox(14, historyCard, chartCard);
        rightCol.setPrefWidth(440);
        rightCol.setMinWidth(440);

        HBox center = new HBox(14, typingCard, rightCol);
        center.setPadding(new Insets(12, 14, 12, 14));

        // ---------- Status bar ----------
        statusLabel.getStyleClass().add("status-text");
        HBox statusBar = new HBox(statusLabel);
        statusBar.getStyleClass().add("status-bar");

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(center);
        root.setBottom(statusBar);

        Scene scene = new Scene(root, 1200, 690);
        if (cssUri != null) scene.getStylesheets().add(cssUri);
        // WHY a filter on the Scene: the text box would otherwise swallow the key press.
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                newTest();
                e.consume();
            }
        });
        stage.setTitle("Typing Speed Test");
        stage.setScene(scene);
        stage.setMinWidth(1050);
        stage.setMinHeight(640);
        stage.show();

        refreshBest();
        refreshChart();
        newTest();
        setStatus("Ready. " + history.size() + " previous test(s) loaded from " + RESULTS_FILE + ".");
    }

    // =====================================================================
    //  TEST LOGIC
    // =====================================================================

    // Prepares a fresh test with a new random passage.
    private void newTest() {
        if (timer != null) timer.stop();
        running = false;
        finished = false;
        remaining = durationSeconds;
        passage = passages.get(random.nextInt(passages.size()));
        input.setDisable(false);
        input.clear();
        timeValue.setText(durationSeconds + "s");
        wpmValue.setText("0");
        accuracyValue.setText("100%");
        errorsValue.setText("0");
        progressBar.setProgress(1.0);
        messageLabel.setText("The timer starts when you press the first key.");
        resultBanner.setVisible(false);
        resultBanner.setManaged(false);
        drawPassage("");
        input.requestFocus();
    }

    // Called every time the text in the input box changes.
    private void onTyping(String typed) {
        if (finished) return;
        if (!running && !typed.isEmpty()) startTest();
        drawPassage(typed);
        updateLiveStats(typed);
        if (typed.length() == passage.length()) finishTest(typed);   // whole text typed
    }

    private void startTest() {
        running = true;
        startNanos = System.nanoTime();
        // WHY Timeline and not Thread.sleep: a Timeline runs on the JavaFX thread, so it can
        // change labels safely. Changing the screen from another Thread would give an error.
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
        messageLabel.setText("Go!");
    }

    // Runs once every second while the test is running.
    private void tick() {
        remaining--;
        timeValue.setText(Math.max(remaining, 0) + "s");
        progressBar.setProgress(Math.max(remaining, 0) / (double) durationSeconds);
        updateLiveStats(input.getText());
        if (remaining <= 0) finishTest(input.getText());
    }

    private void finishTest(String typed) {
        if (finished) return;
        finished = true;
        running = false;
        if (timer != null) timer.stop();
        input.setDisable(true);

        int correct = countCorrect(typed);
        int errors = typed.length() - correct;
        double wpm = calculateWpm(correct, elapsedSeconds());
        double accuracy = typed.isEmpty() ? 0 : correct * 100.0 / typed.length();

        TypingResult result = new TypingResult(TypingResult.now(), durationSeconds, wpm, accuracy, errors);
        history.add(0, result);          // newest result on top of the table
        appendToFile(result);            // save to results.csv
        refreshBest();
        refreshChart();

        wpmValue.setText(String.format("%.0f", wpm));
        accuracyValue.setText(String.format("%.1f%%", accuracy));
        errorsValue.setText(String.valueOf(errors));
        ratingBadge.setText(result.getRating().toUpperCase());
        ratingBadge.setStyle("-fx-background-color: " + ratingColor(result.getRating())
                + "; -fx-text-fill: #18181b; -fx-font-weight: bold; -fx-background-radius: 4; -fx-padding: 4 12 4 12;");
        resultText.setText(String.format("%.1f WPM    |    %.1f%% accuracy    |    %d errors", wpm, accuracy, errors));
        resultBanner.setVisible(true);
        resultBanner.setManaged(true);
        messageLabel.setText("Test complete. Press New Test or Esc to try again.");
        setStatus("Result saved to " + RESULTS_FILE + ". Press New Test to try again.");
    }

    // How many typed characters match the passage at the same position.
    private int countCorrect(String typed) {
        int correct = 0;
        for (int i = 0; i < typed.length(); i++) {
            if (typed.charAt(i) == passage.charAt(i)) correct++;
        }
        return correct;
    }

    // Standard formula: 5 characters = 1 word.
    // WHY only correct characters are counted: otherwise a person could press random
    // keys very fast and get a high speed.
    private double calculateWpm(int correctChars, double seconds) {
        return (correctChars / 5.0) / (seconds / 60.0);
    }

    private double elapsedSeconds() {
        double s = (System.nanoTime() - startNanos) / 1_000_000_000.0;
        if (s > durationSeconds) s = durationSeconds;
        if (s < 1) s = 1;     // avoids a huge speed in the first fraction of a second
        return s;
    }

    private void updateLiveStats(String typed) {
        int correct = countCorrect(typed);
        int errors = typed.length() - correct;
        double accuracy = typed.isEmpty() ? 100 : correct * 100.0 / typed.length();
        wpmValue.setText(String.format("%.0f", running ? calculateWpm(correct, elapsedSeconds()) : 0));
        accuracyValue.setText(String.format("%.1f%%", accuracy));
        errorsValue.setText(String.valueOf(errors));
    }

    // Shows the passage with every character coloured:
    // green = correct, red = wrong, yellow = next character, grey = not typed yet.
    // WHY one Text node per character: each character needs its own colour.
    private void drawPassage(String typed) {
        passageFlow.getChildren().clear();
        Font font = Font.font("Consolas", 24);
        for (int i = 0; i < passage.length(); i++) {
            Text t = new Text(String.valueOf(passage.charAt(i)));
            t.setFont(font);
            if (i < typed.length()) {
                boolean ok = typed.charAt(i) == passage.charAt(i);
                t.setFill(Color.web(ok ? "#34d399" : "#fb7185"));
                t.setUnderline(!ok);          // underline makes a wrong space visible
            } else if (i == typed.length()) {
                t.setFill(Color.web("#fbbf24"));
                t.setUnderline(true);
            } else {
                t.setFill(Color.web("#a1a1aa"));
            }
            passageFlow.getChildren().add(t);
        }
    }

    // =====================================================================
    //  SCREEN HELPERS
    // =====================================================================

    private VBox statCard(String title, Label value, String color) {
        Label t = new Label(title);
        t.getStyleClass().add("stat-title");
        value.getStyleClass().add("stat-value");
        value.setStyle("-fx-text-fill: " + color + ";");    // the number carries the colour
        VBox card = new VBox(4, t, value);
        card.getStyleClass().addAll("card", "stat-card");
        card.setPrefWidth(200);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private String ratingColor(String rating) {
        switch (rating) {
            case "Beginner": return "#fb7185";
            case "Average":  return "#fbbf24";
            case "Good":     return "#34d399";
            case "Fast":     return "#2dd4bf";
            default:         return "#c084fc";     // Expert
        }
    }

    private Label legendItem(String text, String color) {
        Label l = new Label("A  " + text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");
        return l;
    }

    private void refreshBest() {
        double best = 0;
        for (TypingResult r : history) if (r.getWpm() > best) best = r.getWpm();
        bestValue.setText(history.isEmpty() ? "-" : String.format("%.1f", best));
    }

    // Draws the last 10 results. The history list has the newest first, so the loop runs backwards.
    private void refreshChart() {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        int count = Math.min(10, history.size());
        for (int i = 0; i < count; i++) {
            TypingResult r = history.get(count - 1 - i);
            series.getData().add(new XYChart.Data<>(i + 1, r.getWpm()));
        }
        xAxis.setAutoRanging(false);
        xAxis.setLowerBound(1);
        xAxis.setUpperBound(Math.max(2, count));
        chart.getData().clear();
        chart.getData().add(series);
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    private Alert styled(Alert a) {
        if (cssUri != null) a.getDialogPane().getStylesheets().add(cssUri);
        a.setGraphic(null);
        return a;
    }

    private void clearHistory() {
        if (history.isEmpty()) {
            setStatus("History is already empty.");
            return;
        }
        Alert confirm = styled(new Alert(Alert.AlertType.CONFIRMATION,
                "Delete all saved test results?", ButtonType.YES, ButtonType.NO));
        confirm.setHeaderText("Clear history");
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            history.clear();
            // opening a writer without APPEND empties the file
            try (BufferedWriter w = Files.newBufferedWriter(Paths.get(RESULTS_FILE))) {
                w.write("");
            } catch (IOException e) {
                setStatus("Could not clear the file: " + e.getMessage());
                return;
            }
            refreshBest();
            refreshChart();
            setStatus("History cleared.");
        }
    }

    private void prepareStyleSheet() {
        try {
            Path tmp = Files.createTempFile("typing-style", ".css");
            tmp.toFile().deleteOnExit();
            Files.writeString(tmp, CSS);
            cssUri = tmp.toUri().toString();
        } catch (IOException e) {
            cssUri = null;     // program still works with the default look
        }
    }

    // =====================================================================
    //  FILE HANDLING
    // =====================================================================

    // Reads the passages. If the file is missing it is created with the default passages.
    private void loadPassages() {
        Path path = Paths.get(PASSAGES_FILE);
        if (!Files.exists(path)) {
            try (BufferedWriter w = Files.newBufferedWriter(path)) {
                for (String p : DEFAULT_PASSAGES) {
                    w.write(p);
                    w.newLine();
                }
            } catch (IOException e) {
                System.err.println("Could not create " + PASSAGES_FILE);
            }
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.length() >= 20) passages.add(line);   // ignore blank / very short lines
            }
        } catch (IOException e) {
            System.err.println("Could not read " + PASSAGES_FILE);
        }
        if (passages.isEmpty()) {
            for (String p : DEFAULT_PASSAGES) passages.add(p);   // safety net
        }
    }

    private void loadHistory() {
        Path path = Paths.get(RESULTS_FILE);
        if (!Files.exists(path)) return;
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    history.add(0, TypingResult.fromCSV(line));   // add(0, ...) = newest first
                } catch (IllegalArgumentException e) {
                    System.err.println("Skipped bad record: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading history: " + e.getMessage());
        }
    }

    // WHY APPEND: a new result is added at the end, so old results are never rewritten.
    private void appendToFile(TypingResult r) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(RESULTS_FILE),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(r.toCSV());
            writer.newLine();
        } catch (IOException e) {
            setStatus("Could not save the result: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
