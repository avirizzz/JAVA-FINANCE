import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class financetrack extends JFrame {

    // Data model for a transaction
    static class Transaction {
        double amount;
        String category;
        String type; // "Income" or "Expense"

        Transaction(double amount, String category, String type) {
            this.amount = amount;
            this.category = category;
            this.type = type;
        }
    }

    private final java.util.List<Transaction> transactions = new ArrayList<>();

    // UI components
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"Type", "Category", "Amount"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel incomeLabel = new JLabel();
    private final JLabel expenseLabel = new JLabel();
    private final JLabel balanceLabel = new JLabel();

    private final PieChartPanel chartPanel = new PieChartPanel();

    public financetrack() {
        setTitle("Personal Finance Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top: input form
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.EAST;
        form.add(new JLabel("Amount:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        JTextField amountField = new JTextField(10);
        form.add(amountField, c);

        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.EAST;
        form.add(new JLabel("Category:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        JTextField categoryField = new JTextField(12);
        form.add(categoryField, c);

        c.gridx = 0; c.gridy = 2; c.anchor = GridBagConstraints.EAST;
        form.add(new JLabel("Type:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.WEST;
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Expense", "Income"});
        form.add(typeBox, c);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        JButton addBtn = new JButton("Add Transaction");
        form.add(addBtn, c);

        root.add(form, BorderLayout.NORTH);

        // Center: split pane with table and chart
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);

        JTable table = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(table);
        split.setLeftComponent(tableScroll);

        // Right: chart + totals
        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.add(chartPanel, BorderLayout.CENTER);

        JPanel totals = new JPanel(new GridLayout(3, 1, 4, 4));
        totals.add(incomeLabel);
        totals.add(expenseLabel);
        totals.add(balanceLabel);
        right.add(totals, BorderLayout.SOUTH);

        split.setRightComponent(right);
        split.setDividerLocation(420);

        root.add(split, BorderLayout.CENTER);

        setContentPane(root);

        // Formatting initial labels
        updateTotalsAndChart();

        // Add button action
        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String amtText = amountField.getText().trim();
                String category = categoryField.getText().trim();
                String type = (String) typeBox.getSelectedItem();

                if (amtText.isEmpty() || category.isEmpty()) {
                    JOptionPane.showMessageDialog(financetrack.this, "Please enter amount and category.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                double amt;
                try {
                    amt = Double.parseDouble(amtText);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(financetrack.this, "Invalid amount. Use a number like 12.50", "Validation", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (type.equals("Expense") && amt > 0) amt = -amt; // store expenses as negative values
                if (type.equals("Income") && amt < 0) amt = -amt; // ensure income positive

                Transaction t = new Transaction(amt, category, type);
                transactions.add(t);
                tableModel.addRow(new Object[]{t.type, t.category, formatCurrency(t.amount)});

                // clear inputs
                amountField.setText("");
                categoryField.setText("");

                updateTotalsAndChart();
            }
        });
    }

    private void updateTotalsAndChart() {
        double income = 0, expense = 0;
        java.util.Map<String, Double> categoryTotals = new java.util.HashMap<>();

        for (Transaction t : transactions) {
            if (t.amount >= 0) income += t.amount;
            else expense += -t.amount;

            String key = t.category + (t.amount >= 0 ? " (Income)" : " (Expense)");
            categoryTotals.put(key, categoryTotals.getOrDefault(key, 0.0) + Math.abs(t.amount));
        }

        incomeLabel.setText("Total Income: " + formatCurrency(income));
        expenseLabel.setText("Total Expense: " + formatCurrency(expense));
        balanceLabel.setText("Balance: " + formatCurrency(income - expense));

        chartPanel.setData(categoryTotals);
        chartPanel.repaint();
    }

    private static String formatCurrency(double value) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.getDefault());
        return nf.format(value);
    }

    // Simple pie chart panel
    static class PieChartPanel extends JPanel {
        private java.util.Map<String, Double> data = new java.util.HashMap<>();
        private final Color[] palette = {new Color(0x4e79a7), new Color(0xf28e2b), new Color(0xe15759), new Color(0x76b7b2), new Color(0x59a14f), new Color(0xedc949)};

        public void setData(java.util.Map<String, Double> data) {
            this.data = new java.util.HashMap<>(data);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Draw title
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14f));
            g2.drawString("Spending by Category", 10, 20);

            if (data == null || data.isEmpty()) {
                g2.setFont(g2.getFont().deriveFont(12f));
                g2.drawString("No data to display", 10, 50);
                g2.dispose();
                return;
            }

            double total = 0;
            for (double v : data.values()) total += v;

            int diameter = Math.min(w, h) - 80;
            int x = 20;
            int y = 40;

            double start = 0;
            int i = 0;
            java.util.List<String> keys = new ArrayList<>(data.keySet());
            for (String key : keys) {
                double val = data.get(key);
                double angle = val / total * 360.0;
                g2.setColor(palette[i % palette.length]);
                g2.fillArc(x, y, diameter, diameter, (int) Math.round(start), (int) Math.round(angle));
                start += angle;
                i++;
            }

            // Legend
            int lx = x + diameter + 20;
            int ly = y + 10;
            i = 0;
            g2.setFont(g2.getFont().deriveFont(12f));
            for (String key : keys) {
                double val = data.get(key);
                String label = String.format("%s - %s", key, NumberFormat.getCurrencyInstance().format(val));
                g2.setColor(palette[i % palette.length]);
                g2.fillRect(lx, ly + i * 20, 12, 12);
                g2.setColor(Color.BLACK);
                g2.drawString(label, lx + 18, ly + 12 + i * 20);
                i++;
            }

            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(300, 300);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new financetrack().setVisible(true);
        });
    }
}

