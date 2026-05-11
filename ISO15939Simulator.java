import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

class Metric {
    private String name;
    private double coefficient;
    private boolean higherIsBetter;
    private double minRange;
    private double maxRange;
    private String unit;
    private double rawValue;

    public Metric(String name, double coefficient, boolean higherIsBetter, double minRange, double maxRange, String unit, double rawValue) {
        this.name = name;
        this.coefficient = coefficient;
        this.higherIsBetter = higherIsBetter;
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.unit = unit;
        this.rawValue = rawValue;
    }

    public String getName() { return name; }
    public double getCoefficient() { return coefficient; }
    public String getDirectionString() { return higherIsBetter ? "Higher \u2191" : "Lower \u2193"; }
    public String getRangeString() { return (int)minRange + "-" + (int)maxRange; }
    public String getUnit() { return unit; }
    public double getRawValue() { return rawValue; }

    public double calculateScore() {
        double score = higherIsBetter 
            ? 1 + (rawValue - minRange) / (maxRange - minRange) * 4 
            : 5 - (rawValue - minRange) / (maxRange - minRange) * 4;
        score = Math.max(1.0, Math.min(5.0, score));
        return Math.round(score * 2) / 2.0;
    }
}

class Dimension {
    private String name;
    private double coefficient;
    private List<Metric> metrics;

    public Dimension(String name, double coefficient) {
        this.name = name;
        this.coefficient = coefficient;
        this.metrics = new ArrayList<>();
    }

    public void addMetric(Metric metric) { this.metrics.add(metric); }
    public String getName() { return name; }
    public double getCoefficient() { return coefficient; }
    public List<Metric> getMetrics() { return metrics; }
    public String getDisplayName() { return name + " (" + (int)coefficient + "%)"; }

    public double calculateDimensionScore() {
        double total = 0;
        for (Metric m : metrics) {
            total += m.calculateScore() * (m.getCoefficient() / 100.0);
        }
        return total;
    }
}

class ScenarioDataset {
    public static List<Dimension> getEducationScenario() {
        List<Dimension> dimensions = new ArrayList<>();

        Dimension usability = new Dimension("Usability", 25);
        usability.addMetric(new Metric("SUS score", 50, true, 0, 100, "points", 89));
        usability.addMetric(new Metric("Onboarding time", 50, false, 0, 60, "min", 5));
        dimensions.add(usability);

        Dimension performance = new Dimension("Perf. Efficiency", 20);
        performance.addMetric(new Metric("Video start time", 50, false, 0, 15, "sec", 2));
        performance.addMetric(new Metric("Concurrent exams", 50, true, 0, 600, "users", 450));
        dimensions.add(performance);

        Dimension accessibility = new Dimension("Accessibility", 20);
        accessibility.addMetric(new Metric("WCAG compliance", 50, true, 0, 100, "%", 95));
        accessibility.addMetric(new Metric("Screen reader score", 50, true, 0, 100, "%", 80));
        dimensions.add(accessibility);

        Dimension reliability = new Dimension("Reliability", 20);
        reliability.addMetric(new Metric("Uptime", 50, true, 95, 100, "%", 99.9));
        reliability.addMetric(new Metric("MTTR", 50, false, 0, 120, "min", 30));
        dimensions.add(reliability);

        Dimension funcSuitability = new Dimension("Func. Suitability", 15);
        funcSuitability.addMetric(new Metric("Feature completion", 50, true, 0, 100, "%", 100));
        funcSuitability.addMetric(new Metric("Submit rate", 50, true, 0, 100, "%", 92));
        dimensions.add(funcSuitability);

        return dimensions;
    }
}

class SessionModel {
    private String username, school, sessionName;
    public void setProfileData(String u, String s, String sn) { username=u; school=s; sessionName=sn; }
    public boolean isComplete() {
        return username != null && !username.trim().isEmpty() &&
               school != null && !school.trim().isEmpty() &&
               sessionName != null && !sessionName.trim().isEmpty();
    }
}

public class ISO15939Simulator extends JFrame {
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private SessionModel sessionModel = new SessionModel();
    private List<Dimension> scenarioData = ScenarioDataset.getEducationScenario();
    
    private JPanel stepIndicatorPanel;
    private JLabel[] stepLabels;
    private int currentStepIndex = 0;
    private final String[] STEP_NAMES = {"Profile", "Define", "Plan", "Collect", "Analyse"};

    public ISO15939Simulator() {
        setTitle("ISO 15939 Measurement Process Simulator");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        buildStepIndicator();
        add(stepIndicatorPanel, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createProfileStep(), "Step0");
        mainPanel.add(createDefineStep(), "Step1");
        mainPanel.add(createPlanStep(), "Step2");
        mainPanel.add(createCollectStep(), "Step3");
        mainPanel.add(createAnalyseStep(), "Step4");

        add(mainPanel, BorderLayout.CENTER);
        updateStepIndicator();
    }

    // --- STEP INDICATOR UI ---
    private void buildStepIndicator() {
        stepIndicatorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        stepIndicatorPanel.setBackground(new Color(230, 230, 230));
        stepIndicatorPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.GRAY));
        
        stepLabels = new JLabel[STEP_NAMES.length];
        for (int i = 0; i < STEP_NAMES.length; i++) {
            stepLabels[i] = new JLabel(STEP_NAMES[i]);
            stepLabels[i].setFont(new Font("Arial", Font.PLAIN, 14));
            stepIndicatorPanel.add(stepLabels[i]);
            if (i < STEP_NAMES.length - 1) {
                stepIndicatorPanel.add(new JLabel(" \u2192 "));
            }
        }
    }

    private void updateStepIndicator() {
        for (int i = 0; i < stepLabels.length; i++) {
            if (i < currentStepIndex) {
                stepLabels[i].setText("\u2713 " + STEP_NAMES[i]); 
                stepLabels[i].setFont(new Font("Arial", Font.PLAIN, 14));
                stepLabels[i].setForeground(new Color(34, 139, 34));
            } else if (i == currentStepIndex) {
                stepLabels[i].setText(STEP_NAMES[i]);
                stepLabels[i].setFont(new Font("Arial", Font.BOLD, 15));
                stepLabels[i].setForeground(Color.BLACK); 
            } else {
                stepLabels[i].setText(STEP_NAMES[i]);
                stepLabels[i].setFont(new Font("Arial", Font.PLAIN, 14));
                stepLabels[i].setForeground(Color.GRAY);
            }
        }
    }

    private void nextStep() {
        if (currentStepIndex < STEP_NAMES.length - 1) {
            currentStepIndex++;
            cardLayout.show(mainPanel, "Step" + currentStepIndex);
            updateStepIndicator();
        }
    }

    private JPanel createProfileStep() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JTextField txtUser = new JTextField(20);
        JTextField txtSchool = new JTextField(20);
        JTextField txtSession = new JTextField(20);

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; panel.add(txtUser, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("School:"), gbc);
        gbc.gridx = 1; panel.add(txtSchool, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Session Name:"), gbc);
        gbc.gridx = 1; panel.add(txtSession, gbc);

        JButton btnNext = new JButton("Next Step");
        gbc.gridx = 1; gbc.gridy = 3; panel.add(btnNext, gbc);

        btnNext.addActionListener((ActionEvent e) -> {
            sessionModel.setProfileData(txtUser.getText(), txtSchool.getText(), txtSession.getText());
            if (!sessionModel.isComplete()) {
                JOptionPane.showMessageDialog(this, "Please fill out all fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            } else {
                nextStep();
            }
        });
        return panel;
    }

    private JPanel createDefineStep() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0;
        
        panel.add(new JLabel("Quality Type: Product Quality"), gbc);
        gbc.gridy++;
        panel.add(new JLabel("Mode: Education"), gbc);
        gbc.gridy++;
        panel.add(new JLabel("Scenario: Scenario C (System Metrics)"), gbc);
        
        JButton btnNext = new JButton("Confirm Scenario & Proceed");
        gbc.gridy++; panel.add(btnNext, gbc);
        btnNext.addActionListener(e -> nextStep());
        return panel;
    }

    private JPanel createPlanStep() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Step 3: Plan Measurement (Read-only Dimensions & Metrics)", SwingConstants.CENTER), BorderLayout.NORTH);

        String[] cols = {"Dimension", "Metric", "Coeff.", "Direction", "Range", "Unit"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        for (Dimension dim : scenarioData) {
            boolean first = true;
            for (Metric m : dim.getMetrics()) {
                model.addRow(new Object[]{
                    first ? dim.getDisplayName() : "", m.getName(), (int)m.getCoefficient(), m.getDirectionString(), m.getRangeString(), m.getUnit()
                });
                first = false;
            }
        }
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        
        JButton btnNext = new JButton("Next: Collect Data");
        btnNext.addActionListener(e -> nextStep());
        panel.add(btnNext, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCollectStep() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Step 4: Collect Data (Scores Automatically Calculated 1-5)", SwingConstants.CENTER), BorderLayout.NORTH);

        String[] cols = {"Metric", "Direction", "Raw Value", "Score (1-5)", "Weight"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        for (Dimension dim : scenarioData) {
            for (Metric m : dim.getMetrics()) {
                model.addRow(new Object[]{ m.getName(), m.getDirectionString(), m.getRawValue(), m.calculateScore(), m.getCoefficient() + "%" });
            }
        }
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        
        JButton btnNext = new JButton("Next: Analyse Results");
        btnNext.addActionListener(e -> nextStep());
        panel.add(btnNext, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createAnalyseStep() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top: Averages Table
        String[] cols = {"Dimension", "Weighted Score (out of 5)", "Dimension Weight"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        double totalSystemScore = 0;
        
        for (Dimension dim : scenarioData) {
            double dimScore = dim.calculateDimensionScore();
            model.addRow(new Object[]{ dim.getName(), String.format("%.2f", dimScore), (int)dim.getCoefficient() + "%" });
            totalSystemScore += dimScore * (dim.getCoefficient() / 100.0);
        }
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        
        JLabel lblTotal = new JLabel("OVERALL SYSTEM SCORE: " + String.format("%.2f", totalSystemScore) + " / 5.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(lblTotal, BorderLayout.SOUTH);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        // Center: Radar Chart (Bonus)
        panel.add(new RadarChartPanel(scenarioData), BorderLayout.CENTER);

        JButton btnFinish = new JButton("Finish / Restart");
        btnFinish.addActionListener(e -> {
            currentStepIndex = 0;
            cardLayout.show(mainPanel, "Step0");
            updateStepIndicator();
        });
        panel.add(btnFinish, BorderLayout.SOUTH);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ISO15939Simulator().setVisible(true));
    }
}

class RadarChartPanel extends JPanel {
    private List<Dimension> dimensions;

    public RadarChartPanel(List<Dimension> dimensions) {
        this.dimensions = dimensions;
        setBackground(Color.WHITE);
        setPreferredSize(new java.awt.Dimension(500, 400));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int maxRadius = Math.min(centerX, centerY) - 50; 
        int numAxes = dimensions.size();

        g2d.setColor(Color.LIGHT_GRAY);
        for (int score = 1; score <= 5; score++) {
            int currentRadius = (int) ((score / 5.0) * maxRadius);
            Polygon poly = new Polygon();
            for (int i = 0; i < numAxes; i++) {
                double angle = i * 2 * Math.PI / numAxes - Math.PI / 2;
                poly.addPoint((int)(centerX + Math.cos(angle) * currentRadius), (int)(centerY + Math.sin(angle) * currentRadius));
            }
            g2d.drawPolygon(poly);
            // Draw scale labels on the first axis
            g2d.drawString(String.valueOf(score), centerX, centerY - currentRadius);
        }

        g2d.setColor(Color.GRAY);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        for (int i = 0; i < numAxes; i++) {
            double angle = i * 2 * Math.PI / numAxes - Math.PI / 2;
            int xLine = (int)(centerX + Math.cos(angle) * maxRadius);
            int yLine = (int)(centerY + Math.sin(angle) * maxRadius);
            g2d.drawLine(centerX, centerY, xLine, yLine);

            int xLabel = (int)(centerX + Math.cos(angle) * (maxRadius + 15));
            int yLabel = (int)(centerY + Math.sin(angle) * (maxRadius + 15));
            g2d.setColor(Color.BLACK);
            g2d.drawString(dimensions.get(i).getName(), xLabel - 30, yLabel);
            g2d.setColor(Color.GRAY);
        }

        Polygon dataPoly = new Polygon();
        for (int i = 0; i < numAxes; i++) {
            double score = dimensions.get(i).calculateDimensionScore();
            double angle = i * 2 * Math.PI / numAxes - Math.PI / 2;
            int r = (int) ((score / 5.0) * maxRadius);
            dataPoly.addPoint((int)(centerX + Math.cos(angle) * r), (int)(centerY + Math.sin(angle) * r));
        }

        g2d.setColor(new Color(0, 102, 204, 100)); 
        g2d.fillPolygon(dataPoly);
        g2d.setColor(new Color(0, 102, 204));      
        g2d.setStroke(new BasicStroke(3f));
        g2d.drawPolygon(dataPoly);
    }
}