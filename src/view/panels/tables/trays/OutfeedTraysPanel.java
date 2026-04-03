package view.panels.tables.trays;

import core.AirportCore;
import core.EventCore;
import data.Luggage;
import view.panels.QueueGroupPanel;

import javax.swing.*;
import java.awt.*;

public class OutfeedTraysPanel extends JPanel {

    public OutfeedTraysPanel(EventCore eventCore) {
        // GridLayout pre dve tabuľky vedľa seba
        this.setLayout(new GridLayout(1, 2, 10, 0));
        this.setPreferredSize(new Dimension(500, 400));
        this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        String[] columns = {"#", "Batožina", "Cestujúci"};

        // 1. Grupa: Výstupný pás pruhu 1 (BEZ OBMEDZENIA)
        QueueGroupPanel<Luggage> outBelt1 = new QueueGroupPanel<>(
                "#1 Výstupný pás prepraviek",
                columns,
                core -> ((AirportCore) core).getOutfeedTrayList(0),
                core -> ((AirportCore) core).getOutfeedCapacity(), // TU JE NULL -> štvorec X/Y zmizne, zostane len text s počtom
                l -> new Object[]{
                        "", // Poradie
                        l.getId(),
                        l.getPassenger().getId()
                }
        );

        // 2. Grupa: Výstupný pás pruhu 2 (BEZ OBMEDZENIA)
        QueueGroupPanel<Luggage> outBelt2 = new QueueGroupPanel<>(
                "#2 Výstupný pás prepraviek",
                columns,
                core -> ((AirportCore) core).getOutfeedTrayList(1),
                core -> ((AirportCore) core).getOutfeedCapacity(), // TU JE NULL
                l -> new Object[]{
                        "",
                        l.getId(),
                        l.getPassenger().getId()
                }
        );

        this.add(outBelt1);
        this.add(outBelt2);

        eventCore.registerObserver(outBelt1);
        eventCore.registerObserver(outBelt2);
    }
}