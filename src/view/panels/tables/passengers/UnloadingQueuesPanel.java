package view.panels.tables.passengers;

import core.AirportCore;
import core.EventCore;
import data.Passenger;
import view.panels.QueueGroupPanel;

import javax.swing.*;
import java.awt.*;
import java.util.stream.Collectors;

public class UnloadingQueuesPanel extends JPanel {

    public UnloadingQueuesPanel(EventCore eventCore) {
        // Nastavenie layoutu pre dve tabuľky vedľa seba
        this.setLayout(new GridLayout(1, 2, 10, 0));
        this.setPreferredSize(new Dimension(500, 400));
        this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Stĺpce: Poradie, ID zákazníka a zoznam batožín, na ktoré čaká
        String[] columns = {"#", "Cestujúci", "Prebraté", "Batožiny"};

        // 1. Grupa: PRUH 1 (BEZ OBMEDZENIA)
        QueueGroupPanel<Passenger> group1 = new QueueGroupPanel<>(
                "#1 Cestujúci pred prebratím",
                columns,
                core -> ((AirportCore) core).getUnloadingQueue(0),
                null, // TU JE NULL -> farebný štvorec zmizne
                p -> new Object[]{
                        "", // Poradie doplní TablePanel
                        p.getId(),
                        p.getLuggageTakeoverCount(),
                        p.getLuggageList().stream()
                                .map(l -> String.valueOf(l.getId()))
                                .collect(Collectors.joining(", ", "[", "]"))
                }
        );

        // 2. Grupa: PRUH 2 (BEZ OBMEDZENIA)
        QueueGroupPanel<Passenger> group2 = new QueueGroupPanel<>(
                "#2 Cestujúci pred prebratím",
                columns,
                core -> ((AirportCore) core).getUnloadingQueue(1),
                null, // TU JE NULL
                p -> new Object[]{
                        "",
                        p.getId(),
                        p.getLuggageTakeoverCount(),
                        p.getLuggageList().stream()
                                .map(l -> String.valueOf(l.getId()))
                                .collect(Collectors.joining(", ", "[", "]"))
                }
        );

        this.add(group1);
        this.add(group2);

        // Registrácia observerov
        eventCore.registerObserver(group1);
        eventCore.registerObserver(group2);
    }
}