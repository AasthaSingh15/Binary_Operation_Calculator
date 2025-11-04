import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class ALUSimulatorGUI extends JFrame {

    private JTextField operandAField, operandBField, resultField;
    private JLabel zeroFlagLabel, signFlagLabel, carryFlagLabel, parityFlagLabel;
    private JComboBox<String> operationBox;

    public ALUSimulatorGUI() {
        setTitle("BINARY OPERATIONS CALCULATOR");
        setSize(650, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        root.setBackground(new Color(245, 247, 250));
        setContentPane(root);

        // ==== Gradient Header ====
        JPanel titlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0,
                        new Color(58, 123, 213),
                        getWidth(), getHeight(),
                        new Color(58, 213, 164));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        titlePanel.setLayout(new BorderLayout());
        JLabel title = new JLabel("BINARY OPERATIONS CALCULATOR", JLabel.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 22));
        titlePanel.add(title, BorderLayout.CENTER);
        titlePanel.setPreferredSize(new Dimension(0, 60));
        root.add(titlePanel, BorderLayout.NORTH);

        // ==== Center Layout ====
        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        centerPanel.setOpaque(false);
        root.add(centerPanel, BorderLayout.CENTER);

        // ==== Input Panel ====
        JPanel inputPanel = createCardPanel("Operands & Result");
        inputPanel.setLayout(new GridLayout(3, 2, 10, 10));

        operandAField = new JTextField();
        operandBField = new JTextField();
        resultField = new JTextField();
        resultField.setEditable(false);
        resultField.setBackground(new Color(230, 230, 230));
        resultField.setFont(new Font("Consolas", Font.BOLD, 16));

        inputPanel.add(new JLabel("Operand A (Binary):"));
        inputPanel.add(operandAField);
        inputPanel.add(new JLabel("Operand B (Binary):"));
        inputPanel.add(operandBField);
        inputPanel.add(new JLabel("Result (Binary):"));
        inputPanel.add(resultField);
        centerPanel.add(inputPanel);

        // ==== Flags Panel ====
        JPanel flagsPanel = createCardPanel("Flags");
        flagsPanel.setLayout(new GridLayout(1, 4, 15, 15));

        zeroFlagLabel = makeFlagLabel("ZERO : 0");
        signFlagLabel = makeFlagLabel("SIGN : 0");
        carryFlagLabel = makeFlagLabel("CARRY : 0");
        parityFlagLabel = makeFlagLabel("PARITY : 0");

        flagsPanel.add(zeroFlagLabel);
        flagsPanel.add(signFlagLabel);
        flagsPanel.add(carryFlagLabel);
        flagsPanel.add(parityFlagLabel);
        centerPanel.add(flagsPanel);

        // ==== Operation Panel ====
        JPanel opPanel = createCardPanel("Operation Control");
        opPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        String[] operations = {"ADD", "SUB", "MUL", "AND", "OR", "XOR", "NOT"};
        operationBox = new JComboBox<>(operations);
        operationBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton computeButton = new JButton("Compute");
        computeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        computeButton.setBackground(new Color(58, 123, 213));
        computeButton.setForeground(Color.WHITE);
        computeButton.setFocusPainted(false);
        computeButton.addActionListener(new ComputeAction());

        opPanel.add(new JLabel("Operation:"));
        opPanel.add(operationBox);
        opPanel.add(computeButton);
        centerPanel.add(opPanel);
    }

    private JPanel createCardPanel(String titleText) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                titleText,
                0, 0, new Font("Segoe UI", Font.BOLD, 14),
                new Color(60, 60, 60)
        ));
        return panel;
    }

    private JLabel makeFlagLabel(String text) {
        JLabel l = new JLabel(text, JLabel.CENTER);
        l.setFont(new Font("Consolas", Font.BOLD, 16));
        l.setOpaque(true);
        l.setBackground(new Color(240, 240, 240));
        return l;
    }

    private class ComputeAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String aStr = operandAField.getText().trim();
                String bStr = operandBField.getText().trim();

                if (!aStr.matches("[01]+") ||
                   (!bStr.matches("[01]+") && !"NOT".equals(operationBox.getSelectedItem()))) {
                    JOptionPane.showMessageDialog(null, "Enter only binary digits (0 or 1).");
                    return;
                }

                int a = Integer.parseInt(aStr, 2);
                int b = ("NOT".equals(operationBox.getSelectedItem())) ? 0 : Integer.parseInt(bStr, 2);
                String op = (String) operationBox.getSelectedItem();

                ALUResult r;
                switch (op) {
                    case "ADD": r = add(a, b, Math.max(aStr.length(), bStr.length())); break;
                    case "SUB": r = sub(a, b, Math.max(aStr.length(), bStr.length())); break;
                    case "MUL": r = mul(a, b); break;
                    case "AND": r = new ALUResult(a & b, a == b, false, false, parity(a & b)); break;
                    case "OR":  r = new ALUResult(a | b, (a | b) == 0, false, false, parity(a | b)); break;
                    case "XOR": r = new ALUResult(a ^ b, (a ^ b) == 0, false, false, parity(a ^ b)); break;
                    case "NOT": r = notOp(a, aStr.length()); break;
                    default: r = new ALUResult(0, false, false, false, false);
                }

                resultField.setText(Integer.toBinaryString(r.result));
                updateFlags(r);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Invalid input.");
            }
        }
    }

    private void updateFlags(ALUResult r) {
        zeroFlagLabel.setText("ZERO: " + (r.Z ? 1 : 0));
        signFlagLabel.setText("SIGN: " + (r.S ? 1 : 0));
        carryFlagLabel.setText("CARRY: " + (r.C ? 1 : 0));
        parityFlagLabel.setText("PARITY: " + (r.P ? 1 : 0));
    }

    private boolean parity(int res) {
        return Integer.bitCount(res & 0xFF) % 2 == 0;
    }

    private ALUResult add(int a, int b, int bits) {
        int mask = (1 << bits) - 1;
        int res = (a + b) & mask;
        boolean carry = ((a + b) >> bits) > 0;
        return new ALUResult(res, res == 0, ((res >> (bits - 1)) & 1) == 1, carry, parity(res));
    }

    private ALUResult sub(int a, int b, int bits) {
        int mask = (1 << bits) - 1;
        int diff = (a - b) & mask;
        boolean borrow = a < b;
        return new ALUResult(diff, diff == 0, ((diff >> (bits - 1)) & 1) == 1, borrow, parity(diff));
    }

    private ALUResult mul(int a, int b) {
        int res = a * b;
        return new ALUResult(res, res == 0, res < 0, false, parity(res));
    }

    private ALUResult notOp(int a, int bits) {
        int mask = (1 << bits) - 1;
        int res = (~a) & mask;
        return new ALUResult(res, res == 0, ((res >> (bits - 1)) & 1) == 1, false, parity(res));
    }

    static class ALUResult {
        int result;
        boolean Z, S, C, P;

        ALUResult(int result, boolean Z, boolean S, boolean C, boolean P) {
            this.result = result;
            this.Z = Z;
            this.S = S;
            this.C = C;
            this.P = P;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ALUSimulatorGUI().setVisible(true));
    }
}
