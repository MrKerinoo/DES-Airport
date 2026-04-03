package view;

import core.EventCore;
import view.panels.*;
import view.panels.tables.detector.DetectorQueuesPanel;
import view.panels.tables.passengers.LoadingQueuesPanel;
import view.panels.tables.passengers.UnloadingQueuesPanel;
import view.panels.tables.trays.InfeedTraysPanel;
import view.panels.tables.trays.OutfeedTraysPanel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final EventCore eventCore;

    public MainFrame(EventCore eventCore) {
        super("Simulácia letiskového terminálu");
        this.eventCore = eventCore;

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1920, 1030);
        this.setLayout(new BorderLayout(5, 5));

        // --- 1. OVLÁDANIE (Hore) ---
        ControlPanel controlPanel = new ControlPanel(this.eventCore);
        this.add(controlPanel, BorderLayout.NORTH);
        this.eventCore.registerObserver(controlPanel);

        // --- 2. HLAVNÁ MRIEŽKA (Stred) ---
        // 2 riadky, 3 stĺpce, medzery 10 pixelov
        JPanel mainGrid = new JPanel(new GridLayout(2, 3, 10, 10));
        mainGrid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- RIADOK 1: Vstupný proces ---
        // 1. Fronta pred odovzdaním (Loading)
        LoadingQueuesPanel p1 = new LoadingQueuesPanel(eventCore);

        // 2. Vstupné pásy (Infeed)
        InfeedTraysPanel p2 = new InfeedTraysPanel(eventCore);

        // 3. Detektor kovov (Detector)
        DetectorQueuesPanel p3 = new DetectorQueuesPanel(eventCore);

        // --- RIADOK 2: Výstupný proces + Log ---
        // 4. Výstupné pásy (Outfeed)
        OutfeedTraysPanel p4 = new OutfeedTraysPanel(eventCore);

        // 5. Čakanie na kufre (Unloading)
        UnloadingQueuesPanel p5 = new UnloadingQueuesPanel(eventCore);

        // 6. Logger (Posledný v mriežke)
        LoggerPanel p6 = new LoggerPanel(eventCore);

        // Pridanie do gridu v správnom poradí
        mainGrid.add(p1); // [0,0]
        mainGrid.add(p2); // [0,1]
        mainGrid.add(p3); // [0,2]
        mainGrid.add(p4); // [1,0]
        mainGrid.add(p5); // [1,1]
        mainGrid.add(p6); // [1,2]

        // Zabalíme grid do scrollu, ak by sa náhodou okno zmenšilo
        JScrollPane scrollPane = new JScrollPane(mainGrid);
        scrollPane.setBorder(null);
        this.add(scrollPane, BorderLayout.CENTER);

        this.setVisible(true);
    }
}