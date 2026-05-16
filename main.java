import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class main extends JFrame {

    private static final Color BACKGROUND = new Color(18, 18, 18);
    private static final Color PANEL = new Color(28, 28, 28);
    private static final Color TEXT = new Color(232, 232, 232);
    private static final Color ACCENT = new Color(40, 170, 255);
    private static final Color BORDER = new Color(70, 70, 70);

    private final JTextArea inputArea;
    private final JTextArea tokenArea;
    private final JTextArea summaryArea;
    private final lexanalyzer lexer;

    public main() {
        super("Tokenizer Studio");
        lexer = new lexanalyzer();

        setDefaultLookAndFeel();

        JLabel headerLabel = new JLabel("Java Tokenizer");
        headerLabel.setForeground(TEXT);
        headerLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));

        JLabel promptLabel = new JLabel("Paste Java code below and click Analyze:");
        promptLabel.setForeground(new Color(180, 180, 180));
        promptLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

        inputArea = createTextArea(8, 60);
        JScrollPane inputScroll = createScrollPane(inputArea);

        JButton analyzeButton = new JButton("Analyze");
        analyzeButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        analyzeButton.setForeground(Color.BLACK);
        analyzeButton.setBackground(ACCENT);
        analyzeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        analyzeButton.setFocusPainted(false);
        analyzeButton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        analyzeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                analyzeInput();
            }
        });

        tokenArea = createTextArea(12, 60);
        tokenArea.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER), "Tokens"));
        tokenArea.setForeground(TEXT);
        tokenArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        javax.swing.border.TitledBorder tokenBorder = (javax.swing.border.TitledBorder) tokenArea.getBorder();
        tokenBorder.setTitleColor(TEXT);

        summaryArea = createTextArea(12, 60);
        summaryArea.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER), "Counts & Summary"));
        summaryArea.setForeground(TEXT);
        summaryArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        javax.swing.border.TitledBorder summaryBorder = (javax.swing.border.TitledBorder) summaryArea.getBorder();
        summaryBorder.setTitleColor(TEXT);

        JPanel inputPanel = createCardPanel();
        inputPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 12, 0);
        inputPanel.add(headerLabel, gbc);

        gbc.gridy = 1;
        inputPanel.add(promptLabel, gbc);

        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        inputPanel.add(inputScroll, gbc);

        gbc.gridy = 3;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        inputPanel.add(analyzeButton, gbc);

        JPanel outputPanel = createCardPanel();
        outputPanel.setLayout(new GridBagLayout());
        GridBagConstraints outGbc = new GridBagConstraints();
        outGbc.gridx = 0;
        outGbc.gridy = 0;
        outGbc.insets = new Insets(0, 0, 12, 0);
        outGbc.fill = GridBagConstraints.BOTH;
        outGbc.weightx = 1;
        outGbc.weighty = 1;
        outputPanel.add(createSectionPanel(tokenArea), outGbc);

        outGbc.gridy = 1;
        outputPanel.add(createSectionPanel(summaryArea), outGbc);

        JPanel contentPane = new JPanel(new BorderLayout(14, 14));
        contentPane.setBackground(BACKGROUND);
        contentPane.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        contentPane.add(inputPanel, BorderLayout.NORTH);
        contentPane.add(outputPanel, BorderLayout.CENTER);
        setContentPane(contentPane);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(760, 700));
    }

    private void setDefaultLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (UnsupportedLookAndFeelException | ClassNotFoundException | InstantiationException | IllegalAccessException ignored) {
        }
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("TextArea.background", PANEL);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.caretForeground", TEXT);
        UIManager.put("TextArea.inactiveForeground", TEXT);
        UIManager.put("TextArea.selectionBackground", new Color(70, 110, 160));
        UIManager.put("TextArea.selectionForeground", Color.WHITE);
        UIManager.put("Button.background", ACCENT);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.focus", ACCENT.darker());
        UIManager.put("Label.foreground", TEXT);
    }

    private JTextArea createTextArea(int rows, int cols) {
        JTextArea area = new JTextArea(rows, cols);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        area.setBackground(PANEL);
        area.setForeground(TEXT);
        area.setCaretColor(TEXT);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return area;
    }

    private JScrollPane createScrollPane(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(PANEL);
        return scroll;
    }

    private JPanel createCardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(64, 64, 64)),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    private JPanel createSectionPanel(JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);
        panel.add(createScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new main().setVisible(true);
            }
        });
    }

    private void analyzeInput() {
        String input = inputArea.getText();
        if (input == null || input.trim().isEmpty()) {
            tokenArea.setText("Please type some Java code first.");
            summaryArea.setText("");
            return;
        }

        List<token> tokens = lexer.tokenize(input);
        tokenArea.setText(formatTokens(tokens));
        summaryArea.setText(formatSummary(tokens));
    }

    private String formatTokens(List<token> tokens) {
        if (tokens.isEmpty()) {
            return "No tokens found.";
        }
        StringBuilder builder = new StringBuilder();
        builder.append(String.format("%-18s | %s\n", "Token Type", "Value"));
        builder.append("".replace("", "-").repeat(18)).append("-+-").append("".replace("", "-").repeat(40)).append("\n");
        for (token t : tokens) {
            builder.append(String.format("%-18s | %s\n", t.getType(), t.getValue()));
        }
        return builder.toString();
    }

    private String formatSummary(List<token> tokens) {
        Map<tokentype, Integer> typeCounts = new HashMap<>();
        Map<String, Integer> keywordCounts = new HashMap<>();
        Map<String, Integer> identifierCounts = new HashMap<>();
        Map<String, Integer> operatorCounts = new HashMap<>();
        Map<String, Integer> delimiterCounts = new HashMap<>();
        Map<String, Integer> literalCounts = new HashMap<>();

        for (token t : tokens) {
            tokentype type = t.getType();
            String value = t.getValue();
            typeCounts.put(type, typeCounts.getOrDefault(type, 0) + 1);

            switch (type) {
                case KEYWORD:
                    keywordCounts.put(value, keywordCounts.getOrDefault(value, 0) + 1);
                    break;
                case IDENTIFIER:
                    identifierCounts.put(value, identifierCounts.getOrDefault(value, 0) + 1);
                    break;
                case OPERATOR:
                    operatorCounts.put(value, operatorCounts.getOrDefault(value, 0) + 1);
                    break;
                case DELIMITER:
                    delimiterCounts.put(value, delimiterCounts.getOrDefault(value, 0) + 1);
                    break;
                case INT_LITERAL:
                case FLOAT_LITERAL:
                case STRING_LITERAL:
                case CHAR_LITERAL:
                case BOOLEAN_LITERAL:
                case NULL_LITERAL:
                    literalCounts.put(value, literalCounts.getOrDefault(value, 0) + 1);
                    break;
                default:
                    break;
            }
        }

        StringBuilder builder = new StringBuilder();
        builder.append("Token counts by type:\n");
        for (tokentype type : tokentype.values()) {
            builder.append(String.format("  %-14s: %d\n", type, typeCounts.getOrDefault(type, 0)));
        }

        appendCategory(builder, "Delimiter counts", delimiterCounts);
        appendCategory(builder, "Operator counts", operatorCounts);
        appendCategory(builder, "Keyword counts", keywordCounts);
        appendCategory(builder, "Identifier counts", identifierCounts);
        appendCategory(builder, "Literal values", literalCounts);

        int twoCharOps = 0;
        for (Map.Entry<String, Integer> entry : operatorCounts.entrySet()) {
            if (entry.getKey().length() == 2) {
                twoCharOps += entry.getValue();
            }
        }
        builder.append(String.format("\nTwo-character operators: %d\n", twoCharOps));

        return builder.toString();
    }

    private void appendCategory(StringBuilder builder, String title, Map<String, Integer> counts) {
        if (counts.isEmpty()) {
            return;
        }
        builder.append("\n").append(title).append(":\n");
        List<String> keys = new ArrayList<>(counts.keySet());
        keys.sort(String::compareTo);
        for (String key : keys) {
            builder.append(String.format("  %-10s : %d\n", key, counts.get(key)));
        }
    }
}
