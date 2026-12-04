import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Arrays;

public class Freedox extends JFrame {

    private final int ROWS = 7;
    private final int COLS = 9;
    private final int CELL = 70;

    private final String[] layout = {
        "#########",
        "#A  #  B#",
        "# # #  ##",
        "# #     #",
        "# ##### #",
        "#       #",
        "#########"
    };

    private char[][] maze;
    private boolean[][] visited;
    private boolean[][] deadEnd;

    // Manual Stack implementation
    private int[] stackRow = new int[100];
    private int[] stackCol = new int[100];
    private int[] direction = new int[100];

    private int top = -1;

    private int moves = 0;
    private int pushes = 0;
    private int pops = 0;

    private int spiderRow = 1;
    private int spiderCol = 1;

    private Timer gameTimer;
    private boolean running = false;
    private boolean paused = false;

    private MazePanel mazePanel;
    private StackPanel stackPanel;

    private JLabel movesValue;
    private JLabel pushValue;
    private JLabel popValue;
    private JLabel status;

    private JButton startButton;
    private JButton pauseButton;

    private final int[] dr = {-1, 0, 1, 0};
    private final int[] dc = {0, 1, 0, -1};

    private final Color BG = new Color(12, 16, 35);
    private final Color PANEL = new Color(25, 32, 60);
    private final Color CYAN = new Color(0, 230, 255);
    private final Color PURPLE = new Color(160, 90, 255);
    private final Color GREEN = new Color(30, 230, 150);
    private final Color RED = new Color(255, 75, 100);

    public Freedox() {

        setTitle("FREEDOX | The Spider Escape");
        setSize(1150, 800);
        setMinimumSize(new Dimension(1050, 750));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        createHeader();
        createMain();
        createFooter();

        resetGame();

        setVisible(true);
    }

    // HEADER
    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 15, 30)
        );

        JLabel title = new JLabel("FREEDOX");

        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(CYAN);

        JLabel subtitle = new JLabel(
            "THE SPIDER ESCAPE  |  STACK + DFS + BACKTRACKING"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(160, 175, 210));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        left.add(title);
        left.add(subtitle);

        JLabel badge = new JLabel("  ARCADE MODE  ");
        badge.setForeground(Color.WHITE);
        badge.setBackground(PURPLE);
        badge.setOpaque(true);
        badge.setFont(new Font("Arial", Font.BOLD, 13));

        header.add(left, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // MAIN CONTENT
    private void createMain() {

        JPanel main = new JPanel(new BorderLayout(20, 0));
        main.setBackground(BG);

        main.setBorder(
            BorderFactory.createEmptyBorder(10, 25, 15, 25)
        );

        // MAZE CARD
        JPanel mazeCard = createCard();

        mazeCard.setLayout(new BorderLayout());

        JLabel mazeTitle = new JLabel("  THE MAZE");
        mazeTitle.setForeground(Color.WHITE);
        mazeTitle.setFont(new Font("Arial", Font.BOLD, 20));

        mazePanel = new MazePanel();

        mazeCard.add(mazeTitle, BorderLayout.NORTH);
        mazeCard.add(mazePanel, BorderLayout.CENTER);

        main.add(mazeCard, BorderLayout.CENTER);

        // RIGHT DASHBOARD
        JPanel dashboard = createCard();

        dashboard.setPreferredSize(new Dimension(290, 0));

        dashboard.setLayout(
            new BoxLayout(dashboard, BoxLayout.Y_AXIS)
        );

        JLabel dashTitle = new JLabel("GAME DASHBOARD");

        dashTitle.setForeground(CYAN);
        dashTitle.setFont(new Font("Arial", Font.BOLD, 19));

        dashboard.add(dashTitle);
        dashboard.add(Box.createVerticalStrut(22));

        // STATISTICS
        dashboard.add(createSection("GAME STATISTICS"));

        movesValue = createValue("0");
        pushValue = createValue("0");
        popValue = createValue("0");

        dashboard.add(createStat("Total Moves", movesValue));
        dashboard.add(createStat("PUSH Operations", pushValue));
        dashboard.add(createStat("POP Operations", popValue));

        dashboard.add(Box.createVerticalStrut(20));

        // STACK
        dashboard.add(createSection("LIVE STACK MEMORY"));

        stackPanel = new StackPanel();

        JScrollPane scroll = new JScrollPane(stackPanel);
        scroll.setPreferredSize(new Dimension(240, 200));
        scroll.setMaximumSize(new Dimension(250, 200));

        scroll.setBorder(
            BorderFactory.createLineBorder(
                new Color(65, 75, 120)
            )
        );

        dashboard.add(scroll);

        dashboard.add(Box.createVerticalStrut(20));

        // STATUS
        dashboard.add(createSection("GAME STATUS"));

        status = new JLabel("READY TO PLAY");
        status.setForeground(GREEN);
        status.setFont(new Font("Arial", Font.BOLD, 14));

        dashboard.add(status);

        dashboard.add(Box.createVerticalStrut(25));

        // BUTTONS
        startButton = createButton("START GAME", GREEN);
        pauseButton = createButton("PAUSE GAME", PURPLE);
        JButton resetButton = createButton("RESTART", RED);

        startButton.addActionListener(e -> startGame());

        pauseButton.addActionListener(e -> togglePause());

        resetButton.addActionListener(e -> resetGame());

        dashboard.add(startButton);
        dashboard.add(Box.createVerticalStrut(12));

        dashboard.add(pauseButton);
        dashboard.add(Box.createVerticalStrut(12));

        dashboard.add(resetButton);

        main.add(dashboard, BorderLayout.EAST);

        add(main, BorderLayout.CENTER);
    }

    private JPanel createCard() {

        JPanel panel = new JPanel();

        panel.setBackground(PANEL);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(60, 75, 120), 2
                ),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            )
        );

        return panel;
    }

    private JLabel createSection(String text) {

        JLabel label = new JLabel(text);

        label.setForeground(PURPLE);
        label.setFont(new Font("Arial", Font.BOLD, 13));

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JLabel createValue(String text) {

        JLabel label = new JLabel(text);

        label.setForeground(CYAN);
        label.setFont(new Font("Arial", Font.BOLD, 20));

        return label;
    }

    private JPanel createStat(String name, JLabel value) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(PANEL);
        panel.setMaximumSize(new Dimension(250, 35));

        JLabel label = new JLabel(name);

        label.setForeground(Color.LIGHT_GRAY);

        panel.add(label, BorderLayout.WEST);
        panel.add(value, BorderLayout.EAST);

        return panel;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color.darker());

        button.setFocusPainted(false);
        button.setBorder(
            BorderFactory.createEmptyBorder(13, 15, 13, 15)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(250, 45));

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // FOOTER
    private void createFooter() {

        JPanel footer = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 25, 12)
        );

        footer.setBackground(new Color(20, 26, 50));

        footer.add(legend("WALL", Color.GRAY));
        footer.add(legend("EXPLORED PATH", GREEN));
        footer.add(legend("DEAD END", RED));
        footer.add(legend("EXIT", CYAN));

        add(footer, BorderLayout.SOUTH);
    }

    private JLabel legend(String text, Color color) {

        JLabel label = new JLabel(text);

        label.setForeground(color);
        label.setFont(new Font("Arial", Font.BOLD, 12));

        return label;
    }

    // RESET
    private void resetGame() {

        if (gameTimer != null) {
            gameTimer.stop();
        }

        for (int i = 0; i < ROWS; i++) {
            maze = new char[ROWS][COLS];
        }

        for (int i = 0; i < ROWS; i++) {
            maze[i] = layout[i].toCharArray();
        }

        visited = new boolean[ROWS][COLS];
        deadEnd = new boolean[ROWS][COLS];

        Arrays.fill(stackRow, 0);
        Arrays.fill(stackCol, 0);
        Arrays.fill(direction, 0);

        top = -1;

        moves = 0;
        pushes = 0;
        pops = 0;

        spiderRow = 1;
        spiderCol = 1;

        running = false;
        paused = false;

        startButton.setEnabled(true);
        pauseButton.setText("PAUSE GAME");

        status.setText("READY TO PLAY");

        updateDashboard();

        mazePanel.repaint();
    }

    // PUSH
    private void push(int r, int c) {

        if (top >= stackRow.length - 1) {
            return;
        }

        top++;

        stackRow[top] = r;
        stackCol[top] = c;
        direction[top] = 0;

        pushes++;

        updateDashboard();
    }

    // POP
    private void pop() {

        if (top >= 0) {

            top--;
            pops++;

            updateDashboard();
        }
    }

    // DASHBOARD UPDATE
    private void updateDashboard() {

        movesValue.setText("" + moves);
        pushValue.setText("" + pushes);
        popValue.setText("" + pops);

        stackPanel.repaint();
    }

    // START GAME
    private void startGame() {

        if (running) {
            return;
        }

        resetGame();

        running = true;

        startButton.setEnabled(false);

        visited[1][1] = true;

        push(1, 1);

        status.setText("SPIDER IS EXPLORING");

        gameTimer = new Timer(220, e -> nextStep());

        gameTimer.start();
    }

    // PAUSE
    private void togglePause() {

        if (!running || gameTimer == null) {
            return;
        }

        paused = !paused;

        if (paused) {

            gameTimer.stop();
            pauseButton.setText("RESUME GAME");

            status.setText("GAME PAUSED");

        } else {

            gameTimer.start();
            pauseButton.setText("PAUSE GAME");

            status.setText("SPIDER IS EXPLORING");
        }
    }

    // DFS
    private void nextStep() {

        if (top < 0) {
            finish(false);
            return;
        }

        int r = stackRow[top];
        int c = stackCol[top];

        spiderRow = r;
        spiderCol = c;

        // Exit found
        if (maze[r][c] == 'B') {
            finish(true);
            return;
        }

        // Explore next direction
        if (direction[top] < 4) {

            int d = direction[top]++;

            int nr = r + dr[d];
            int nc = c + dc[d];

            if (nr >= 0 && nr < ROWS &&
                nc >= 0 && nc < COLS &&
                maze[nr][nc] != '#' &&
                !visited[nr][nc]) {

                visited[nr][nc] = true;

                spiderRow = nr;
                spiderCol = nc;

                moves++;

                push(nr, nc);

                status.setText("PUSH - MOVING FORWARD");
            }

        } else {

            // Backtracking
            if (top == 0) {
                finish(false);
                return;
            }

            deadEnd[r][c] = true;

            pop();

            spiderRow = stackRow[top];
            spiderCol = stackCol[top];

            status.setText("POP - BACKTRACKING");
        }

        updateDashboard();

        mazePanel.repaint();
    }

    // FINISH
    private void finish(boolean success) {

        gameTimer.stop();

        running = false;

        startButton.setEnabled(true);

        if (success) {

            status.setText("LEVEL COMPLETED!");

            JOptionPane.showMessageDialog(
                this,
                "THE SPIDER HAS ESCAPED!\n\n" +
                "Total Moves: " + moves +
                "\nPUSH: " + pushes +
                "\nPOP: " + pops,
                "FREEDOX - VICTORY",
                JOptionPane.INFORMATION_MESSAGE
            );

        } else {

            status.setText("NO PATH FOUND");

            JOptionPane.showMessageDialog(
                this,
                "The spider could not find the exit!",
                "GAME OVER",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // MAZE DESIGN
    class MazePanel extends JPanel {

        public MazePanel() {

            setBackground(new Color(17, 22, 43));

            setPreferredSize(
                new Dimension(COLS * CELL + 35, ROWS * CELL + 35)
            );
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            for (int r = 0; r < ROWS; r++) {

                for (int c = 0; c < COLS; c++) {

                    int x = 15 + c * CELL;
                    int y = 15 + r * CELL;

                    Color color;

                    if (maze[r][c] == '#') {

                        color = new Color(48, 57, 91);

                    } else if (maze[r][c] == 'A') {

                        color = new Color(20, 170, 120);

                    } else if (maze[r][c] == 'B') {

                        color = new Color(40, 120, 230);

                    } else if (deadEnd[r][c]) {

                        color = new Color(190, 45, 75);

                    } else if (visited[r][c]) {

                        color = new Color(15, 115, 95);

                    } else {

                        color = new Color(31, 40, 68);
                    }

                    // Tile shadow
                    g2.setColor(new Color(5, 8, 20));

                    g2.fillRoundRect(
                        x + 3, y + 4,
                        CELL - 7, CELL - 7,
                        15, 15
                    );

                    // Main tile
                    g2.setColor(color);

                    g2.fillRoundRect(
                        x, y,
                        CELL - 6, CELL - 6,
                        15, 15
                    );

                    // Tile border
                    g2.setColor(new Color(85, 110, 155));

                    g2.drawRoundRect(
                        x, y,
                        CELL - 6, CELL - 6,
                        15, 15
                    );

                    if (maze[r][c] == 'A') {
                        drawLabel(g2, "START", x, y);
                    }

                    if (maze[r][c] == 'B') {
                        drawLabel(g2, "EXIT", x, y);
                    }

                    if (deadEnd[r][c]) {

                        g2.setColor(Color.WHITE);

                        g2.setFont(
                            new Font("Arial", Font.BOLD, 25)
                        );

                        g2.drawString("X", x + 23, y + 40);
                    }
                }
            }

            drawSpider(g2);

            g2.dispose();
        }

        private void drawLabel(
            Graphics2D g2,
            String text,
            int x,
            int y
        ) {

            g2.setColor(Color.WHITE);

            g2.setFont(
                new Font("Arial", Font.BOLD, 12)
            );

            FontMetrics fm = g2.getFontMetrics();

            int tx = x + (CELL - 6 - fm.stringWidth(text)) / 2;

            g2.drawString(text, tx, y + 40);
        }

        // Spider drawing
        private void drawSpider(Graphics2D g2) {

            int x = 15 + spiderCol * CELL;
            int y = 15 + spiderRow * CELL;

            int cx = x + 32;
            int cy = y + 31;

            g2.setStroke(new BasicStroke(3));

            g2.setColor(Color.BLACK);

            // Legs
            for (int i = 0; i < 4; i++) {

                int offset = i * 7;

                g2.drawLine(
                    cx - 12, cy - 8 + offset,
                    cx - 23, cy - 15 + offset
                );

                g2.drawLine(
                    cx + 12, cy - 8 + offset,
                    cx + 23, cy - 15 + offset
                );
            }

            // Body
            g2.setColor(new Color(255, 190, 55));

            g2.fillOval(cx - 19, cy - 17, 38, 38);

            // Head
            g2.setColor(new Color(35, 25, 45));

            g2.fillOval(cx - 12, cy - 20, 24, 22);

            // Eyes
            g2.setColor(Color.WHITE);

            g2.fillOval(cx - 7, cy - 13, 6, 6);
            g2.fillOval(cx + 2, cy - 13, 6, 6);

            g2.setColor(Color.BLACK);

            g2.fillOval(cx - 5, cy - 12, 3, 3);
            g2.fillOval(cx + 4, cy - 12, 3, 3);
        }
    }

    // STACK VISUALIZATION
    class StackPanel extends JPanel {

        public StackPanel() {

            setBackground(new Color(17, 22, 43));
            setPreferredSize(new Dimension(230, 250));
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int y = 12;

            for (int i = top; i >= 0; i--) {

                g2.setColor(
                    i == top ? new Color(0, 145, 160)
                             : new Color(65, 65, 125)
                );

                g2.fillRoundRect(
                    15, y, 185, 32, 9, 9
                );

                g2.setColor(Color.WHITE);

                g2.setFont(
                    new Font("Arial", Font.BOLD, 13)
                );

                g2.drawString(
                    "ROW " + stackRow[i] +
                    "   COL " + stackCol[i],
                    30, y + 21
                );

                if (i == top) {

                    g2.setColor(Color.YELLOW);

                    g2.drawString(
                        "TOP",
                        155, y + 21
                    );
                }

                y += 39;
            }

            if (top == -1) {

                g2.setColor(Color.LIGHT_GRAY);

                g2.drawString(
                    "STACK EMPTY",
                    55, 35
                );
            }

            g2.dispose();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Freedox();
        });
    }
}