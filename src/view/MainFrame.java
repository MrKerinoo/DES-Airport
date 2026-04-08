package view;

import core.EventCore;
import view.panels.simulation.ControlPanel;
import view.panels.capacity.CapacityPanel;
import view.panels.sensitivity.SensitivityPanel;
import view.panels.simulation.LanePanel;
import view.panels.simulation.LoggerPanel;
import view.panels.simulation.StatisticsPanel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final EventCore eventCore;
    private final JTabbedPane tabbedPane;

    public MainFrame(EventCore eventCore) {
        super("Simulácia letiskového terminálu");
        this.eventCore = eventCore;

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1920, 1030);
        this.setLayout(new BorderLayout());

        // Inicializácia záložiek
        this.tabbedPane = new JTabbedPane();

        // Záložka: Simulácia
        this.tabbedPane.addTab("Simulácia", this.createSimulationTab());

        // Záložka: Citlivosť
        this.tabbedPane.addTab("Citlivosť", this.createSensitivityTab());

        // Záložka: Kapacita
        this.tabbedPane.addTab("Kapacita", this.createFixAnalysisTab());

        this.add(this.tabbedPane, BorderLayout.CENTER);
        this.setVisible(true);
    }

    private JPanel createSimulationTab() {
        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));

        LoggerPanel loggerPanel = new LoggerPanel(this.eventCore);
        StatisticsPanel statsPanel = new StatisticsPanel(this.eventCore);

        // Ovládanie
        ControlPanel controlPanel = new ControlPanel(this.eventCore, loggerPanel, statsPanel);
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        this.eventCore.registerObserver(controlPanel);

        // Hlavná mriežka
        JPanel mainGrid = new JPanel(new GridLayout(3, 1, 10, 10));
        mainGrid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Obslužné linky
        mainGrid.add(new LanePanel(this.eventCore, 0));
        mainGrid.add(new LanePanel(this.eventCore, 1));

        // Spodný riadok (Logger a Štatistiky)
        JPanel bottomRow = new JPanel(new BorderLayout(10, 0));
        statsPanel.setPreferredSize(new Dimension(800, 0));

        bottomRow.add(statsPanel, BorderLayout.EAST);
        bottomRow.add(loggerPanel, BorderLayout.CENTER);

        mainGrid.add(bottomRow);

        // ScrollPane
        JScrollPane scrollPane = new JScrollPane(mainGrid);
        scrollPane.setBorder(null);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createSensitivityTab() {
        return new SensitivityPanel(this.eventCore);
    }

    private JPanel createFixAnalysisTab() {
        return new CapacityPanel(this.eventCore);
    }
}