package view.panels.tables.trays;

import core.AirportCore;
import core.EventCore;
import data.Luggage;
import view.panels.QueueGroupPanel;
import view.panels.SingleStatusPanel;

import javax.swing.*;
import java.awt.*;

public class InfeedTraysPanel extends JPanel {

    public InfeedTraysPanel(EventCore eventCore) {
        this.setLayout(new BorderLayout(5, 5));
        this.setPreferredSize(new Dimension(500, 400));
        this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // --- 1. SEKCIA PRE STAVY (Röntgenové zariadenia) ---
        JPanel statusHeader = new JPanel(new GridLayout(1, 2, 10, 0));

        SingleStatusPanel tray1 = new SingleStatusPanel(0, "Röntgenové zariadenie #1",
                core -> ((AirportCore) core).getTrayAvailability(0));
        SingleStatusPanel tray2 = new SingleStatusPanel(1, "Röntgenové zariadenie #2",
                core -> ((AirportCore) core).getTrayAvailability(1));

        statusHeader.add(tray1);
        statusHeader.add(tray2);

        eventCore.registerObserver(tray1);
        eventCore.registerObserver(tray2);

        // --- 2. SEKCIA PRE TABUĽKY ---
        JPanel tablesContainer = new JPanel(new GridLayout(1, 2, 10, 0));

        // Stĺpce pre TablePanel (Batožina a Majiteľ sú kľúčové slová pre šírku)
        String[] columns = {"#", "Batožina", "Cestujúci"};

        // QueueGroupPanel pre Pás #1 (S KAPACITOU)
        QueueGroupPanel<Luggage> belt1 = new QueueGroupPanel<>(
                "#1 Vstupný pás prepraviek",
                columns,
                core -> ((AirportCore) core).getInfeedTrayList(0),
                core -> ((AirportCore) core).getInfeedCapacity(), // TU POSIELAME KAPACITU
                l -> new Object[]{ "", l.getId(), l.getPassenger().getId() }
        );

        // QueueGroupPanel pre Pás #2 (S KAPACITOU)
        QueueGroupPanel<Luggage> belt2 = new QueueGroupPanel<>(
                "#2 Vstupný pás prepraviek",
                columns,
                core -> ((AirportCore) core).getInfeedTrayList(1),
                core -> ((AirportCore) core).getInfeedCapacity(), // TU POSIELAME KAPACITU
                l -> new Object[]{ "", l.getId(), l.getPassenger().getId() }
        );

        tablesContainer.add(belt1);
        tablesContainer.add(belt2);

        eventCore.registerObserver(belt1);
        eventCore.registerObserver(belt2);

        this.add(statusHeader, BorderLayout.NORTH);
        this.add(tablesContainer, BorderLayout.CENTER);
    }
}