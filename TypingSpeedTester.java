import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

public class TypingSpeedTester extends JFrame {
    private String[] sentences = {
        "Code is fun",
        "Practice makes perfect in coding",
        "Debugging is twice as hard as writing the code in the first place"
    };

    private int currentLevel = 0;
    private int timeLeft = 30;
    private Timer timer;
    private long startTime;

    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Game screen components
    private JLabel levelLabel, sentenceLabel, timerLabel, resultLabel;
    private JTextArea inputArea;
    private JButton finishButton;

    // End screen components
    private JLabel scoreboard, endLabel;

    // Stats
    private double totalWPM = 0;
    private double totalAccuracy = 0;
    private int totalMistakes = 0;
    private int levelsPlayed = 0;

    public TypingSpeedTester() {
        setTitle("Typing Speed Tester");
        setSize(1000, 700);              // Big window
        setLocationRelativeTo(null);     // Center on screen
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Start Screen
        JPanel startPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Welcome to Typing Speed Tester!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        JButton startButton = new JButton("Start Game");
        startButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        startButton.setBackground(new Color(0, 123, 255));
        startButton.setForeground(Color.WHITE);
        startButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "Game");
            loadLevel();
        });
        startPanel.add(welcomeLabel, BorderLayout.CENTER);
        startPanel.add(startButton, BorderLayout.SOUTH);

        // Game Screen
        JPanel gamePanel = new JPanel(new BorderLayout());
        JPanel topPanel = new JPanel(new GridLayout(3, 1));
        levelLabel = new JLabel("Level 1", SwingConstants.CENTER);
        levelLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        sentenceLabel = new JLabel("", SwingConstants.CENTER);
        sentenceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        timerLabel = new JLabel("Time: 30s", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        topPanel.add(levelLabel);
        topPanel.add(sentenceLabel);
        topPanel.add(timerLabel);

        inputArea = new JTextArea();
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setFont(new Font("Consolas", Font.PLAIN, 18));
        inputArea.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String typed = inputArea.getText();
                String highlighted = TypingLogic.highlight(sentences[currentLevel], typed);
                sentenceLabel.setText(highlighted);
            }
        });

        JPanel bottomPanel = new JPanel(new BorderLayout());
        finishButton = new JButton("Finish");
        finishButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        finishButton.setBackground(new Color(40, 167, 69));
        finishButton.setForeground(Color.WHITE);
        resultLabel = new JLabel("", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        bottomPanel.add(finishButton, BorderLayout.NORTH);
        bottomPanel.add(resultLabel, BorderLayout.CENTER);

        gamePanel.add(topPanel, BorderLayout.NORTH);
        gamePanel.add(new JScrollPane(inputArea), BorderLayout.CENTER);
        gamePanel.add(bottomPanel, BorderLayout.SOUTH);

        finishButton.addActionListener(e -> finishTest());

        // End Screen
        JPanel endPanel = new JPanel(new BorderLayout());
        endLabel = new JLabel("🎉 Game Over! Here’s your performance:", SwingConstants.CENTER);
        endLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        scoreboard = new JLabel("", SwingConstants.CENTER);
        scoreboard.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        JButton replayButton = new JButton("Play Again");
        replayButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        replayButton.setBackground(new Color(0, 123, 255));
        replayButton.setForeground(Color.WHITE);
        replayButton.addActionListener(e -> {
            currentLevel = 0;
            totalWPM = 0;
            totalAccuracy = 0;
            totalMistakes = 0;
            levelsPlayed = 0;
            cardLayout.show(mainPanel, "Game");
            loadLevel();
        });
        endPanel.add(endLabel, BorderLayout.NORTH);
        endPanel.add(scoreboard, BorderLayout.CENTER);
        endPanel.add(replayButton, BorderLayout.SOUTH);

        // Add panels to mainPanel
        mainPanel.add(startPanel, "Start");
        mainPanel.add(gamePanel, "Game");
        mainPanel.add(endPanel, "End");

        add(mainPanel);
        cardLayout.show(mainPanel, "Start");
    }

    private void loadLevel() {
        if (currentLevel < sentences.length) {
            sentenceLabel.setText(sentences[currentLevel]);
            levelLabel.setText("Level " + (currentLevel + 1));
            inputArea.setText("");
            resultLabel.setText("");
            timeLeft = 30;
            startTime = System.currentTimeMillis();

            if (timer != null) timer.cancel();
            timer = new Timer();
            timer.scheduleAtFixedRate(new TimerTask() {
                public void run() {
                    SwingUtilities.invokeLater(() -> {
                        timerLabel.setText("Time: " + timeLeft + "s");
                        timeLeft--;
                        if (timeLeft < 0) {
                            timer.cancel();
                            finishTest();
                        }
                    });
                }
            }, 0, 1000);
        } else {
            double avgWPM = totalWPM / levelsPlayed;
            double avgAccuracy = totalAccuracy / levelsPlayed;
            scoreboard.setText("<html>Average Speed: " + String.format("%.2f", avgWPM) + " WPM<br>"
                    + "Average Accuracy: " + String.format("%.2f", avgAccuracy) + "%<br>"
                    + "Total Mistakes: " + totalMistakes + "</html>");
            cardLayout.show(mainPanel, "End");
        }
    }

    private void finishTest() {
        if (timer != null) timer.cancel();

        long endTime = System.currentTimeMillis();
        double timeTakenSeconds = (endTime - startTime) / 1000.0;
        if (timeTakenSeconds <= 0) timeTakenSeconds = 1; // prevent Infinity WPM

        String original = sentences[currentLevel];
        String typed = inputArea.getText();

        Result result = TypingLogic.analyze(original, typed, timeTakenSeconds);

        resultLabel.setText("<html>Speed: " + String.format("%.2f", result.wpm) + " WPM<br>"
                + "Accuracy: " + String.format("%.2f", result.accuracy) + "%<br>"
                + "Mistakes: " + result.mistakes + "<br>"
                + "Missing: " + result.missing + "</html>");

        totalWPM += result.wpm;
        totalAccuracy += result.accuracy;
        totalMistakes += result.mistakes;
        levelsPlayed++;

        currentLevel++;
        if (currentLevel < sentences.length) {
            finishButton.setText("Next Level 🚀");
            // Reset listeners to avoid stacking
            for (ActionListener al : finishButton.getActionListeners()) {
                finishButton.removeActionListener(al);
            }
            finishButton.addActionListener(e -> {
                loadLevel();
                finishButton.setText("Finish");
                for (ActionListener al : finishButton.getActionListeners()) {
                    finishButton.removeActionListener(al);
                }
                finishButton.addActionListener(ev -> finishTest());
            });
        } else {
            loadLevel(); // go to End screen
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TypingSpeedTester().setVisible(true);
        });
    }
}
