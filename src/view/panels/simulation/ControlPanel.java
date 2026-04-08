package view.panels.simulation;

import core.AirportCore;
import core.CoreObserver;
import core.EventCore;
import view.dialog.TrayCapacityDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Hashtable;

import static utils.TimeUtils.formatTime;
import static core.AirportCore.WARMUP_TIME;

public class ControlPanel extends JPanel implements CoreObserver {
    private final EventCore eventCore;
    private final LoggerPanel loggerPanel;
    private final StatisticsPanel statisticsPanel;

    private final JTextField replicationInput;
    private final JTextField capacityInput;
    private final JCheckBox watchModeBox;
    private final JCheckBox warmupFindBox;
    private final JLabel timeLabel;
    private final JLabel replicationLabel;

    private final JButton startBtn;
    private final JButton pauseBtn;
    private final JButton stopBtn;
    private final JSlider speedSlider;

    private final int[] msValues = {
            600,         // 0.5x (300ms / 0.5)
            300,         // 1x
            150, 100, 60, // 2x, 3x, 5x
            30, 15, 10,  // 10x, 20x, 30x
            7, 1         // 40x, MAX
    };

    private final String[] labels = {
            "0.5x",
            "1x",
            "2x", "3x", "5x",
            "10x", "20x", "30x",
            "40x", "MAX"
    };

    public ControlPanel(EventCore eventCore, LoggerPanel loggerPanel, StatisticsPanel statisticsPanel) {
        this.eventCore = eventCore;
        this.loggerPanel = loggerPanel;
        this.statisticsPanel = statisticsPanel;
        this.setLayout(new BorderLayout());
        this.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel controlsWrapper = new JPanel(new BorderLayout());
        controlsWrapper.setBorder(BorderFactory.createEtchedBorder());

        JPanel mainRow = new JPanel(new BorderLayout());

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        this.startBtn = new JButton("Spustiť");
        this.replicationInput = new JTextField("1", 4);
        this.capacityInput = new JTextField("5760", 5);

        this.watchModeBox = new JCheckBox("Vizualizácia");
        this.watchModeBox.setSelected(this.eventCore.getIsWatching());

        this.warmupFindBox = new JCheckBox("Hľadanie zahrievania");
        AirportCore core = (AirportCore) this.eventCore;
        this.warmupFindBox.setSelected(core.getIsWarmupFind());

        leftPanel.add(this.startBtn);
        leftPanel.add(new JLabel("Replikácie:"));
        leftPanel.add(this.replicationInput);
        leftPanel.add(new JLabel("Kapacita:"));
        leftPanel.add(this.capacityInput);
        leftPanel.add(this.watchModeBox);
        leftPanel.add(this.warmupFindBox);

        Hashtable<Integer, JLabel> labelTable = new Hashtable<>();
        for (int i = 0; i < this.labels.length; i++) {
            labelTable.put(i, new JLabel(this.labels[i]));
        }

        this.speedSlider = new JSlider(0, this.msValues.length - 1, 1);
        this.speedSlider.setPreferredSize(new Dimension(350, 45));
        this.speedSlider.setPaintTicks(true);
        this.speedSlider.setMajorTickSpacing(1);
        this.speedSlider.setLabelTable(labelTable);
        this.speedSlider.setPaintLabels(true);
        this.speedSlider.setSnapToTicks(true);
        this.speedSlider.setEnabled(this.watchModeBox.isSelected());

        leftPanel.add(new JLabel("Rýchlosť:"));
        leftPanel.add(this.speedSlider);

        // STRED: Kontajner pre časový štvorec a replikácie vedľa seba
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 12));

        this.timeLabel = new JLabel("Čas: 00:00:00 s");
        this.timeLabel.setFont(new Font("Monospaced", Font.BOLD, 18));

        JPanel timeSquare = new JPanel(new GridBagLayout());
        timeSquare.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.GRAY, 1),
                new EmptyBorder(5, 15, 5, 15)
        ));
        timeSquare.setBackground(Color.WHITE);
        timeSquare.add(this.timeLabel);

        this.replicationLabel = new JLabel("Replikácia: 0 / 0");
        this.replicationLabel.setFont(new Font("Monospaced", Font.BOLD, 14));

        centerPanel.add(timeSquare);
        centerPanel.add(this.replicationLabel);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        this.pauseBtn = new JButton("Pozastaviť");
        this.pauseBtn.setEnabled(false);
        this.stopBtn = new JButton("Ukončiť");
        this.stopBtn.setForeground(Color.RED);
        this.stopBtn.setEnabled(false);
        rightPanel.add(this.pauseBtn);
        rightPanel.add(this.stopBtn);

        mainRow.add(leftPanel, BorderLayout.WEST);
        mainRow.add(centerPanel, BorderLayout.CENTER);
        mainRow.add(rightPanel, BorderLayout.EAST);

        controlsWrapper.add(mainRow, BorderLayout.CENTER);
        this.add(controlsWrapper, BorderLayout.NORTH);

        setupActions();
    }

    private void setupActions() {
        this.speedSlider.addChangeListener(e -> {
            if (!this.speedSlider.getValueIsAdjusting()) {
                this.eventCore.setSleepTime(this.msValues[this.speedSlider.getValue()]);
            }
        });

        this.watchModeBox.addActionListener(e -> {
            boolean selected = this.watchModeBox.isSelected();
            this.eventCore.setWatchingMode(selected);
            this.speedSlider.setEnabled(selected);
        });

        this.warmupFindBox.addActionListener(e -> {
            AirportCore core = (AirportCore) this.eventCore;
            core.setIsWarmupFind(this.warmupFindBox.isSelected());
        });

        this.startBtn.addActionListener(e -> {
            try {
                int count = Integer.parseInt(this.replicationInput.getText());
                double capacityValue = Double.parseDouble(this.capacityInput.getText());

                Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
                TrayCapacityDialog dialog = new TrayCapacityDialog(parent);
                dialog.setVisible(true);

                if (!dialog.isConfirmed()) return;

                AirportCore core = (AirportCore) this.eventCore;
                core.setCapacity(capacityValue);
                core.setInfeedCapacity(dialog.getInputTrayCap());
                core.setOutfeedCapacity(dialog.getOutputTrayCap());
                core.setIsWarmupFind(this.warmupFindBox.isSelected());

                this.loggerPanel.clearLog();
                this.statisticsPanel.clearLocalStatistics();
                this.statisticsPanel.clearGlobalStatistics();

                if (this.eventCore.getIsWarmupFind()) {
                    this.eventCore.setMaxTime(2_678_400);
                } else {
                    this.eventCore.setMaxTime(86_400 + WARMUP_TIME);
                }

                this.setSimulationRunning(true);

                new Thread(() -> {
                    try {
                        this.eventCore.runSimulation(count);
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }).start();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Zadaj platné číselné hodnoty!");
            }
        });

        this.pauseBtn.addActionListener(e -> {
            boolean newState = !this.eventCore.getIsPaused();
            this.eventCore.setIsPaused(newState);
            this.pauseBtn.setText(newState ? "Pokračovať" : "Pozastaviť");
        });

        this.stopBtn.addActionListener(e -> {
            this.eventCore.setIsRunning(false);
            this.eventCore.setIsPaused(false);
            this.setSimulationRunning(false);
        });
    }

    private void setSimulationRunning(boolean running) {
        this.replicationInput.setEnabled(!running);
        this.capacityInput.setEnabled(!running);
        this.warmupFindBox.setEnabled(!running);
        this.startBtn.setEnabled(!running);
        this.pauseBtn.setEnabled(running);
        this.stopBtn.setEnabled(running);
        this.watchModeBox.setEnabled(true);
        if (!running) {
            this.pauseBtn.setText("Pozastaviť");
        }
    }

    @Override
    public void refresh(EventCore eventCore) {
        SwingUtilities.invokeLater(() -> {
            int currentToDisplay = Math.min(eventCore.getCurrentReplication(), eventCore.getTotalReplications());
            double timeToDisplay = Math.max(0, eventCore.getCurrentTime() - WARMUP_TIME);

            this.replicationLabel.setText(String.format("Replikácia: %d / %d",
                    currentToDisplay,
                    eventCore.getTotalReplications()));

            if (eventCore.getIsWatching()) {
                this.timeLabel.setText("Čas: " + formatTime(timeToDisplay));
            }
        });

        if (!eventCore.getIsRunning()) {
            SwingUtilities.invokeLater(() -> this.setSimulationRunning(false));
        }
    }
}