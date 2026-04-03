package view.panels.tables.passengers;

import core.AirportCore;
import core.EventCore;
import data.Passenger;
import view.panels.QueueGroupPanel;

import javax.swing.*;
import java.awt.*;
import java.util.stream.Collectors;

public class LoadingQueuesPanel extends JPanel {

    public LoadingQueuesPanel(EventCore eventCore) {
        // Nastavenie layoutu pre dve tabuľky vedľa seba
        this.setLayout(new GridLayout(1, 2, 10, 0));
        this.setPreferredSize(new Dimension(500, 400));
        this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Hlavičky stĺpcov (Odovzdané je kratšie ako Počet odovzdaných - šetrí miesto)
        String[] columns = {"#", "Cestujúci", "Odovzdané", "Batožiny"};

        // 1. Grupa: PRUH 1 (BEZ OBMEDZENIA)
        QueueGroupPanel<Passenger> group1 = new QueueGroupPanel<>(
                "#1 Cestujúci pred odovzdaním",
                columns,
                core -> ((AirportCore) core).getLoadingQueue(0),
                null, // TU JE NULL -> štvorec X/Y zmizne, zostane len text
                p -> new Object[]{
                        "",
                        p.getId(),
                        p.getLuggageHandoverCount(),
                        p.getLuggageList().stream()
                                .map(l -> String.valueOf(l.getId()))
                                .collect(Collectors.joining(", ", "[", "]"))
                }
        );

        // 2. Grupa: PRUH 2 (BEZ OBMEDZENIA)
        QueueGroupPanel<Passenger> group2 = new QueueGroupPanel<>(
                "#2 Cestujúci pred odovzdaním",
                columns,
                core -> ((AirportCore) core).getLoadingQueue(1),
                null, // TU JE NULL
                p -> new Object[]{
                        "",
                        p.getId(),
                        p.getLuggageHandoverCount(),
                        p.getLuggageList().stream()
                                .map(l -> String.valueOf(l.getId()))
                                .collect(Collectors.joining(", ", "[", "]"))
                }
        );

        this.add(group1);
        this.add(group2);

        eventCore.registerObserver(group1);
        eventCore.registerObserver(group2);
    }
}