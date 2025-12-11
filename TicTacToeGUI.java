import java.awt.*;
import java.awt.event.*;
import java.util.Map;
import javax.swing.*;

public class TicTacToeGUI extends JFrame {
    private JButton[] cells = new JButton[9];
    private GameBoard board = new GameBoard();
    private AIPlayer ai;
    private char humanSymbol = 'O';
    private char aiSymbol = 'X';
    private boolean humanTurn = true;
    private JLabel statusLabel;
    private Player currentPlayer;
    private Map<String, Player> scores;
    private int difficultyLevel = 3; // 1=Easy,2=Medium,3=Hard

    // theme colors
   private final Color BG_TOP = new Color(45, 52, 54);
    private final Color BG_BOTTOM = new Color(85, 239, 196);
    private final Color BTN_COLOR = new Color(255, 192, 203);
    private final Color BTN_HOVER = new Color(244, 182, 193);
    private final Color TEXT_COLOR = Color.WHITE;

    public TicTacToeGUI() {
        super("AI Tic Tac Toe - Smart Edition");
        initPlayersAndScores();
        chooseDifficulty();
        ai = new AIPlayer(difficultyLevel);
        initUI();
        newGame();
    }

    private void chooseDifficulty() {
        String[] options = {"Easy", "Medium", "Hard"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Select Difficulty Level:",
                "Choose AI Level",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[2]);

        difficultyLevel = choice + 1; // 1–3
        if (difficultyLevel < 1 || difficultyLevel > 3) difficultyLevel = 3;
    }

    private void initPlayersAndScores() {
        scores = ScoreManager.loadScores();
        String name = JOptionPane.showInputDialog(this, "Enter your name:", "Player Name", JOptionPane.PLAIN_MESSAGE);
        if (name == null) name = "Player";
        currentPlayer = scores.getOrDefault(name, new Player(name));
    }

    private void initUI() {
        JPanel mainPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOTTOM);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel header = new JLabel("🤖 AI Tic Tac Toe", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI Black", Font.BOLD, 26));
        header.setForeground(Color.WHITE);
        mainPanel.add(header, BorderLayout.NORTH);

        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 8, 8));
        boardPanel.setOpaque(false);
        Font cellFont = new Font("Poppins", Font.BOLD, 48);
        for (int i = 0; i < 9; i++) {
            final int idx = i;
            cells[i] = new JButton("");
            cells[i].setFont(cellFont);
            cells[i].setFocusPainted(false);
            cells[i].setForeground(TEXT_COLOR);
            cells[i].setBackground(BTN_COLOR);
            cells[i].setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            cells[i].setOpaque(true);
            cells[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            cells[i].addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    if (cells[idx].isEnabled()) cells[idx].setBackground(BTN_HOVER);
                }
                public void mouseExited(MouseEvent e) {
                    if (cells[idx].isEnabled()) cells[idx].setBackground(BTN_COLOR);
                }
            });
            cells[i].addActionListener(e -> {
                if (humanTurn && board.isEmpty(idx)) {
                    doHumanMove(idx);
                }
            });
            boardPanel.add(cells[i]);
        }

        mainPanel.add(boardPanel, BorderLayout.CENTER);

        statusLabel = new JLabel("Welcome, " + currentPlayer.getName(), SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        statusLabel.setForeground(Color.WHITE);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);

        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setOpaque(false);
        JButton newBtn = createStyledButton("🔁 New Game");
        JButton levelBtn = createStyledButton("🎮 Change Level");
        JButton saveBtn = createStyledButton("💾 Save Scores");
        JButton statsBtn = createStyledButton("📊 View Stats");

        newBtn.addActionListener(e -> newGame());
        levelBtn.addActionListener(e -> {
            chooseDifficulty();
            ai.setDifficulty(difficultyLevel);
            fancyMessage("Difficulty set to " + getLevelName());
        });
        saveBtn.addActionListener(e -> {
            ScoreManager.updateAndSave(scores, currentPlayer);
            fancyMessage("✅ Scores saved successfully!");
        });
        statsBtn.addActionListener(e -> showStats());

        controlPanel.add(newBtn);
        controlPanel.add(levelBtn);
        controlPanel.add(saveBtn);
        controlPanel.add(statsBtn);
        mainPanel.add(controlPanel, BorderLayout.PAGE_END);

        add(mainPanel);
        setSize(480, 540);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JButton createStyledButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(new Color(0, 184, 148));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(9, 132, 227)); }
            public void mouseExited(MouseEvent e) { b.setBackground(new Color(0, 184, 148)); }
        });
        return b;
    }

    private String getLevelName() {
        return switch (difficultyLevel) {
            case 1 -> "Easy";
            case 2 -> "Medium";
            default -> "Hard";
        };
    }

    private void newGame() {
        board.clear();
        for (JButton b : cells) {
            b.setText("");
            b.setEnabled(true);
            b.setBackground(BTN_COLOR);
        }
        humanTurn = true;
        statusLabel.setText(currentPlayer.getName() + " (" + getLevelName() + ") - Your move (X)");
    }

    private void doHumanMove(int idx) {
        if (!board.makeMove(idx, humanSymbol)) return;
        cells[idx].setText(String.valueOf(humanSymbol));
        cells[idx].setEnabled(false);
        evaluateGame();
        if (board.checkWinner() == ' ') {
            humanTurn = false;
            SwingUtilities.invokeLater(() -> doAIMove());
        }
    }

    private void doAIMove() {
        int move = ai.findBestMove(board);
        if (move >= 0) {
            board.makeMove(move, aiSymbol);
            cells[move].setText(String.valueOf(aiSymbol));
            cells[move].setEnabled(false);
            cells[move].setBackground(new Color(255, 118, 117));
        }
        evaluateGame();
        humanTurn = true;
    }

    private void evaluateGame() {
        char result = board.checkWinner();
        if (result == humanSymbol) {
            fancyMessage("🎉 You Win, " + currentPlayer.getName() + "!");
            currentPlayer.addWin();
            endGame();
        } else if (result == aiSymbol) {
            fancyMessage("🤖 AI Wins on " + getLevelName() + " level!");
            currentPlayer.addLoss();
            endGame();
        } else if (result == 'D') {
            fancyMessage("😅 It's a Draw!");
            currentPlayer.addDraw();
            endGame();
        }
        scores.put(currentPlayer.getName(), currentPlayer);
    }

    private void fancyMessage(String msg) {
        statusLabel.setText(msg);
        JOptionPane.showMessageDialog(this, msg, "Game Result", JOptionPane.INFORMATION_MESSAGE);
    }

    private void endGame() {
        for (JButton b : cells) b.setEnabled(false);
    }

    private void showStats() {
        StringBuilder sb = new StringBuilder();
        sb.append("📊 Player Stats\n\n")
          .append("Name: ").append(currentPlayer.getName()).append("\n")
          .append("Wins: ").append(currentPlayer.getWins()).append("\n")
          .append("Losses: ").append(currentPlayer.getLosses()).append("\n")
          .append("Draws: ").append(currentPlayer.getDraws()).append("\n\n");
        JOptionPane.showMessageDialog(this, sb.toString(), "Statistics", JOptionPane.PLAIN_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TicTacToeGUI().setVisible(true));
    }
}