package view.panels;

import core.AirportCore;
import core.CoreObserver;
import core.EventCore;
import view.panels.dialog.TrayCapacityDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Hashtable;

public class ControlPanel extends JPanel implements CoreObserver {
    private final EventCore eventCore;
    private final JTextField replicationInput;
    private final JCheckBox watchModeBox;
    private final JLabel timeLabel;
    private final JButton startBtn;
    private final JButton pauseBtn;
    private final JSlider speedSlider;

    private final int[] msValues = {
            3000, 2100, 1500, 900,
            300,
            150, 100, 60, 30, 15, 1
    };

    private final String[] labels = {
            "0.1x", "0.15x", "0.2x", "0.3x",
            "1x",
            "2x", "3x", "5x", "10x", "20x", "MAX"
    };

    public ControlPanel(EventCore eventCore) {
        this.eventCore = eventCore;
        // Použijeme BorderLayout pre hlavný panel, aby sa prispôsobil obsahu
        this.setLayout(new BorderLayout());
        this.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Zmenil som GridLayout(2, 1) na BorderLayout, aby zmizla spodná medzera
        JPanel controlsWrapper = new JPanel(new BorderLayout());
        controlsWrapper.setBorder(BorderFactory.createEtchedBorder());

        // RIADOK 1 - Teraz jediný riadok
        JPanel mainRow = new JPanel(new BorderLayout());

        // ĽAVÁ ČASŤ: Štart, Replikácie, Vizualizácia, Rýchlosť
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        this.startBtn = new JButton("Spustiť");
        this.replicationInput = new JTextField("1", 5);
        this.watchModeBox = new JCheckBox("Vizualizácia");
        this.watchModeBox.setSelected(this.eventCore.getIsWatching());

        leftPanel.add(this.startBtn);
        leftPanel.add(new JLabel("Počet replikácií:"));
        leftPanel.add(this.replicationInput);
        leftPanel.add(this.watchModeBox);

        // SLIDER
        Hashtable<Integer, JLabel> labelTable = new Hashtable<>();
        for (int i = 0; i < this.labels.length; i++) {
            labelTable.put(i, new JLabel(this.labels[i]));
        }

        this.speedSlider = new JSlider(0, this.msValues.length - 1, 4);
        this.speedSlider.setPreferredSize(new Dimension(450, 45));
        this.speedSlider.setPaintTicks(true);
        this.speedSlider.setPaintLabels(true);
        this.speedSlider.setSnapToTicks(true);
        this.speedSlider.setMajorTickSpacing(1);
        this.speedSlider.setLabelTable(labelTable);
        this.speedSlider.setEnabled(this.watchModeBox.isSelected());

        leftPanel.add(new JLabel("Rýchlosť:"));
        leftPanel.add(this.speedSlider);

        // STRED: Čas (vložíme ho do kontajnera, aby bol v strede medzi left a right)
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        this.timeLabel = new JLabel("Čas: 00:00:00 s");
        this.timeLabel.setFont(new Font("Monospaced", Font.BOLD, 18)); // Trochu doladený font k jednej línii

        JPanel timeSquare = new JPanel(new GridBagLayout());
        timeSquare.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.GRAY, 1),
                new EmptyBorder(5, 15, 5, 15)
        ));
        timeSquare.setBackground(Color.WHITE);
        timeSquare.add(this.timeLabel);
        centerPanel.add(timeSquare);

        // PRAVÁ ČASŤ: Tlačidlá
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        this.pauseBtn = new JButton("Pozastaviť");
        this.pauseBtn.setEnabled(false);
        JButton stopBtn = new JButton("Ukončiť");
        stopBtn.setForeground(Color.RED);
        rightPanel.add(this.pauseBtn);
        rightPanel.add(stopBtn);

        // Zloženie riadku
        mainRow.add(leftPanel, BorderLayout.WEST);
        mainRow.add(centerPanel, BorderLayout.CENTER);
        mainRow.add(rightPanel, BorderLayout.EAST);

        controlsWrapper.add(mainRow, BorderLayout.CENTER);
        this.add(controlsWrapper, BorderLayout.NORTH); // NORTH zabezpečí, že sa panel "prilepí" hore a nebude sa rozťahovať

        // --- LOGIKA ---
        setupActions(stopBtn);
    }

    private void setupActions(JButton stopBtn) {
        this.speedSlider.addChangeListener(e -> {
            if (!this.speedSlider.getValueIsAdjusting()) {
                this.eventCore.setSleepTime(this.msValues[this.speedSlider.getValue()]);
            }
        });

        this.watchModeBox.addActionListener(e -> {
            boolean selected = this.watchModeBox.isSelected();
            this.eventCore.setWatchingMode(selected);
            this.speedSlider.setEnabled(selected);
            if (selected) {
                this.eventCore.setSleepTime(this.msValues[this.speedSlider.getValue()]);
            }
        });

        this.startBtn.addActionListener(e -> {
            try {
                int count = Integer.parseInt(this.replicationInput.getText());
                Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
                TrayCapacityDialog dialog = new TrayCapacityDialog(parent);
                dialog.setVisible(true);

                if (!dialog.isConfirmed()) return;

                AirportCore core = (AirportCore) this.eventCore;
                core.setInfeedCapacity(dialog.getInputTrayCap());
                core.setOutfeedCapacity(dialog.getOutputTrayCap());

                this.eventCore.setSleepTime(this.msValues[this.speedSlider.getValue()]);
                this.setInputsEnabled(false);

                new Thread(() -> {
                    try {
                        this.eventCore.runSimulation(count);
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }).start();

                this.startBtn.setEnabled(false);
                this.pauseBtn.setEnabled(true);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Zadaj platné číslo replikácií!");
            }
        });

        this.pauseBtn.addActionListener(e -> {
            boolean newState = !this.eventCore.getIsPaused();
            this.eventCore.setIsPaused(newState);
            this.pauseBtn.setText(newState ? "Pokračovať" : "Pozastaviť");
        });

        stopBtn.addActionListener(e -> {
            this.eventCore.setIsRunning(false);
            this.eventCore.setIsPaused(false);
            this.setInputsEnabled(true);
            this.startBtn.setEnabled(true);
            this.pauseBtn.setEnabled(false);
            this.pauseBtn.setText("Pozastaviť");
        });
    }

    private void setInputsEnabled(boolean enabled) {
        this.replicationInput.setEnabled(enabled);
    }

    @Override
    public void refresh(EventCore eventCore) {
        SwingUtilities.invokeLater(() -> {
            double totalSeconds = this.eventCore.getCurrentTime();

            int totalS = (int) totalSeconds;

            int hours = totalS / 3600;
            int minutes = (totalS % 3600) / 60;
            int seconds = totalS % 60;

            String timeString = String.format("Čas: %02d:%02d:%02d", hours, minutes, seconds);
            this.timeLabel.setText(timeString);

            if (!this.eventCore.getIsRunning()) {
                this.startBtn.setEnabled(true);
                this.pauseBtn.setEnabled(false);
                this.pauseBtn.setText("Pozastaviť");
                this.setInputsEnabled(true);
            }
        });
    }
}