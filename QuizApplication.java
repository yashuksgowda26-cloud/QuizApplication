import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Quiz Master: a modern, custom-painted Swing quiz with instant explanations and a mistake review screen. */
public class QuizApplication {
    // ---- Palette ----
    private static final Color BG_TOP = new Color(9, 13, 28);
    private static final Color BG_BOTTOM = new Color(26, 20, 60);
    private static final Color CARD = new Color(22, 29, 55);
    private static final Color CARD_BORDER = new Color(46, 56, 94);
    private static final Color OPTION = new Color(31, 40, 72);
    private static final Color OPTION_HOVER = new Color(40, 51, 92);
    private static final Color INPUT_BG = new Color(14, 20, 40);
    private static final Color ACCENT = new Color(99, 102, 241);
    private static final Color ACCENT_2 = new Color(168, 85, 247);
    private static final Color TEXT = new Color(240, 243, 255);
    private static final Color MUTED = new Color(148, 160, 196);
    private static final Color GOOD = new Color(34, 197, 94);
    private static final Color BAD = new Color(244, 63, 94);

    private static final String FAMILY = pickFamily();

    private static class WrongAttempt {
        final int questionNumber;
        final QuestionBank.Question question;
        final int chosenIndex;

        WrongAttempt(int questionNumber, QuestionBank.Question question, int chosenIndex) {
            this.questionNumber = questionNumber;
            this.question = question;
            this.chosenIndex = chosenIndex;
        }
    }

    // ---- State ----
    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel cardPanel;

    private RoundPanel nameBox;
    private JTextField nameField;
    private JLabel nameError;

    private JLabel greetingLabel, progressLabel, scoreLabel, feedbackLabel, explanationLabel;
    private ProgressTrack progressTrack;
    private JTextArea questionArea;
    private final OptionCard[] optionCards = new OptionCard[4];
    private GradientButton nextButton;

    private ScoreRing ring;
    private JLabel resultTitle, resultSub, valCorrect, valWrong, valPercent;
    private GradientButton reviewButton;

    private JLabel reviewHeaderSub;
    private JPanel reviewListPanel;
    private JScrollPane reviewScrollPane;

    private List<QuestionBank.Question> quizQuestions;
    private final List<WrongAttempt> wrongAttempts = new ArrayList<>();
    private String playerName = "";
    private int questionIndex, score;
    private boolean answered, inQuiz;

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> new QuizApplication().show());
    }

    // ================= Window =================

    private void show() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }

        frame = new JFrame("Quiz Master");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(920, 720);
        frame.setMinimumSize(new Dimension(800, 680));
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);
        cardPanel.setFocusable(true);
        cardPanel.add(createWelcomeScreen(), "welcome");
        cardPanel.add(createQuizScreen(), "quiz");
        cardPanel.add(createResultsScreen(), "results");
        cardPanel.add(createReviewScreen(), "review");

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setPaint(new GradientPaint(0, 0, BG_TOP, getWidth(), getHeight(), BG_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.add(cardPanel, BorderLayout.CENTER);
        frame.setContentPane(root);
        installKeys();
        cardLayout.show(cardPanel, "welcome");
        frame.setVisible(true);
        nameField.requestFocusInWindow();
    }

    /** A/B/C/D or 1-4 pick an option; Enter goes to the next question. */
    private void installKeys() {
        JRootPane rp = frame.getRootPane();
        InputMap im = rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = rp.getActionMap();
        for (int i = 0; i < 4; i++) {
            final int option = i;
            Action pick = action(() -> inQuiz && !answered, () -> choose(option));
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_A + i, 0), "opt" + i);
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), "opt" + i);
            am.put("opt" + i, pick);
        }
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "next");
        am.put("next", action(() -> inQuiz && answered, this::next));
    }

    private static Action action(BooleanSupplier when, Runnable run) {
        return new AbstractAction() {
            @Override public boolean isEnabled() { return when.getAsBoolean(); }
            @Override public void actionPerformed(ActionEvent e) { run.run(); }
        };
    }

    // ================= Screens =================

    private JPanel createWelcomeScreen() {
        JPanel page = page();
        RoundPanel card = new RoundPanel(30, CARD, CARD_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(40, 52, 36, 52));

        LogoBadge logo = new LogoBadge();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel eyebrow = centered("JAVA FUNDAMENTALS", 12, Font.BOLD, ACCENT);
        JLabel title = centered("Quiz Master", 38, Font.BOLD, TEXT);
        JLabel desc = centered("Ten questions. Instant explanations. Review what you missed.", 15, Font.PLAIN, MUTED);

        nameField = new JTextField(20) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                super.paintComponent(g2);
                if (getText().isEmpty()) {
                    g2.setColor(new Color(104, 116, 156));
                    g2.setFont(getFont());
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("Enter your name", getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                }
                g2.dispose();
            }
        };
        nameField.setOpaque(false);
        nameField.setBorder(new EmptyBorder(0, 0, 0, 0));
        nameField.setFont(font(Font.PLAIN, 16));
        nameField.setForeground(TEXT);
        nameField.setCaretColor(TEXT);
        nameField.addActionListener(e -> startQuiz());
        nameField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { nameBox.setStroke(ACCENT); }
            @Override public void focusLost(FocusEvent e) { nameBox.setStroke(CARD_BORDER); }
        });
        nameBox = new RoundPanel(14, INPUT_BG, CARD_BORDER);
        nameBox.setLayout(new BorderLayout());
        nameBox.setBorder(new EmptyBorder(0, 16, 0, 16));
        nameBox.setPreferredSize(new Dimension(300, 48));
        nameBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        nameBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameBox.add(nameField, BorderLayout.CENTER);

        nameError = centered(" ", 12, Font.PLAIN, BAD);

        GradientButton start = new GradientButton("START QUIZ", false);
        start.setAlignmentX(Component.CENTER_ALIGNMENT);
        start.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        start.addActionListener(e -> startQuiz());

        JLabel foot = centered("10 QUESTIONS  •  " + QuestionBank.getTotalQuestions() + " IN THE BANK  •  NO SAVED DATA", 11, Font.BOLD, new Color(104, 116, 156));

        card.add(Box.createRigidArea(new Dimension(420, 0)));
        card.add(logo); card.add(Box.createVerticalStrut(18));
        card.add(eyebrow); card.add(Box.createVerticalStrut(6));
        card.add(title); card.add(Box.createVerticalStrut(8));
        card.add(desc); card.add(Box.createVerticalStrut(30));
        card.add(nameBox); card.add(Box.createVerticalStrut(6));
        card.add(nameError); card.add(Box.createVerticalStrut(12));
        card.add(start); card.add(Box.createVerticalStrut(22));
        card.add(foot);
        page.add(card);
        return page;
    }

    private JPanel createQuizScreen() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(26, 64, 26, 64));

        // Top: greeting + score chip, then progress
        greetingLabel = label("", 16, Font.BOLD, TEXT);
        scoreLabel = label("SCORE  0", 12, Font.BOLD, TEXT);
        RoundPanel scoreChip = new RoundPanel(20, OPTION, CARD_BORDER);
        scoreChip.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        scoreChip.setBorder(new EmptyBorder(7, 16, 7, 16));
        scoreChip.add(scoreLabel);
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(greetingLabel, BorderLayout.WEST);
        row.add(scoreChip, BorderLayout.EAST);

        progressTrack = new ProgressTrack();
        progressLabel = label("", 12, Font.BOLD, ACCENT);
        JPanel progressRow = new JPanel(new BorderLayout(14, 0));
        progressRow.setOpaque(false);
        progressRow.add(progressTrack, BorderLayout.CENTER);
        progressRow.add(progressLabel, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(row, BorderLayout.NORTH);
        top.add(progressRow, BorderLayout.SOUTH);

        // Centre: question + options
        RoundPanel card = new RoundPanel(26, CARD, CARD_BORDER);
        card.setLayout(new BorderLayout(0, 20));
        card.setBorder(new EmptyBorder(26, 32, 26, 32));

        questionArea = new JTextArea(2, 20) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        questionArea.setEditable(false);
        questionArea.setFocusable(false);
        questionArea.setOpaque(false);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setBorder(new EmptyBorder(0, 0, 0, 0));
        questionArea.setFont(font(Font.BOLD, 21));
        questionArea.setForeground(TEXT);
        card.add(questionArea, BorderLayout.NORTH);

        JPanel choices = new JPanel(new GridLayout(4, 1, 0, 11));
        choices.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            final int option = i;
            OptionCard oc = new OptionCard(String.valueOf((char) ('A' + i)));
            oc.addActionListener(e -> choose(option));
            optionCards[i] = oc;
            choices.add(oc);
        }
        card.add(choices, BorderLayout.CENTER);

        // Bottom: status + explanation line on the left, next button on the right
        feedbackLabel = label(" ", 14, Font.BOLD, MUTED);
        explanationLabel = label(" ", 13, Font.PLAIN, MUTED);

        JPanel feedbackStack = new JPanel();
        feedbackStack.setOpaque(false);
        feedbackStack.setLayout(new BoxLayout(feedbackStack, BoxLayout.Y_AXIS));
        feedbackStack.add(feedbackLabel);
        feedbackStack.add(Box.createVerticalStrut(3));
        feedbackStack.add(explanationLabel);

        nextButton = new GradientButton("NEXT QUESTION", false);
        nextButton.setFocusable(false);
        nextButton.addActionListener(e -> next());

        JPanel buttonWrap = new JPanel(new GridBagLayout());
        buttonWrap.setOpaque(false);
        buttonWrap.add(nextButton);

        JPanel bottom = new JPanel(new BorderLayout(16, 0));
        bottom.setOpaque(false);
        bottom.add(feedbackStack, BorderLayout.CENTER);
        bottom.add(buttonWrap, BorderLayout.EAST);

        page.add(top, BorderLayout.NORTH);
        page.add(card, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private JPanel createResultsScreen() {
        JPanel page = page();
        RoundPanel card = new RoundPanel(30, CARD, CARD_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 48, 30, 48));

        JLabel eyebrow = centered("QUIZ COMPLETE", 12, Font.BOLD, ACCENT);
        ring = new ScoreRing();
        ring.setAlignmentX(Component.CENTER_ALIGNMENT);
        resultTitle = centered("", 28, Font.BOLD, TEXT);
        resultSub = centered("", 15, Font.PLAIN, MUTED);

        valCorrect = centered("0", 24, Font.BOLD, GOOD);
        valWrong = centered("0", 24, Font.BOLD, BAD);
        valPercent = centered("0%", 24, Font.BOLD, ACCENT);
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(statChip("CORRECT", valCorrect));
        stats.add(statChip("INCORRECT", valWrong));
        stats.add(statChip("ACCURACY", valPercent));
        stats.setAlignmentX(Component.CENTER_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        reviewButton = new GradientButton("REVIEW MISTAKES", false);
        reviewButton.addActionListener(e -> openReviewScreen());

        GradientButton again = new GradientButton("PLAY AGAIN", true);
        again.addActionListener(e -> beginFreshQuiz());

        GradientButton change = new GradientButton("CHANGE PLAYER", true);
        change.addActionListener(e -> {
            inQuiz = false;
            cardLayout.show(cardPanel, "welcome");
            nameField.selectAll();
            nameField.requestFocusInWindow();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(reviewButton);
        buttons.add(again);
        buttons.add(change);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        card.add(Box.createRigidArea(new Dimension(520, 0)));
        card.add(eyebrow); card.add(Box.createVerticalStrut(12));
        card.add(ring); card.add(Box.createVerticalStrut(12));
        card.add(resultTitle); card.add(Box.createVerticalStrut(6));
        card.add(resultSub); card.add(Box.createVerticalStrut(22));
        card.add(stats); card.add(Box.createVerticalStrut(26));
        card.add(buttons);
        page.add(card);
        return page;
    }

    private JPanel createReviewScreen() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(26, 56, 26, 56));

        // Header
        JPanel headerLeft = new JPanel();
        headerLeft.setOpaque(false);
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
        JLabel eyebrow = label("MISTAKE REVIEW", 12, Font.BOLD, ACCENT);
        JLabel title = label("Questions You Missed", 26, Font.BOLD, TEXT);
        reviewHeaderSub = label("", 14, Font.PLAIN, MUTED);
        headerLeft.add(eyebrow);
        headerLeft.add(Box.createVerticalStrut(4));
        headerLeft.add(title);
        headerLeft.add(Box.createVerticalStrut(2));
        headerLeft.add(reviewHeaderSub);

        GradientButton backBtn = new GradientButton("BACK TO RESULTS", true);
        backBtn.addActionListener(e -> cardLayout.show(cardPanel, "results"));
        JPanel backWrap = new JPanel(new GridBagLayout());
        backWrap.setOpaque(false);
        backWrap.add(backBtn);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(headerLeft, BorderLayout.CENTER);
        header.add(backWrap, BorderLayout.EAST);

        // Scrollable list of missed questions
        reviewListPanel = new JPanel();
        reviewListPanel.setOpaque(false);
        reviewListPanel.setLayout(new BoxLayout(reviewListPanel, BoxLayout.Y_AXIS));

        reviewScrollPane = new JScrollPane(reviewListPanel);
        reviewScrollPane.setOpaque(false);
        reviewScrollPane.getViewport().setOpaque(false);
        reviewScrollPane.setBorder(BorderFactory.createEmptyBorder());
        reviewScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Footer actions
        GradientButton playAgain = new GradientButton("PLAY AGAIN", false);
        playAgain.addActionListener(e -> beginFreshQuiz());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(playAgain);

        page.add(header, BorderLayout.NORTH);
        page.add(reviewScrollPane, BorderLayout.CENTER);
        page.add(footer, BorderLayout.SOUTH);
        return page;
    }

    private void openReviewScreen() {
        reviewListPanel.removeAll();
        reviewHeaderSub.setText(wrongAttempts.size() + " missed out of " + quizQuestions.size() + " questions — review the explanations below.");

        for (WrongAttempt attempt : wrongAttempts) {
            reviewListPanel.add(buildReviewCard(attempt));
            reviewListPanel.add(Box.createVerticalStrut(14));
        }

        reviewListPanel.revalidate();
        reviewListPanel.repaint();
        SwingUtilities.invokeLater(() -> reviewScrollPane.getVerticalScrollBar().setValue(0));
        cardLayout.show(cardPanel, "review");
    }

    private RoundPanel buildReviewCard(WrongAttempt attempt) {
        RoundPanel item = new RoundPanel(20, CARD, CARD_BORDER);
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setBorder(new EmptyBorder(18, 22, 18, 22));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        JLabel qNum = label("QUESTION " + attempt.questionNumber, 11, Font.BOLD, ACCENT);
        qNum.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel qText = label("<html><body style='width:660px'>" + escapeHtml(attempt.question.text) + "</body></html>", 16, Font.BOLD, TEXT);
        qText.setAlignmentX(Component.LEFT_ALIGNMENT);

        String wrongLetter = String.valueOf((char) ('A' + attempt.chosenIndex));
        String wrongOpt = attempt.question.options[attempt.chosenIndex];
        JLabel yourAns = label("✗  Your answer: " + wrongLetter + ") " + wrongOpt, 14, Font.BOLD, BAD);
        yourAns.setAlignmentX(Component.LEFT_ALIGNMENT);

        String rightLetter = String.valueOf((char) ('A' + attempt.question.correctAnswer));
        String rightOpt = attempt.question.options[attempt.question.correctAnswer];
        JLabel correctAns = label("✓  Correct answer: " + rightLetter + ") " + rightOpt, 14, Font.BOLD, GOOD);
        correctAns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel exp = label("<html><body style='width:660px'><i>" + escapeHtml(attempt.question.explanation) + "</i></body></html>", 13, Font.PLAIN, MUTED);
        exp.setAlignmentX(Component.LEFT_ALIGNMENT);

        item.add(qNum);
        item.add(Box.createVerticalStrut(4));
        item.add(qText);
        item.add(Box.createVerticalStrut(10));
        item.add(yourAns);
        item.add(Box.createVerticalStrut(4));
        item.add(correctAns);
        item.add(Box.createVerticalStrut(8));
        item.add(exp);
        return item;
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private RoundPanel statChip(String caption, JLabel value) {
        RoundPanel chip = new RoundPanel(16, OPTION, CARD_BORDER);
        chip.setLayout(new BoxLayout(chip, BoxLayout.Y_AXIS));
        chip.setBorder(new EmptyBorder(12, 8, 12, 8));
        JLabel cap = centered(caption, 10, Font.BOLD, MUTED);
        chip.add(value);
        chip.add(Box.createVerticalStrut(2));
        chip.add(cap);
        return chip;
    }

    // ================= Quiz flow =================

    private void startQuiz() {
        String entered = nameField.getText().trim();
        if (entered.isEmpty()) {
            nameError.setText("Please enter your name to start.");
            nameBox.setStroke(BAD);
            nameField.requestFocusInWindow();
            return;
        }
        playerName = entered;
        nameError.setText(" ");
        nameBox.setStroke(CARD_BORDER);
        beginFreshQuiz();
    }

    private void beginFreshQuiz() {
        quizQuestions = QuestionBank.getRandomBatch();
        wrongAttempts.clear();
        questionIndex = 0;
        score = 0;
        scoreLabel.setText("SCORE  0");
        progressTrack.setProgress(0, false);
        loadQuestion();
        inQuiz = true;
        cardLayout.show(cardPanel, "quiz");
        cardPanel.requestFocusInWindow();
    }

    private void loadQuestion() {
        QuestionBank.Question q = quizQuestions.get(questionIndex);
        answered = false;
        greetingLabel.setText("Good luck, " + playerName + "!");
        progressLabel.setText((questionIndex + 1) + " / " + quizQuestions.size());
        progressTrack.setProgress((double) questionIndex / quizQuestions.size(), true);
        questionArea.setText(q.text);
        for (int i = 0; i < 4; i++) {
            optionCards[i].setText(q.options[i]);
            optionCards[i].setState(OptionCard.State.NORMAL);
        }
        feedbackLabel.setText("Pick an answer  (or press A–D)");
        feedbackLabel.setForeground(MUTED);
        explanationLabel.setText(" ");
        nextButton.setText(questionIndex == quizQuestions.size() - 1 ? "SEE RESULTS" : "NEXT QUESTION");
        nextButton.setEnabled(false);
    }

    private void choose(int picked) {
        if (answered) return;
        answered = true;
        QuestionBank.Question q = quizQuestions.get(questionIndex);
        boolean correct = picked == q.correctAnswer;
        if (correct) {
            score++;
        } else {
            wrongAttempts.add(new WrongAttempt(questionIndex + 1, q, picked));
        }

        for (int i = 0; i < 4; i++) {
            if (i == q.correctAnswer) optionCards[i].setState(OptionCard.State.CORRECT);
            else if (i == picked) optionCards[i].setState(OptionCard.State.WRONG);
            else optionCards[i].setState(OptionCard.State.DIMMED);
        }
        if (correct) {
            feedbackLabel.setText("Correct! Nice one.");
            feedbackLabel.setForeground(GOOD);
        } else {
            feedbackLabel.setText("Not quite – the answer is " + (char) ('A' + q.correctAnswer) + ".");
            feedbackLabel.setForeground(BAD);
        }
        explanationLabel.setText(q.explanation);
        scoreLabel.setText("SCORE  " + score);
        progressTrack.setProgress((double) (questionIndex + 1) / quizQuestions.size(), true);
        nextButton.setEnabled(true);
    }

    private void next() {
        if (!answered) return;
        questionIndex++;
        if (questionIndex < quizQuestions.size()) loadQuestion();
        else showResults();
    }

    private void showResults() {
        inQuiz = false;
        int total = quizQuestions.size();
        int pct = (int) Math.round(score * 100.0 / total);
        String head, sub;
        if (pct == 100) { head = "Flawless"; sub = "100% accuracy — nothing to review!"; }
        else if (pct >= 90) { head = "Outstanding"; sub = "You really know your Java."; }
        else if (pct >= 70) { head = "Great job"; sub = "Solid grasp of the fundamentals."; }
        else if (pct >= 50) { head = "Good effort"; sub = "Review your missed questions to lock it in."; }
        else { head = "Keep practicing"; sub = "Check the review screen to learn from each miss."; }
        resultTitle.setText(head + ", " + playerName + "!");
        resultSub.setText(sub);
        valCorrect.setText(String.valueOf(score));
        valWrong.setText(String.valueOf(total - score));
        valPercent.setText(pct + "%");

        reviewButton.setEnabled(!wrongAttempts.isEmpty());
        reviewButton.setText(wrongAttempts.isEmpty()
                ? "NO MISTAKES"
                : "REVIEW MISTAKES (" + wrongAttempts.size() + ")");

        cardLayout.show(cardPanel, "results");
        ring.play(score, total);
    }

    // ================= Helpers =================

    private static String pickFamily() {
        java.util.Set<String> names = new java.util.HashSet<>(
                java.util.Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[] {"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Ubuntu", "Noto Sans"}) {
            if (names.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }

    private static Font font(int style, float size) { return new Font(FAMILY, style, 1).deriveFont(style, size); }

    private static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    private static JPanel page() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    private static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    private static JLabel centered(String text, int size, int style, Color color) {
        JLabel l = label(text, size, style, color);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    // ================= Custom components =================

    /** Rounded filled panel. */
    private static class RoundPanel extends JPanel {
        private final int arc;
        private final Color fill;
        private Color stroke;

        RoundPanel(int arc, Color fill, Color stroke) {
            this.arc = arc; this.fill = fill; this.stroke = stroke;
            setOpaque(false);
        }

        void setStroke(Color c) { stroke = c; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = aa(g);
            Shape s = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setColor(fill);
            g2.fill(s);
            if (stroke != null) { g2.setColor(stroke); g2.setStroke(new BasicStroke(1.2f)); g2.draw(s); }
            g2.dispose();
        }
    }

    /** Gradient call-to-action button (or an outlined "ghost" variant). */
    private static class GradientButton extends JButton {
        private final boolean ghost;
        private boolean hover;

        GradientButton(String text, boolean ghost) {
            super(text);
            this.ghost = ghost;
            setFont(font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(13, 22, 13, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = aa(g);
            int w = getWidth(), h = getHeight();
            Shape s = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 16, 16);
            Color textColor = Color.WHITE;
            if (!isEnabled()) {
                g2.setColor(new Color(44, 53, 88));
                g2.fill(s);
                textColor = new Color(118, 129, 170);
            } else if (ghost) {
                if (hover) { g2.setColor(OPTION_HOVER); g2.fill(s); }
                g2.setColor(hover ? ACCENT : CARD_BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(s);
                textColor = TEXT;
            } else {
                Color a = hover ? ACCENT.brighter() : ACCENT;
                Color b = hover ? ACCENT_2.brighter() : ACCENT_2;
                g2.setPaint(new GradientPaint(0, 0, a, w, h, b));
                g2.fill(s);
            }
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(textColor);
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** One answer choice: letter badge + text, with hover and right/wrong states. */
    private static class OptionCard extends JButton {
        enum State { NORMAL, CORRECT, WRONG, DIMMED }

        private final String letter;
        private State state = State.NORMAL;
        private boolean hover;

        OptionCard(String letter) {
            this.letter = letter;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setOpaque(false);
            setBorder(new EmptyBorder(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setState(State s) {
            state = s;
            setCursor(Cursor.getPredefinedCursor(s == State.NORMAL ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = aa(g);
            int w = getWidth(), h = getHeight();
            Color fill, stroke, badge, text = TEXT;
            float sw = 1.2f;
            switch (state) {
                case CORRECT: fill = new Color(19, 62, 58); stroke = GOOD; badge = GOOD; sw = 2f; break;
                case WRONG:   fill = new Color(74, 26, 52); stroke = BAD;  badge = BAD;  sw = 2f; break;
                case DIMMED:  fill = new Color(25, 32, 58); stroke = new Color(36, 44, 76); badge = new Color(42, 50, 84); text = MUTED; break;
                default:      fill = hover ? OPTION_HOVER : OPTION; stroke = hover ? ACCENT : CARD_BORDER; badge = hover ? ACCENT : new Color(52, 63, 110);
            }
            Shape s = new RoundRectangle2D.Float(sw / 2, sw / 2, w - sw, h - sw, 18, 18);
            g2.setColor(fill);
            g2.fill(s);
            g2.setColor(stroke);
            g2.setStroke(new BasicStroke(sw));
            g2.draw(s);

            // Letter badge
            int d = 30, bx = 16, by = (h - d) / 2;
            g2.setColor(badge);
            g2.fillOval(bx, by, d, d);
            g2.setFont(font(Font.BOLD, 14));
            FontMetrics bfm = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(letter, bx + (d - bfm.stringWidth(letter)) / 2, by + (d - bfm.getHeight()) / 2 + bfm.getAscent());

            // Text (truncated with an ellipsis if it would overflow)
            g2.setFont(font(Font.PLAIN, 16));
            FontMetrics fm = g2.getFontMetrics();
            int tx = bx + d + 16, maxW = w - tx - 56;
            String t = getText() == null ? "" : getText();
            while (fm.stringWidth(t) > maxW && t.length() > 1) t = t.substring(0, t.length() - 2) + "…";
            g2.setColor(text);
            g2.drawString(t, tx, (h - fm.getHeight()) / 2 + fm.getAscent());

            // Result icon
            int ix = w - 36, cy = h / 2;
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (state == State.CORRECT) {
                g2.setColor(GOOD);
                Path2D p = new Path2D.Float();
                p.moveTo(ix, cy); p.lineTo(ix + 6, cy + 6); p.lineTo(ix + 16, cy - 6);
                g2.draw(p);
            } else if (state == State.WRONG) {
                g2.setColor(BAD);
                g2.drawLine(ix + 1, cy - 6, ix + 13, cy + 6);
                g2.drawLine(ix + 1, cy + 6, ix + 13, cy - 6);
            }
            g2.dispose();
        }
    }

    /** Slim rounded progress bar that animates toward its target. */
    private static class ProgressTrack extends JComponent {
        private double current, target;
        private final Timer timer;

        ProgressTrack() {
            setPreferredSize(new Dimension(10, 10));
            timer = new Timer(16, e -> {
                double d = target - current;
                if (Math.abs(d) < 0.002) { current = target; ((Timer) e.getSource()).stop(); }
                else current += d * 0.2;
                repaint();
            });
        }

        void setProgress(double t, boolean animate) {
            target = t;
            if (animate) timer.start(); else { timer.stop(); current = t; repaint(); }
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = aa(g);
            int w = getWidth(), h = 10, y = (getHeight() - h) / 2;
            g2.setColor(OPTION);
            g2.fill(new RoundRectangle2D.Float(0, y, w, h, h, h));
            int fw = (int) Math.round(w * Math.max(0, Math.min(1, current)));
            if (fw > 0) {
                g2.setPaint(new GradientPaint(0, 0, ACCENT, w, 0, ACCENT_2));
                g2.fill(new RoundRectangle2D.Float(0, y, Math.max(fw, h), h, h, h));
            }
            g2.dispose();
        }
    }

    /** Animated circular score meter for the results screen. */
    private static class ScoreRing extends JComponent {
        private double pct, shown;
        private String centerText = "";
        private final Timer timer;

        ScoreRing() {
            Dimension d = new Dimension(200, 200);
            setPreferredSize(d); setMinimumSize(d); setMaximumSize(d);
            timer = new Timer(16, e -> {
                shown += 0.02;
                if (shown >= pct) { shown = pct; ((Timer) e.getSource()).stop(); }
                repaint();
            });
        }

        void play(int score, int total) {
            centerText = score + "/" + total;
            pct = total == 0 ? 0 : (double) score / total;
            shown = 0;
            repaint();
            if (pct > 0) timer.restart();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = aa(g);
            int size = Math.min(getWidth(), getHeight()) - 24;
            int x = (getWidth() - size) / 2, y = (getHeight() - size) / 2;
            float stroke = 16f;
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(OPTION);
            g2.draw(new Ellipse2D.Float(x, y, size, size));
            if (shown > 0) {
                g2.setPaint(new GradientPaint(x, y, ACCENT, x + size, y + size, ACCENT_2));
                g2.draw(new Arc2D.Double(x, y, size, size, 90, -360 * shown, Arc2D.OPEN));
            }
            g2.setFont(font(Font.BOLD, 44));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(TEXT);
            g2.drawString(centerText, (getWidth() - fm.stringWidth(centerText)) / 2, getHeight() / 2 + fm.getAscent() / 3);
            String p = Math.round(shown * 100) + "%";
            g2.setFont(font(Font.BOLD, 15));
            FontMetrics fm2 = g2.getFontMetrics();
            g2.setColor(MUTED);
            g2.drawString(p, (getWidth() - fm2.stringWidth(p)) / 2, getHeight() / 2 + fm.getAscent() / 3 + 26);
            g2.dispose();
        }
    }

    /** Gradient rounded-square logo with a question mark. */
    private static class LogoBadge extends JComponent {
        LogoBadge() {
            Dimension d = new Dimension(64, 64);
            setPreferredSize(d); setMinimumSize(d); setMaximumSize(d);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = aa(g);
            g2.setPaint(new GradientPaint(0, 0, ACCENT, getWidth(), getHeight(), ACCENT_2));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
            g2.setFont(font(Font.BOLD, 36));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString("?", (getWidth() - fm.stringWidth("?")) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}