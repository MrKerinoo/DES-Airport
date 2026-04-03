package view.panels.tables.detector;

import core.AirportCore;
import core.EventCore;
import data.Passenger;
import view.panels.QueueGroupPanel;
import view.panels.SingleStatusPanel;

import javax.swing.*;
import java.awt.*;
import java.util.stream.Collectors;

public class DetectorQueuesPanel extends JPanel {

    public DetectorQueuesPanel(EventCore eventCore) {
        this.setLayout(new BorderLayout(5, 5));
        this.setPreferredSize(new Dimension(500, 400));
        this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // --- 1. SEKCIA PRE STAVY (Semafor detektorov) ---
        JPanel statusHeader = new JPanel(new GridLayout(1, 2, 10, 0));

        SingleStatusPanel det1 = new SingleStatusPanel(0, "Detektor kovu #1",
                core -> ((AirportCore) core).getDetectorAvailability(0));
        SingleStatusPanel det2 = new SingleStatusPanel(1, "Detektor kovu #2",
                core -> ((AirportCore) core).getDetectorAvailability(1));

        statusHeader.add(det1);
        statusHeader.add(det2);

        eventCore.registerObserver(det1);
        eventCore.registerObserver(det2);

        // --- 2. SEKCIA PRE TABUĽKY ---
        JPanel tablesContainer = new JPanel(new GridLayout(1, 2, 10, 0));

        // Upravené stĺpce (len poradie a ID zákazníka)
        String[] columns = {"#", "Cestujúci", "Batožiny"};

        // QueueGroupPanel pre Pruh #1
        QueueGroupPanel<Passenger> detectorQueue1 = new QueueGroupPanel<>(
                "#1 Cestujúci pred detektorom",
                columns,
                core -> ((AirportCore) core).getMetalDetectorQueue(0),
                null, // TU JE NULL -> štvorec X/Y zmizne, ostane len text s počtom
                p -> new Object[]{
                        "",
                        p.getId(),
                        p.getLuggageList().stream()
                        .map(l -> String.valueOf(l.getId()))
                        .collect(Collectors.joining(", ", "[", "]")) }
        );

        // QueueGroupPanel pre Pruh #2
        QueueGroupPanel<Passenger> detectorQueue2 = new QueueGroupPanel<>(
                "#2 Cestujúci pred detektorom",
                columns,
                core -> ((AirportCore) core).getMetalDetectorQueue(1),
                null, // TU JE NULL
                p -> new Object[]{
                        "",
                        p.getId(),
                        p.getLuggageList().stream()
                                .map(l -> String.valueOf(l.getId()))
                                .collect(Collectors.joining(", ", "[", "]"))}
        );

        tablesContainer.add(detectorQueue1);
        tablesContainer.add(detectorQueue2);

        eventCore.registerObserver(detectorQueue1);
        eventCore.registerObserver(detectorQueue2);

        this.add(statusHeader, BorderLayout.NORTH);
        this.add(tablesContainer, BorderLayout.CENTER);
    }
}