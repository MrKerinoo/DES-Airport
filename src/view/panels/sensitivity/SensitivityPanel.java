package view.panels.sensitivity;

import core.AirportCore;
import core.EventCore;
import view.graph.Graph;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static core.AirportCore.WARMUP_TIME;

public class SensitivityPanel extends JPanel {
    private final AirportCore eventCore;
    private Graph graph;
    private JTextField fieldStartCapacity;
    private JTextField fieldValuesCount;
    private JTextField fieldReplications;
    private JButton btnStart;
    private JButton btnStop;
    private volatile boolean isAnalysisRunning = false;

    public SensitivityPanel(EventCore eventCore) {
        this.eventCore = (AirportCore) eventCore;
        this.setLayout(new BorderLayout(5, 5));

        JPanel topControl = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topControl.setBorder(BorderFactory.createEtchedBorder());

        topControl.add(new JLabel("Kapacita:"));
        this.fieldStartCapacity = new JTextField("5709", 5);
        topControl.add(this.fieldStartCapacity);

        topControl.add(new JLabel("Počet bodov"));
        this.fieldValuesCount = new JTextField("50", 5);
        topControl.add(this.fieldValuesCount);

        topControl.add(new JLabel("Replikácie"));
        this.fieldReplications = new JTextField("1000", 5);
        topControl.add(this.fieldReplications);

        this.btnStart = new JButton("Spustiť");
        topControl.add(this.btnStart);

        this.btnStop = new JButton("Ukončiť");
        this.btnStop.setForeground(Color.RED);
        this.btnStop.setEnabled(false);
        topControl.add(this.btnStop);

        this.add(topControl, BorderLayout.NORTH);

        this.graph = new Graph("Priemerný čas cestujúceho na kontrole pri kapacite");
        this.add(this.graph.getChartPanel(), BorderLayout.CENTER);

        this.btnStart.addActionListener(e -> this.startAnalysis());

        this.btnStop.addActionListener(e -> {
            this.isAnalysisRunning = false;
            this.eventCore.setIsRunning(false);
            this.eventCore.setIsPaused(false);
            this.btnStop.setEnabled(false);
        });
    }

    private void startAnalysis() {
        new Thread(() -> {
            List<String[]> csvData = new ArrayList<>();
            this.isAnalysisRunning = true;

            try {
                SwingUtilities.invokeLater(() -> {
                    this.btnStart.setEnabled(false);
                    this.btnStop.setEnabled(true);
                });

                double baseCap = Double.parseDouble(this.fieldStartCapacity.getText());
                int steps = Integer.parseInt(this.fieldValuesCount.getText());
                int replications = Integer.parseInt(this.fieldReplications.getText());

                double minCap = baseCap * 0.90;
                double maxCap = baseCap * 1.1;
                double stepSize = (steps > 1) ? (maxCap - minCap) / (steps - 1) : 0;

                this.graph.reset();

                for (int i = 0; i < steps; i++) {
                    if (!this.isAnalysisRunning) break;

                    double currentCap = minCap + (i * stepSize);
                    this.eventCore.setCapacity(currentCap);
                    this.eventCore.setIsWarmupFind(false);
                    this.eventCore.setMaxTime(86_400 + WARMUP_TIME);

                    this.eventCore.runSimulation(replications);

                    if (!this.isAnalysisRunning) break;

                    double avgTime = this.eventCore.getGlobalTotalTimeInSystem().getMean();
                    double avgBaggage = this.eventCore.getGlobalMeanPassengerCountInUnloadingQue().getMean();
                    double avgInspection = this.eventCore.getGlobalMeanPassengerCountInLoadingQue().getMean();

                    boolean status = (avgTime <= 600) && (avgBaggage <= 10) && (avgInspection <= 20);

                    csvData.add(new String[]{
                            String.format("%.2f", currentCap),
                            String.format("%.4f", avgTime),
                            String.format("%.4f", avgBaggage),
                            String.format("%.4f", avgInspection),
                            String.valueOf(status).toUpperCase()
                    });

                    SwingUtilities.invokeLater(() -> {
                        this.graph.addPoint(currentCap, avgTime, "Priemerný čas");
                    });
                }

                // Exportujeme len ak sme niečo nazbierali
                if (!csvData.isEmpty()) {
                    this.exportSensitivityToCSV(csvData);
                }

                SwingUtilities.invokeLater(() -> {
                    if (this.isAnalysisRunning) {
                        JOptionPane.showMessageDialog(this, "Analýza dokončená. Dáta uložené v data/sensitivity/results.csv");
                    } else {
                        JOptionPane.showMessageDialog(this, "Analýza bola prerušená.");
                    }
                    this.btnStart.setEnabled(true);
                    this.btnStop.setEnabled(false);
                });

            } catch (Exception ex) {
                ex.printStackTrace();
                SwingUtilities.invokeLater(() -> {
                    this.btnStart.setEnabled(true);
                    this.btnStop.setEnabled(false);
                });
            } finally {
                this.isAnalysisRunning = false;
            }
        }).start();
    }

    private void exportSensitivityToCSV(List<String[]> data) {
        File folder = new File("data/sensitivity");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        this.writeSensitivityCsvFile("data/sensitivity/results.csv", data);
    }

    private void writeSensitivityCsvFile(String path, List<String[]> data) {
        try (java.io.FileWriter writer = new java.io.FileWriter(path)) {
            writer.write("Kapacita;Priemerny cas v systéme;Priemerny pocet caka na batozinu;Priemerny pocet caka na prehliadku;Status\n");

            for (String[] row : data) {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < row.length; i++) {
                    String value = (i < 4) ? row[i].replace('.', ',') : row[i];
                    line.append(value);
                    if (i < row.length - 1) {
                        line.append(";");
                    }
                }
                writer.write(line + "\n");
            }
        } catch (java.io.IOException e) {
            System.err.println("Chyba pri zápise CSV: " + e.getMessage());
        }
    }
}