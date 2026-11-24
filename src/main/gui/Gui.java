package src.main.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import src.main.algorithms.ACS;
import src.main.algorithms.PreemptiveSJF;
import src.main.classes.Process;
import src.main.rules.AvrCalc;

public class Gui extends JFrame {

    private JComboBox<String> algoBox;
    private JComboBox<String> presetBox;
    private JTextField quantumField;
    private JTextField csField;

    private DefaultTableModel inputModel;
    private JTable inputTable;

    private DefaultTableModel resultModel;
    private JLabel avgLabel;

    private DefaultTableModel matrixModel;
    private JTable matrixTable;
    private GanttPanel ganttPanel;

    public Gui() {
        setTitle("Cloud-Cluster CPU Scheduler (CS241)");
        setSize(1180, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ================= 1. Top Control Bar =================
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        topBar.setBorder(new EmptyBorder(5, 10, 0, 10));

        algoBox = new JComboBox<>(new String[]{"ACS (Adaptive Container Scheduler)", "Preemptive SJF"});
        presetBox = new JComboBox<>(new String[]{"Test Case 1 (PDF)", "Test Case 2 (PDF)",
                "Test Case 3 (Interactive + Long Batch)", "Test Case 4 (Starvation & Aging)",
                "Test Case 5 (Idle Gaps)", "Test Case 6 (Simultaneous Arrivals & Ties)"});

        quantumField = new JTextField("3", 4);
        csField = new JTextField("0", 4);

        JButton runBtn = new JButton("Run Simulation");
        runBtn.setBackground(new Color(46, 125, 50));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        runBtn.setFocusPainted(false);

        topBar.add(new JLabel("Algorithm:"));
        topBar.add(algoBox);
        topBar.add(new JLabel("Preset:"));
        topBar.add(presetBox);
        topBar.add(new JLabel("Quantum (Q):"));
        topBar.add(quantumField);
        topBar.add(new JLabel("Context Switch (CS):"));
        topBar.add(csField);
        topBar.add(runBtn);

        add(topBar, BorderLayout.NORTH);

        // ================= 2. Left Panel (Process Input Table) =================
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setPreferredSize(new Dimension(330, 0));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Processes Input"));

        inputModel = new DefaultTableModel(new String[]{"ID", "Arrival", "Burst", "Priority"}, 0);
        inputTable = new JTable(inputModel);
        styleTableHeader(inputTable);
        inputTable.setRowHeight(26);
        leftPanel.add(new JScrollPane(inputTable), BorderLayout.CENTER);

        JPanel tableBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        JButton addRowBtn = new JButton("+ Add");
        JButton delRowBtn = new JButton("- Remove");
        JButton clearBtn = new JButton("Clear");
        tableBtns.add(addRowBtn);
        tableBtns.add(delRowBtn);
        tableBtns.add(clearBtn);
        leftPanel.add(tableBtns, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);

        // ================= 3. Center Panel (Gantt + Results + Matrix) =================
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setBorder(new EmptyBorder(0, 0, 10, 10));

        // Gantt Chart
        ganttPanel = new GanttPanel();
        JScrollPane ganttScroll = new JScrollPane(ganttPanel);
        ganttScroll.setPreferredSize(new Dimension(0, 125));
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt Chart"));
        centerPanel.add(ganttScroll, BorderLayout.NORTH);

        // Split between Results Table & Visual Demotion Matrix
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.35);

        // Results Table + Averages
        JPanel resultsPanel = new JPanel(new BorderLayout(5, 5));
        resultsPanel.setBorder(BorderFactory.createTitledBorder("Scheduling Metrics"));

        resultModel = new DefaultTableModel(
                new String[]{"Process", "Arrival", "Burst", "Finish", "Turnaround", "Waiting", "Response"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable resultTable = new JTable(resultModel);
        styleTableHeader(resultTable);
        resultTable.setRowHeight(25);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < resultTable.getColumnCount(); i++) {
            resultTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        resultsPanel.add(new JScrollPane(resultTable), BorderLayout.CENTER);

        avgLabel = new JLabel("Averages will appear here after running...");
        avgLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        avgLabel.setForeground(new Color(30, 41, 59));
        avgLabel.setBorder(new EmptyBorder(5, 8, 5, 8));
        resultsPanel.add(avgLabel, BorderLayout.SOUTH);

        // Visual Heuristic Demotion Matrix / Execution Trace
        JPanel matrixPanel = new JPanel(new BorderLayout(4, 4));
        matrixPanel.setBorder(BorderFactory.createTitledBorder("Heuristic Demotion Matrix / Execution Trace"));

        // Color Legend Bar
        JPanel legendBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        legendBar.setBackground(new Color(248, 250, 252));
        legendBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));
        legendBar.add(createLegendBadge("Tier 1 (Round Robin)", new Color(219, 234, 254), new Color(30, 64, 175)));
        legendBar.add(createLegendBadge("Tier 2 (Priority Batch)", new Color(243, 232, 255), new Color(107, 33, 168)));
        legendBar.add(createLegendBadge("Context Switch (CS)", new Color(254, 226, 226), new Color(185, 28, 28)));
        legendBar.add(createLegendBadge("Idle", new Color(241, 245, 249), new Color(71, 85, 105)));
        legendBar.add(createLegendBadge("Done", new Color(220, 252, 231), new Color(22, 101, 52)));
        matrixPanel.add(legendBar, BorderLayout.NORTH);

        matrixModel = new DefaultTableModel(
                new String[]{"Time", "Running / Event", "Tier 1 Queue (Round Robin)", "Tier 2 Queue (Priority + Aging)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        matrixTable = new JTable(matrixModel);
        styleTableHeader(matrixTable);
        matrixTable.setRowHeight(28);
        matrixTable.setShowGrid(true);
        matrixTable.setGridColor(new Color(226, 232, 240));
        matrixTable.setIntercellSpacing(new Dimension(1, 1));

        // Column widths
        matrixTable.getColumnModel().getColumn(0).setPreferredWidth(65);
        matrixTable.getColumnModel().getColumn(0).setMaxWidth(80);
        matrixTable.getColumnModel().getColumn(1).setPreferredWidth(155);
        matrixTable.getColumnModel().getColumn(1).setMaxWidth(185);
        matrixTable.getColumnModel().getColumn(2).setPreferredWidth(310);
        matrixTable.getColumnModel().getColumn(3).setPreferredWidth(340);

        // Apply custom color renderer
        MatrixCellRenderer matrixRenderer = new MatrixCellRenderer();
        for (int i = 0; i < matrixTable.getColumnCount(); i++) {
            matrixTable.getColumnModel().getColumn(i).setCellRenderer(matrixRenderer);
        }

        matrixPanel.add(new JScrollPane(matrixTable), BorderLayout.CENTER);

        splitPane.setTopComponent(resultsPanel);
        splitPane.setBottomComponent(matrixPanel);
        centerPanel.add(splitPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ================= 4. Actions =================
        presetBox.addActionListener(e -> loadPreset((String) presetBox.getSelectedItem()));

        addRowBtn.addActionListener(e -> {
            int nextNum = inputModel.getRowCount() + 1;
            inputModel.addRow(new Object[]{"P" + nextNum, 0, 3, 1});
        });

        delRowBtn.addActionListener(e -> {
            int row = inputTable.getSelectedRow();
            if (row != -1) inputModel.removeRow(row);
        });

        clearBtn.addActionListener(e -> inputModel.setRowCount(0));

        runBtn.addActionListener(e -> runSimulation());

        // Load Test Case 1 by default & run immediately
        loadPreset("Test Case 1 (PDF)");
        runSimulation();
    }

    private void styleTableHeader(JTable table) {
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(new Color(15, 23, 42));
    }

    private JLabel createLegendBadge(String text, Color bg, Color fg) {
        JLabel label = new JLabel(" " + text + " ");
        label.setOpaque(true);
        label.setBackground(bg);
        label.setForeground(fg);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setBorder(BorderFactory.createLineBorder(fg.brighter(), 1));
        return label;
    }

    private void loadPreset(String preset) {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
        inputModel.setRowCount(0);

        if ("Test Case 1 (PDF)".equals(preset)) {
            quantumField.setText("3");
            csField.setText("0");
            inputModel.addRow(new Object[]{"P1", 0, 4, 2});
            inputModel.addRow(new Object[]{"P2", 1, 7, 3});
            inputModel.addRow(new Object[]{"P3", 3, 2, 1});
        } else if ("Test Case 2 (PDF)".equals(preset)) {
            quantumField.setText("3");
            csField.setText("1");
            inputModel.addRow(new Object[]{"P1", 0, 5, 4});
            inputModel.addRow(new Object[]{"P2", 1, 6, 2});
            inputModel.addRow(new Object[]{"P3", 4, 4, 3});
        } else if ("Test Case 3 (Interactive + Long Batch)".equals(preset)) {
            quantumField.setText("4");
            csField.setText("1");
            inputModel.addRow(new Object[]{"P1", 0, 12, 5});
            inputModel.addRow(new Object[]{"P2", 2, 2, 1});
            inputModel.addRow(new Object[]{"P3", 3, 3, 2});
            inputModel.addRow(new Object[]{"P4", 5, 1, 1});
            inputModel.addRow(new Object[]{"P5", 6, 4, 3});
        } else if ("Test Case 4 (Starvation & Aging)".equals(preset)) {
            quantumField.setText("2");
            csField.setText("1");
            inputModel.addRow(new Object[]{"P1", 0, 10, 8});
            inputModel.addRow(new Object[]{"P2", 1, 4, 1});
            inputModel.addRow(new Object[]{"P3", 2, 5, 2});
            inputModel.addRow(new Object[]{"P4", 3, 3, 1});
            inputModel.addRow(new Object[]{"P5", 4, 6, 2});
        } else if ("Test Case 5 (Idle Gaps)".equals(preset)) {
            quantumField.setText("3");
            csField.setText("2");
            inputModel.addRow(new Object[]{"P1", 0, 3, 2});
            inputModel.addRow(new Object[]{"P2", 10, 2, 1});
            inputModel.addRow(new Object[]{"P3", 11, 7, 3});
            inputModel.addRow(new Object[]{"P4", 12, 1, 1});
        } else {
            quantumField.setText("3");
            csField.setText("1");
            inputModel.addRow(new Object[]{"P1", 0, 6, 3});
            inputModel.addRow(new Object[]{"P2", 0, 6, 2});
            inputModel.addRow(new Object[]{"P3", 0, 6, 1});
            inputModel.addRow(new Object[]{"P4", 0, 2, 4});
        }
    }

    private void runSimulation() {
        try {
            if (inputTable.isEditing()) {
                inputTable.getCellEditor().stopCellEditing();
            }

            if (inputModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Please add at least one process.");
                return;
            }

            int q = Integer.parseInt(quantumField.getText().trim());
            int cs = Integer.parseInt(csField.getText().trim());
            if (q <= 0 || cs < 0) {
                JOptionPane.showMessageDialog(this, "Quantum must be > 0 and CS must be >= 0.");
                return;
            }

            ArrayList<Process> processes = new ArrayList<>();
            for (int i = 0; i < inputModel.getRowCount(); i++) {
                String id = inputModel.getValueAt(i, 0).toString().trim();
                int arrival = Integer.parseInt(inputModel.getValueAt(i, 1).toString().trim());
                int burst = Integer.parseInt(inputModel.getValueAt(i, 2).toString().trim());
                int priority = Integer.parseInt(inputModel.getValueAt(i, 3).toString().trim());
                processes.add(new Process(id, arrival, burst, priority));
            }

            String selectedAlgo = (String) algoBox.getSelectedItem();
            ArrayList<String> timeline;
            matrixModel.setRowCount(0);

            if (selectedAlgo != null && selectedAlgo.startsWith("ACS")) {
                ACS acs = new ACS();
                acs.executeACS(processes, q, cs);
                timeline = acs.getTimeline();

                for (String line : acs.getDemotionMatrix()) {
                    String[] parts = line.split("\\|", -1);
                    String timeCol = parts.length > 0 ? parts[0].trim() : "";
                    String eventCol = parts.length > 1 ? parts[1].trim() : "";

                    if (parts.length >= 4 && !parts[2].trim().isEmpty()) {
                        String t1 = parts[2].trim().replaceFirst("^Tier 1:\\s*", "");
                        String t2 = parts[3].trim().replaceFirst("^Tier 2:\\s*", "");
                        matrixModel.addRow(new Object[]{timeCol, eventCol, t1, t2});
                    } else {
                        matrixModel.addRow(new Object[]{timeCol, eventCol, "↳ (no change)", "↳ (no change)"});
                    }
                }
            } else {
                PreemptiveSJF sjf = new PreemptiveSJF();
                sjf.executeSJF(processes, cs);
                timeline = sjf.getTimeline();

                for (int t = 0; t < timeline.size(); t++) {
                    String slot = timeline.get(t);
                    String eventLabel = "CS".equals(slot) ? "CS (Context Switch)" : slot;
                    matrixModel.addRow(new Object[]{
                            "T=" + t,
                            eventLabel,
                            "N/A (Preemptive SJF)",
                            "N/A (Preemptive SJF)"
                    });
                }
                matrixModel.addRow(new Object[]{"T=" + timeline.size(), "Done", "-", "-"});
            }

            // Populate Results Table
            resultModel.setRowCount(0);
            for (Process p : processes) {
                int rt = p.getFirstStartTime() - p.getArrivalTime();
                resultModel.addRow(new Object[]{
                        p.getId(),
                        p.getArrivalTime(),
                        p.getBurstTime(),
                        p.getCompletionTime(),
                        p.getTurnaroundTime(),
                        p.getWaitingTime(),
                        rt
                });
            }

            avgLabel.setText(String.format(
                    "Avg Turnaround Time: %.2f   |   Avg Waiting Time: %.2f   |   Avg Response Time: %.2f",
                    AvrCalc.getAverageTurnaroundTime(processes),
                    AvrCalc.getAverageWaitingTime(processes),
                    AvrCalc.getAverageResponseTime(processes)
            ));

            ganttPanel.setTimeline(timeline);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Make sure Arrival, Burst, Priority, Q, and CS are valid integers.");
        }
    }

    // ================= Custom Color Renderer for Matrix Table =================
    private static class MatrixCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            JLabel cell = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            String text = value == null ? "" : value.toString();
            cell.setBorder(new EmptyBorder(0, 8, 0, 8));

            if (isSelected) {
                return cell;
            }

            if (column == 0) {
                // Time column
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                cell.setFont(new Font("SansSerif", Font.BOLD, 12));
                cell.setBackground(new Color(248, 250, 252));
                cell.setForeground(new Color(30, 41, 59));
            } else if (column == 1) {
                // Running / Event badge column
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                cell.setFont(new Font("SansSerif", Font.BOLD, 12));

                if (text.contains("(Tier 1)")) {
                    cell.setBackground(new Color(219, 234, 254));
                    cell.setForeground(new Color(30, 64, 175));
                } else if (text.contains("(Tier 2)")) {
                    cell.setBackground(new Color(243, 232, 255));
                    cell.setForeground(new Color(107, 33, 168));
                } else if (text.startsWith("CS")) {
                    cell.setBackground(new Color(254, 226, 226));
                    cell.setForeground(new Color(185, 28, 28));
                } else if ("Idle".equals(text)) {
                    cell.setBackground(new Color(241, 245, 249));
                    cell.setForeground(new Color(71, 85, 105));
                } else if ("Done".equals(text)) {
                    cell.setBackground(new Color(220, 252, 231));
                    cell.setForeground(new Color(22, 101, 52));
                } else {
                    cell.setBackground(new Color(224, 242, 254));
                    cell.setForeground(new Color(3, 105, 161));
                }
            } else if (column == 2) {
                // Tier 1 Queue column
                cell.setHorizontalAlignment(SwingConstants.LEFT);
                if ("[Empty]".equals(text) || text.startsWith("↳") || text.startsWith("N/A") || "-".equals(text)) {
                    cell.setFont(new Font("SansSerif", Font.ITALIC, 12));
                    cell.setBackground(Color.WHITE);
                    cell.setForeground(new Color(148, 163, 184));
                } else {
                    cell.setFont(new Font("SansSerif", Font.BOLD, 12));
                    cell.setBackground(new Color(239, 246, 255));
                    cell.setForeground(new Color(30, 58, 138));
                }
            } else {
                // Tier 2 Queue column
                cell.setHorizontalAlignment(SwingConstants.LEFT);
                if ("[Empty]".equals(text) || text.startsWith("↳") || text.startsWith("N/A") || "-".equals(text)) {
                    cell.setFont(new Font("SansSerif", Font.ITALIC, 12));
                    cell.setBackground(Color.WHITE);
                    cell.setForeground(new Color(148, 163, 184));
                } else {
                    cell.setFont(new Font("SansSerif", Font.BOLD, 12));
                    cell.setBackground(new Color(250, 245, 255));
                    cell.setForeground(new Color(88, 28, 135));
                }
            }

            return cell;
        }
    }

    // ================= Custom Visual Gantt Chart Panel =================
    private static class GanttPanel extends JPanel {
        private static class Block {
            String label;
            int start, end;
            Block(String label, int start, int end) {
                this.label = label;
                this.start = start;
                this.end = end;
            }
        }

        private final ArrayList<Block> blocks = new ArrayList<>();
        private final Map<String, Color> colorMap = new HashMap<>();
        private final Color[] palette = {
                new Color(66, 133, 244),
                new Color(52, 168, 83),
                new Color(251, 188, 5),
                new Color(171, 71, 188),
                new Color(0, 172, 193),
                new Color(255, 112, 67)
        };

        public void setTimeline(ArrayList<String> timeline) {
            blocks.clear();
            if (timeline != null && !timeline.isEmpty()) {
                int start = 0;
                String curr = timeline.get(0);
                for (int i = 1; i < timeline.size(); i++) {
                    if (!timeline.get(i).equals(curr)) {
                        blocks.add(new Block(curr, start, i));
                        curr = timeline.get(i);
                        start = i;
                    }
                }
                blocks.add(new Block(curr, start, timeline.size()));
            }
            int totalUnits = blocks.isEmpty() ? 10 : blocks.get(blocks.size() - 1).end;
            setPreferredSize(new Dimension(Math.max(700, totalUnits * 42 + 40), 90));
            revalidate();
            repaint();
        }

        private Color getColorFor(String label) {
            if ("CS".equals(label)) return new Color(229, 57, 53);
            if ("Idle".equals(label)) return new Color(189, 189, 189);
            return colorMap.computeIfAbsent(label, k -> palette[colorMap.size() % palette.length]);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (blocks.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int x = 20;
            int y = 18;
            int height = 40;
            int unitWidth = 42;

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("0", x - 3, y + height + 16);

            for (Block b : blocks) {
                int w = Math.max(28, (b.end - b.start) * unitWidth);
                g2.setColor(getColorFor(b.label));
                g2.fillRect(x, y, w, height);

                g2.setColor(Color.DARK_GRAY);
                g2.drawRect(x, y, w, height);

                g2.setColor("Idle".equals(b.label) ? Color.BLACK : Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int textX = x + (w - fm.stringWidth(b.label)) / 2;
                int textY = y + ((height - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(b.label, textX, textY);

                g2.setColor(Color.BLACK);
                String endStr = String.valueOf(b.end);
                g2.drawString(endStr, x + w - (fm.stringWidth(endStr) / 2), y + height + 16);

                x += w;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Gui().setVisible(true));
    }
}