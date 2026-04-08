package view.panels.capacity;

import core.AirportCore;
import core.EventCore;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

import static core.AirportCore.WARMUP_TIME;

public class CapacityPanel extends JPanel {
    private final AirportCore eventCore;
    private JTextField fMinCap, fMaxCap, fReplications;
    private JButton btnStart;
    private JButton btnStop;
    private JProgressBar progressBar;
    private DefaultTableModel tableModel;
    private volatile boolean isAnalysisRunning = false;

    public CapacityPanel(EventCore eventCore) {
        this.eventCore = (AirportCore) eventCore;
        this.setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Nastavenia"));

        inputPanel.add(new JLabel("Kapacita OD:"));
        this.fMinCap = new JTextField("5707", 6);
        inputPanel.add(this.fMinCap);

        inputPanel.add(new JLabel("Kapacita DO:"));
        this.fMaxCap = new JTextField("5712", 6);
        inputPanel.add(this.fMaxCap);

        inputPanel.add(new JLabel("Replikácie:"));
        this.fReplications = new JTextField("1000", 5);
        inputPanel.add(this.fReplications);

        this.btnStart = new JButton("Spustiť");
        inputPanel.add(this.btnStart);

        this.btnStop = new JButton("Ukončiť");
        this.btnStop.setForeground(Color.RED);
        this.btnStop.setEnabled(false);
        inputPanel.add(this.btnStop);

        this.progressBar = new JProgressBar(0, 100);
        this.progressBar.setStringPainted(true);
        this.progressBar.setPreferredSize(new Dimension(200, 20));
        inputPanel.add(this.progressBar);

        this.add(inputPanel, BorderLayout.NORTH);

        String[] columns = {"Kapacita", "Čas v systéme", "Batožina (Rad)", "Prehliadka (Rad)", "STATUS"};
        this.tableModel = new DefaultTableModel(columns, 0);
        JTable resultsTable = new JTable(this.tableModel);
        this.add(new JScrollPane(resultsTable), BorderLayout.CENTER);

        this.btnStart.addActionListener(e -> this.runFixAnalysis());

        this.btnStop.addActionListener(e -> {
            this.isAnalysisRunning = false;
            this.eventCore.setIsRunning(false);
            this.eventCore.setIsPaused(false);
            this.btnStop.setEnabled(false);
        });
    }

    private void runFixAnalysis() {
        new Thread(() -> {
            this.isAnalysisRunning = true;
            List<String[]> csvData = new ArrayList<>();

            try {
                SwingUtilities.invokeLater(() -> {
                    this.btnStart.setEnabled(false);
                    this.btnStop.setEnabled(true);
                    this.tableModel.setRowCount(0);
                });

                int min = Integer.parseInt(this.fMinCap.getText());
                int max = Integer.parseInt(this.fMaxCap.getText());
                int replications = Integer.parseInt(this.fReplications.getText());

                int totalSteps = (max - min) + 1;
                SwingUtilities.invokeLater(() -> {
                    this.progressBar.setMaximum(totalSteps);
                    this.progressBar.setValue(0);
                });

                for (int currentCap = min; currentCap <= max; currentCap++) {
                    if (!this.isAnalysisRunning) break;

                    this.eventCore.setCapacity(currentCap);
                    this.eventCore.setIsWarmupFind(false);
                    this.eventCore.setMaxTime(86_400 + WARMUP_TIME);

                    this.eventCore.runSimulation(replications);

                    if (!this.isAnalysisRunning) break;

                    double avgTime = this.eventCore.getGlobalTotalTimeInSystem().getMean();
                    double avgBaggage = this.eventCore.getGlobalMeanPassengerCountInUnloadingQue().getMean();
                    double avgInspection = this.eventCore.getGlobalMeanPassengerCountInLoadingQue().getMean();

                    boolean status = (avgTime <= 600) && (avgBaggage <= 10) && (avgInspection <= 20);
                    String statusStr = status ? "VYHOVUJE" : "NEVYHOVUJE";

                    String[] row = {
                            String.valueOf(currentCap),
                            String.format("%.2f s", avgTime),
                            String.format("%.2f", avgBaggage),
                            String.format("%.2f", avgInspection),
                            statusStr
                    };

                    SwingUtilities.invokeLater(() -> {
                        this.tableModel.addRow(row);
                        this.progressBar.setValue(this.progressBar.getValue() + 1);
                    });

                    csvData.add(new String[]{
                            String.valueOf(currentCap),
                            String.format("%.4f", avgTime).replace('.', ','),
                            String.format("%.4f", avgBaggage).replace('.', ','),
                            String.format("%.4f", avgInspection).replace('.', ','),
                            statusStr
                    });
                }

                if (!csvData.isEmpty()) {
                    this.exportToCSV(csvData);
                }

                SwingUtilities.invokeLater(() -> {
                    if (this.isAnalysisRunning) {
                        JOptionPane.showMessageDialog(this, "Analýza dokončená!");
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

    private void exportToCSV(List<String[]> data) {
        File folder = new File("data/capacity");
        if (!folder.exists()) {
            folder.mkdirs();
        }

        try (FileWriter writer = new FileWriter("data/capacity/result.csv")) {
            writer.write("Kapacita;Cas;Batozina;Prehliadka;Status\n");
            for (String[] row : data) {
                writer.write(String.join(";", row) + "\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}