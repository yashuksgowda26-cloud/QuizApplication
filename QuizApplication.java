import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class QuizApplication {

    private static final Color BG = new Color(15, 23, 42);
    private static final Color PANEL = new Color(30, 41, 59);
    private static final Color ACCENT = new Color(56, 189, 248);
    private static final Color WHITE = new Color(241, 245, 249);
    private static final Color MUTED = new Color(148, 163, 184);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(QuizApplication::createGUI);
    }

    private static void createGUI() {
        JFrame frame = new JFrame("Quiz Master");
        frame.setSize(700, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setLayout(null);
        frame.getContentPane().setBackground(BG);

        // The outer list acts as a holder so the quiz batch can be replaced
        // when the user presses Restart, while still being used inside listeners.
        final List<List<QuestionBank.Question>> quizHolder = new ArrayList<>();
        quizHolder.add(QuestionBank.getRandomBatch());

        final int[] currentQuestion = {0};
        final int[] score = {0};

        JLabel title = new JLabel("QUIZ MASTER", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(ACCENT);
        title.setBounds(170, 20, 360, 40);
        frame.add(title);

        JLabel subtitle = new JLabel("Test your Java knowledge", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        subtitle.setBounds(170, 58, 360, 22);
        frame.add(subtitle);

        JPanel quizPanel = new JPanel(null);
        quizPanel.setBackground(PANEL);
        quizPanel.setBounds(65, 105, 570, 285);
        quizPanel.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85), 1));
        frame.add(quizPanel);

        JLabel questionNo = new JLabel("", SwingConstants.CENTER);
        questionNo.setFont(new Font("Arial", Font.BOLD, 13));
        questionNo.setForeground(ACCENT);
        questionNo.setBounds(20, 15, 530, 25);
        quizPanel.add(questionNo);

        JLabel question = new JLabel("", SwingConstants.CENTER);
        question.setFont(new Font("Arial", Font.BOLD, 18));
        question.setForeground(WHITE);
        question.setBounds(25, 48, 520, 55);
        quizPanel.add(question);

        JRadioButton[] options = new JRadioButton[4];
        ButtonGroup group = new ButtonGroup();

        for (int i = 0; i < 4; i++) {
            options[i] = new JRadioButton();
            options[i].setFont(new Font("Arial", Font.PLAIN, 15));
            options[i].setForeground(WHITE);
            options[i].setBackground(PANEL);
            options[i].setFocusPainted(false);
            options[i].setBounds(65, 112 + (i * 37), 450, 30);
            group.add(options[i]);
            quizPanel.add(options[i]);
        }

        JLabel resultLabel = new JLabel("", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 22));
        resultLabel.setForeground(WHITE);
        resultLabel.setBounds(40, 120, 490, 70);
        resultLabel.setVisible(false);
        quizPanel.add(resultLabel);

        JLabel scoreLabel = new JLabel("", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 17));
        scoreLabel.setForeground(MUTED);
        scoreLabel.setBounds(40, 185, 490, 35);
        scoreLabel.setVisible(false);
        quizPanel.add(scoreLabel);

        JButton nextButton = new JButton("NEXT");
        styleButton(nextButton);
        nextButton.setBounds(250, 405, 200, 38);
        frame.add(nextButton);

        JButton restartButton = new JButton("RESTART QUIZ");
        styleButton(restartButton);
        restartButton.setBounds(250, 405, 200, 38);
        restartButton.setVisible(false);
        frame.add(restartButton);

        JLabel footer = new JLabel(
                "Random 10 questions from a bank of " + QuestionBank.getTotalQuestions(),
                SwingConstants.CENTER
        );
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setForeground(MUTED);
        footer.setBounds(100, 447, 500, 18);
        frame.add(footer);

        // Displays the question at the current index.
        Runnable loadQuestion = () -> {
            List<QuestionBank.Question> quizQuestions = quizHolder.get(0);
            int index = currentQuestion[0];

            QuestionBank.Question q = quizQuestions.get(index);
            questionNo.setText("QUESTION " + (index + 1) + " OF " + quizQuestions.size());
            question.setText("<html><div style='text-align:center;width:500px;'>"
                    + q.text + "</div></html>");

            for (int i = 0; i < 4; i++) {
                options[i].setText(q.options[i]);
                options[i].setVisible(true);
            }

            group.clearSelection();
            questionNo.setVisible(true);
            question.setVisible(true);
            resultLabel.setVisible(false);
            scoreLabel.setVisible(false);
        };

        loadQuestion.run();

        nextButton.addActionListener(e -> {
            int selected = -1;

            for (int i = 0; i < options.length; i++) {
                if (options[i].isSelected()) {
                    selected = i;
                    break;
                }
            }

            if (selected == -1) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Please select an answer first.",
                        "No option selected",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            QuestionBank.Question current = quizHolder.get(0).get(currentQuestion[0]);

            if (selected == current.correctAnswer) {
                score[0]++;
            }

            currentQuestion[0]++;

            if (currentQuestion[0] < quizHolder.get(0).size()) {
                loadQuestion.run();
            } else {
                questionNo.setVisible(false);
                question.setVisible(false);

                for (JRadioButton option : options) {
                    option.setVisible(false);
                }

                resultLabel.setText("Quiz Completed!");
                resultLabel.setVisible(true);

                scoreLabel.setText("Your score: " + score[0] + " / "
                        + quizHolder.get(0).size());
                scoreLabel.setVisible(true);

                nextButton.setVisible(false);
                restartButton.setVisible(true);
            }
        });

        restartButton.addActionListener(e -> {
            // Get a fresh random set of 10 questions from the 50-question bank.
            quizHolder.set(0, QuestionBank.getRandomBatch());
            currentQuestion[0] = 0;
            score[0] = 0;

            nextButton.setVisible(true);
            restartButton.setVisible(false);
            loadQuestion.run();
        });

        frame.setVisible(true);
    }

    private static void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(BG);
        button.setBackground(ACCENT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
