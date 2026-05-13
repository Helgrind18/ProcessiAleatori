package gui;

import policy.LeastLoadedPolicy;
import policy.LoadBalancingPolicy;
import policy.RandomPolicy;
import policy.RoundRobinPolicy;
import simulation.SimulationAggregator;
import simulation.SimulationEngine;
import simulation.SimulationResult;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SimulationGUI extends JFrame {
    private final JTextField serversField = new JTextField("4", 8);
    private final JTextField queueSizeField = new JTextField("20", 8);
    private final JTextField durationField = new JTextField("10000", 8);
    private final JTextField lambdaField = new JTextField("5.0", 8);
    private final JTextField minServiceField = new JTextField("100", 8);
    private final JTextField maxServiceField = new JTextField("500", 8);
    private final JTextField runsField = new JTextField("5", 8);

    private final JComboBox<String> policyBox = new JComboBox<>(
            new String[]{"Least Loaded", "Round Robin", "Random"}
    );

    JComboBox<String> metricBox = new JComboBox<>(new String[] {
            "Avg Response (ms)",
            "Avg Wait (ms)",
            "Avg Service (ms)",
            "Throughput",
            "Utilization (%)",
            "Avg Queue Length",
            "Avg Users in System",
            "Completed",
            "Rejected"
    });
    private final JButton addScenarioButton = new JButton("Aggiungi scenario");
    private final JButton runAllButton = new JButton("Esegui tutti");
    private final JButton clearScenariosButton = new JButton("Pulisci scenari");
    private final JButton clearResultsButton = new JButton("Pulisci risultati");

    private final JProgressBar progressBar = new JProgressBar();
    private final JTextArea logArea = new JTextArea(7, 40);

    private final DefaultTableModel scenarioTableModel = new DefaultTableModel(
            new String[]{"Policy", "Servers", "Queue", "Duration", "Lambda", "MinSrv", "MaxSrv", "Runs"}, 0
    );

    private final JTable scenarioTable = new JTable(scenarioTableModel);

    private final SimulationTableModel resultTableModel = new SimulationTableModel();
    private final JTable resultsTable = new JTable(resultTableModel);

    private final ServerMetricsTableModel serverMetricsTableModel = new ServerMetricsTableModel();
    private final JTable serverMetricsTable = new JTable(serverMetricsTableModel);

    private final ChartPanel chartPanel = new ChartPanel();
    private final List<ScenarioConfig> scenarios = new ArrayList<>();

    public SimulationGUI() {
        setTitle("Simulatore Cloud Distribuito - Confronto Scenari");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        styleTables();

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildMainPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        metricBox.addActionListener(e -> {
            chartPanel.setMetric((String) metricBox.getSelectedItem());
            chartPanel.setResults(resultTableModel.getResults());
        });

        addScenarioButton.addActionListener(e -> addScenario());
        runAllButton.addActionListener(e -> runAllScenarios());
        clearScenariosButton.addActionListener(e -> clearScenarios());
        clearResultsButton.addActionListener(e -> clearResults());

        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        progressBar.setStringPainted(true);

        setSize(1450, 920);
        setMinimumSize(new Dimension(1200, 800));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void styleTables() {
        scenarioTable.setRowHeight(24);
        resultsTable.setRowHeight(24);
        serverMetricsTable.setRowHeight(24);

        scenarioTable.getTableHeader().setReorderingAllowed(false);
        resultsTable.getTableHeader().setReorderingAllowed(false);
        serverMetricsTable.getTableHeader().setReorderingAllowed(false);

        scenarioTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        resultsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        serverMetricsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        Font tableFont = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        Font headerFont = new Font(Font.SANS_SERIF, Font.BOLD, 12);

        scenarioTable.setFont(tableFont);
        resultsTable.setFont(tableFont);
        serverMetricsTable.setFont(tableFont);

        scenarioTable.getTableHeader().setFont(headerFont);
        resultsTable.getTableHeader().setFont(headerFont);
        serverMetricsTable.getTableHeader().setFont(headerFont);
    }

    private JPanel buildTopPanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Parametri scenario"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Numero server"), gbc);
        gbc.gridx = 1;
        inputPanel.add(serversField, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Max coda"), gbc);
        gbc.gridx = 3;
        inputPanel.add(queueSizeField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Durata (ms)"), gbc);
        gbc.gridx = 1;
        inputPanel.add(durationField, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Lambda"), gbc);
        gbc.gridx = 3;
        inputPanel.add(lambdaField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Service min (ms)"), gbc);
        gbc.gridx = 1;
        inputPanel.add(minServiceField, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Service max (ms)"), gbc);
        gbc.gridx = 3;
        inputPanel.add(maxServiceField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(new JLabel("Policy"), gbc);
        gbc.gridx = 1;
        inputPanel.add(policyBox, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Numero run"), gbc);
        gbc.gridx = 3;
        inputPanel.add(runsField, gbc);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        actionsPanel.add(addScenarioButton);
        actionsPanel.add(runAllButton);
        actionsPanel.add(clearScenariosButton);
        actionsPanel.add(clearResultsButton);
        actionsPanel.add(Box.createHorizontalStrut(20));
        actionsPanel.add(new JLabel("Grafico:"));
        actionsPanel.add(metricBox);

        container.add(inputPanel, BorderLayout.CENTER);
        container.add(actionsPanel, BorderLayout.SOUTH);

        return container;
    }

    private JPanel buildMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        JScrollPane scenarioScroll = new JScrollPane(scenarioTable);
        scenarioScroll.setBorder(BorderFactory.createTitledBorder("Scenari"));

        JScrollPane resultScroll = new JScrollPane(resultsTable);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Risultati medi"));

        JScrollPane serverMetricsScroll = new JScrollPane(serverMetricsTable);
        serverMetricsScroll.setBorder(BorderFactory.createTitledBorder("Metriche server per scenario"));

        JSplitPane resultSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, resultScroll, serverMetricsScroll);
        resultSplit.setResizeWeight(0.50);

        JSplitPane topTablesSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scenarioScroll, resultSplit);
        topTablesSplit.setResizeWeight(0.32);

        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBorder(BorderFactory.createTitledBorder("Grafico"));
        chartContainer.add(chartPanel, BorderLayout.CENTER);

        JSplitPane verticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topTablesSplit, chartContainer);
        verticalSplit.setResizeWeight(0.42);

        panel.add(verticalSplit, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Log"));
        logScroll.setPreferredSize(new Dimension(200, 140));

        panel.add(progressBar, BorderLayout.NORTH);
        panel.add(logScroll, BorderLayout.CENTER);

        return panel;
    }

    private void addScenario() {
        try {
            ScenarioConfig config = readScenarioFromFields();
            scenarios.add(config);
            scenarioTableModel.addRow(config.toRow());
            appendLog("Scenario aggiunto: " + config);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private ScenarioConfig readScenarioFromFields() {
        int numberOfServers = Integer.parseInt(serversField.getText().trim());
        int maxQueueSize = Integer.parseInt(queueSizeField.getText().trim());
        long duration = Long.parseLong(durationField.getText().trim());
        double lambda = Double.parseDouble(lambdaField.getText().trim());
        long minService = Long.parseLong(minServiceField.getText().trim());
        long maxService = Long.parseLong(maxServiceField.getText().trim());
        int numberOfRuns = Integer.parseInt(runsField.getText().trim());
        String policyName = (String) policyBox.getSelectedItem();

        if (numberOfServers <= 0) throw new IllegalArgumentException("Numero server deve essere > 0");
        if (maxQueueSize <= 0) throw new IllegalArgumentException("Max coda deve essere > 0");
        if (duration <= 0) throw new IllegalArgumentException("Durata deve essere > 0");
        if (lambda <= 0) throw new IllegalArgumentException("Lambda deve essere > 0");
        if (numberOfRuns <= 0) throw new IllegalArgumentException("Numero run deve essere > 0");
        if (minService < 0 || maxService < minService) {
            throw new IllegalArgumentException("Intervallo service time non valido");
        }

        return new ScenarioConfig(
                numberOfServers,
                maxQueueSize,
                duration,
                lambda,
                minService,
                maxService,
                policyName,
                numberOfRuns
        );
    }

    private void runAllScenarios() {
        if (scenarios.isEmpty()) {
            showError("Aggiungi almeno uno scenario.");
            return;
        }

        disableControls();

        int totalRuns = 0;
        for (ScenarioConfig s : scenarios) {
            totalRuns += s.getNumberOfRuns();
        }

        progressBar.setMinimum(0);
        progressBar.setMaximum(totalRuns);
        progressBar.setValue(0);

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                SwingUtilities.invokeLater(() -> {
                    resultTableModel.clear();
                    serverMetricsTableModel.clear();
                });

                int completedRuns = 0;

                for (int i = 0; i < scenarios.size(); i++) {
                    ScenarioConfig scenario = scenarios.get(i);
                    publish("Scenario " + (i + 1) + "/" + scenarios.size() + ": " + scenario);

                    List<SimulationResult> runResults = new ArrayList<>();

                    for (int run = 1; run <= scenario.getNumberOfRuns(); run++) {
                        publish("  Run " + run + "/" + scenario.getNumberOfRuns() + " in esecuzione...");

                        try {
                            LoadBalancingPolicy policy = createPolicy(scenario.getPolicyName());

                            SimulationEngine engine = new SimulationEngine(
                                    scenario.getNumberOfServers(),
                                    scenario.getMaxQueueSize(),
                                    scenario.getDurationMillis(),
                                    scenario.getLambda(),
                                    scenario.getMinServiceTime(),
                                    scenario.getMaxServiceTime(),
                                    policy
                            );

                            SimulationResult result = engine.runSimulation();
                            runResults.add(result);
                            publish("  Run " + run + " completato.");
                        } catch (Exception ex) {
                            publish("  Errore nel run " + run + ": " + ex.getMessage());
                        }

                        completedRuns++;
                        setProgress(completedRuns);
                    }

                    if (!runResults.isEmpty()) {
                        SimulationResult avgResult = SimulationAggregator.averageResults(runResults);
                        SwingUtilities.invokeLater(() -> {
                            resultTableModel.addResult(avgResult);
                            serverMetricsTableModel.setResults(resultTableModel.getResults());
                        });
                        publish("Scenario completato. Media calcolata su " + runResults.size() + " run.");
                    } else {
                        publish("Scenario fallito: nessun run valido.");
                    }
                }

                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String msg : chunks) {
                    appendLog(msg);
                }
                progressBar.setValue(getProgress());
                chartPanel.setMetric((String) metricBox.getSelectedItem());
                chartPanel.setResults(resultTableModel.getResults());
            }

            @Override
            protected void done() {
                progressBar.setValue(progressBar.getMaximum());
                appendLog("Tutte le simulazioni completate.");
                chartPanel.setMetric((String) metricBox.getSelectedItem());
                chartPanel.setResults(resultTableModel.getResults());
                enableControls();
            }
        };

        worker.execute();
    }

    private LoadBalancingPolicy createPolicy(String policyName) {
        if ("Round Robin".equals(policyName)) {
            return new RoundRobinPolicy();
        }
        if ("Random".equals(policyName)) {
            return new RandomPolicy();
        }
        return new LeastLoadedPolicy();
    }

    private void clearScenarios() {
        scenarios.clear();
        scenarioTableModel.setRowCount(0);
        appendLog("Scenari rimossi.");
    }

    private void clearResults() {
        resultTableModel.clear();
        serverMetricsTableModel.clear();
        chartPanel.setResults(resultTableModel.getResults());
        logArea.setText("");
        progressBar.setValue(0);
    }

    private void disableControls() {
        addScenarioButton.setEnabled(false);
        runAllButton.setEnabled(false);
        clearScenariosButton.setEnabled(false);
        clearResultsButton.setEnabled(false);
    }

    private void enableControls() {
        addScenarioButton.setEnabled(true);
        runAllButton.setEnabled(true);
        clearScenariosButton.setEnabled(true);
        clearResultsButton.setEnabled(true);
    }

    private void appendLog(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Errore", JOptionPane.ERROR_MESSAGE);
    }
}