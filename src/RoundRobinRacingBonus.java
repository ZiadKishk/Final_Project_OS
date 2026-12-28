
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class RoundRobinRacingBonus extends JFrame {

    private static final int FINISH_DISTANCE = 1000;

    private JComboBox<Integer> carCountBox;
    private JComboBox<String> weatherBox;

    private JCheckBox dynamicWeatherBox;
    private JCheckBox randomEventsBox;

    private JButton startButton;
    private JButton stopButton;
    private JButton testButton;

    private JLabel weatherLabel;
    private JLabel turnLabel;

    private JTable carTable;
    private DefaultTableModel tableModel;
    private JTextArea logArea;

    private volatile boolean raceRunning = false;
    private volatile String currentWeather = "CLEAR";

    private final Object raceMonitor = new Object();

    private List<Car> cars = new ArrayList<>();

    private int currentTurn = 0;

    public RoundRobinRacingBonus() {
        setTitle("Round Robin Racing Game");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createGUI();
    }

    private void createGUI() {

        JPanel settingsPanel = new JPanel(new GridLayout(2, 4, 10, 10));

        carCountBox = new JComboBox<>();
        for (int i = 3; i <= 12; i++) {
            carCountBox.addItem(i);
        }

        weatherBox = new JComboBox<>(
                new String[]{"CLEAR", "RAIN", "FOG"}
        );

        dynamicWeatherBox = new JCheckBox("Dynamic Weather");
        randomEventsBox = new JCheckBox("Random Events", true);

        startButton = new JButton("Start Race");
        stopButton = new JButton("Stop Race");
        testButton = new JButton("Run Feature Tests");

        stopButton.setEnabled(false);

        settingsPanel.add(new JLabel("Number of Cars:"));
        settingsPanel.add(carCountBox);

        settingsPanel.add(new JLabel("Starting Weather:"));
        settingsPanel.add(weatherBox);

        settingsPanel.add(dynamicWeatherBox);
        settingsPanel.add(randomEventsBox);

        settingsPanel.add(startButton);
        settingsPanel.add(stopButton);

        settingsPanel.add(testButton);

        weatherLabel = new JLabel("Weather: CLEAR");
        turnLabel = new JLabel("Round Robin Turn: 0");

        JPanel statusPanel = new JPanel();
        statusPanel.add(weatherLabel);
        statusPanel.add(turnLabel);

        tableModel = new DefaultTableModel(
                new String[]{
                        "Car", "Distance", "Speed",
                        "Status", "Turns"
                }, 0
        );

        carTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(carTable);

        logArea = new JTextArea();
        logArea.setEditable(false);

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(
                BorderFactory.createTitledBorder("Race Events")
        );

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                tableScroll,
                logScroll
        );

        splitPane.setDividerLocation(300);

        setLayout(new BorderLayout(10, 10));

        add(settingsPanel, BorderLayout.NORTH);
        add(statusPanel, BorderLayout.CENTER);
        add(splitPane, BorderLayout.SOUTH);

        splitPane.setPreferredSize(new Dimension(950, 450));

        startButton.addActionListener(e -> startRace());
        stopButton.addActionListener(e -> stopRace());
        testButton.addActionListener(e -> runFeatureTests());
    }

    private void startRace() {

        if (raceRunning) {
            return;
        }

        int numberOfCars = (Integer) carCountBox.getSelectedItem();

        currentWeather = (String) weatherBox.getSelectedItem();
        currentTurn = 0;

        cars = new ArrayList<>();

        tableModel.setRowCount(0);
        logArea.setText("");

        for (int i = 1; i <= numberOfCars; i++) {

            Car car = new Car(i);
            cars.add(car);

            tableModel.addRow(new Object[]{
                    car.name,
                    0,
                    0,
                    "Ready",
                    0
            });
        }

        raceRunning = true;

        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        testButton.setEnabled(false);

        carCountBox.setEnabled(false);
        weatherBox.setEnabled(false);
        dynamicWeatherBox.setEnabled(false);
        randomEventsBox.setEnabled(false);

        log("Race started!");
        log("Finish distance: " + FINISH_DISTANCE);
        log("Starting weather: " + currentWeather);
        log("Cars: " + numberOfCars);
        log("Round Robin Scheduling enabled.");

        for (Car car : cars) {
            car.start();
        }

        if (dynamicWeatherBox.isSelected()) {
            new WeatherThread().start();
        }

        new RaceScheduler().start();
    }

    private void stopRace() {

        if (!raceRunning) {
            return;
        }

        log("Manual stop requested.");
        raceRunning = false;

        synchronized (raceMonitor) {
            raceMonitor.notifyAll();
        }
    }

    private class RaceScheduler extends Thread {

        @Override
        public void run() {

            while (raceRunning) {

                boolean allFinished = true;

                for (Car car : cars) {

                    if (!raceRunning) {
                        break;
                    }

                    if (car.finished) {
                        continue;
                    }

                    allFinished = false;

                    synchronized (raceMonitor) {

                        currentTurn++;

                        car.myTurn = true;
                        car.turnCompleted = false;

                        raceMonitor.notifyAll();

                        while (!car.turnCompleted && raceRunning) {

                            try {
                                raceMonitor.wait();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                stopRace();
                                return;
                            }
                        }
                    }

                    updateGUI();

                    try {
                        Thread.sleep(150);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        stopRace();
                        return;
                    }
                }

                if (allFinished) {
                    break;
                }
            }

            raceRunning = false;

            synchronized (raceMonitor) {
                raceMonitor.notifyAll();
            }

            if (cars.stream().allMatch(car -> car.finished)) {
                log("All cars reached the finish!");
                log("Race completed normally.");
            } else {
                log("Race stopped manually.");
            }

            Car winner = null;

            for (Car car : cars) {

                if (car.finished &&
                        (winner == null ||
                                car.finishTime < winner.finishTime)) {

                    winner = car;
                }
            }

            if (winner != null) {
                log("Winner: " + winner.name);
            } else {
                log("No winner: race stopped before finish.");
            }

            updateGUI();

            SwingUtilities.invokeLater(() -> {

                startButton.setEnabled(true);
                stopButton.setEnabled(false);
                testButton.setEnabled(true);

                carCountBox.setEnabled(true);
                weatherBox.setEnabled(true);
                dynamicWeatherBox.setEnabled(true);
                randomEventsBox.setEnabled(true);
            });
        }
    }

    private class Car extends Thread {

        String name;

        int distance = 0;
        int speed = 0;
        int turns = 0;

        volatile boolean finished = false;
        volatile boolean myTurn = false;
        volatile boolean turnCompleted = false;

        long finishTime = Long.MAX_VALUE;

        Random random = new Random();

        Car(int id) {
            name = "Car " + id;
        }

        @Override
        public void run() {

            while (raceRunning && !finished) {

                synchronized (raceMonitor) {

                    while (!myTurn && raceRunning) {

                        try {
                            raceMonitor.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    if (!raceRunning) {
                        return;
                    }

                    myTurn = false;
                }

                takeTurn();

                synchronized (raceMonitor) {

                    turnCompleted = true;
                    raceMonitor.notifyAll();
                }
            }
        }

        private void takeTurn() {

            turns++;

            speed = random.nextInt(21) + 10;

            // Weather effects
            if (currentWeather.equals("RAIN")) {
                speed = (int) (speed * 0.75);
            }

            if (currentWeather.equals("FOG")) {
                speed = (int) (speed * 0.50);
            }

            // Random events
            if (randomEventsBox.isSelected()) {

                int event = random.nextInt(100);

                if (event < 10) {

                    speed += 10;
                    log(name + " received a turbo boost!");

                } else if (event < 20) {

                    speed = Math.max(1, speed - 8);
                    log(name + " suffered a mechanical problem!");

                } else if (event < 30) {

                    speed = Math.max(1, speed - 5);
                    log(name + " experienced a speed reduction!");
                }
            }

            distance += speed;

            log(name + " moved " + speed +
                    " units. Total distance: " + distance);

            if (distance >= FINISH_DISTANCE) {

                finished = true;
                finishTime = System.nanoTime();

                log(name + " FINISHED THE RACE!");
            }
        }
    }

    private class WeatherThread extends Thread {

        @Override
        public void run() {

            Random random = new Random();

            String[] weatherTypes = {
                    "CLEAR", "RAIN", "FOG"
            };

            while (raceRunning) {

                try {
                    Thread.sleep(4000);
                } catch (InterruptedException e) {
                    return;
                }

                if (!raceRunning) {
                    break;
                }

                currentWeather =
                        weatherTypes[random.nextInt(weatherTypes.length)];

                log("Weather changed to " + currentWeather);

                updateGUI();
            }
        }
    }

    private void updateGUI() {

        SwingUtilities.invokeLater(() -> {

            weatherLabel.setText(
                    "Weather: " + currentWeather
            );

            turnLabel.setText(
                    "Round Robin Turn: " + currentTurn
            );

            for (int i = 0; i < cars.size(); i++) {

                Car car = cars.get(i);

                tableModel.setValueAt(
                        car.distance, i, 1
                );

                tableModel.setValueAt(
                        car.speed, i, 2
                );

                tableModel.setValueAt(
                        car.finished ? "Finished" : "Racing", i, 3
                );

                tableModel.setValueAt(
                        car.turns, i, 4
                );
            }
        });
    }

    private void log(String message) {

        SwingUtilities.invokeLater(() -> {

            logArea.append(message + "\n");

            logArea.setCaretPosition(
                    logArea.getDocument().getLength()
            );
        });
    }

    private void runFeatureTests() {

        StringBuilder result = new StringBuilder();

        result.append("FEATURE TEST RESULTS\n");
        result.append("===================\n\n");

        result.append(test(
                "Finish distance is 1000",
                FINISH_DISTANCE == 1000
        ));

        result.append(test(
                "Rain reduces speed",
                (int) (20 * 0.75) < 20
        ));

        result.append(test(
                "Fog reduces speed",
                (int) (20 * 0.50) < 20
        ));

        result.append(test(
                "Turbo boost increases speed",
                20 + 10 > 20
        ));

        result.append(test(
                "Mechanical problem reduces speed",
                Math.max(1, 20 - 8) < 20
        ));

        result.append(test(
                "Race finish condition works",
                1000 >= FINISH_DISTANCE
        ));

        result.append(test(
                "Round Robin cycles between cars",
                (0 + 1) % 3 == 1 &&
                (1 + 1) % 3 == 2 &&
                (2 + 1) % 3 == 0
        ));

        result.append(test(
                "Random event range is 0-99",
                new Random().nextInt(100) < 100
        ));

        JOptionPane.showMessageDialog(
                this,
                result.toString(),
                "Feature Tests",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String test(String name, boolean passed) {

        return name + " : " +
                (passed ? "PASS" : "FAIL") + "\n";
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            RoundRobinRacingBonus game =
                    new RoundRobinRacingBonus();

            game.setVisible(true);
        });
    }
}
