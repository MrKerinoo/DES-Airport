package view.panels.simulation;

import core.AirportCore;
import core.EventCore;
import data.Luggage;
import data.Passenger;

import javax.swing.*;
import java.awt.*;
import java.util.stream.Collectors;

public class LanePanel extends JPanel {

    public LanePanel(EventCore eventCore, int laneIndex) {
        int displayNum = laneIndex + 1;
        this.setLayout(new BorderLayout());
        this.setBorder(BorderFactory.createTitledBorder("LINKA" + " # " + displayNum));

        JPanel processesContainer = new JPanel(new GridLayout(1, 5, 10, 0));

        // 1. Rad pred odovzdaním
        String[] passCols = {"#", "Cestujúci", "Odovzdané", "Batožiny"};
        QueueGroupPanel<Passenger> loading = new QueueGroupPanel<>(
                "#" + displayNum + " Cestujúci pred odovzdaním prepraviek",
                passCols,
                core -> ((AirportCore) core).getLoadingQueue(laneIndex),
                null,
                p -> new Object[]{"", p.getId(), p.getLuggageHandoverCount(),
                        p.getLuggageList().stream().map(l -> String.valueOf(l.getId())).collect(Collectors.joining(", ", "[", "]"))}
        );

        // 2. Vstupný pás (Röntgen + Tabuľka)
        JPanel infeedWrapper = new JPanel(new BorderLayout(0, 5));
        StatusPanel<Luggage> xrayStatus = new StatusPanel<>(
                "Röntgen #" + displayNum,
                core -> ((AirportCore) core).getLuggageInTrayDetector(laneIndex),
                l -> "Batožina #" + l.getId()
        );
        QueueGroupPanel<Luggage> infeed = new QueueGroupPanel<>(
                "#" + displayNum + " Vstupný pás prepraviek",
                new String[]{"#", "Batožina", "Cestujúci"},
                core -> ((AirportCore) core).getInfeedTrayList(laneIndex),
                core -> ((AirportCore) core).getInfeedCapacity(),
                l -> new Object[]{"", l.getId(), l.getPassenger().getId()}
        );
        infeedWrapper.add(xrayStatus, BorderLayout.NORTH);
        infeedWrapper.add(infeed, BorderLayout.CENTER);

        // 3. Detektor kovov (Detektor + Tabuľka)
        JPanel detectorWrapper = new JPanel(new BorderLayout(0, 5));
        StatusPanel<Passenger> detStatus = new StatusPanel<>(
                "Detektor #" + displayNum,
                core -> ((AirportCore) core).getPassengerInMetalDetector(laneIndex),
                p -> "Pasažier #" + p.getId()
        );
        QueueGroupPanel<Passenger> detector = new QueueGroupPanel<>(
                "#" + displayNum + " Cestujúci pred detektorom kovov",
                new String[]{"#", "Cestujúci", "Batožiny"},
                core -> ((AirportCore) core).getMetalDetectorQueue(laneIndex),
                null,
                p -> new Object[]{"", p.getId(), p.getLuggageList().stream().map(l -> String.valueOf(l.getId())).collect(Collectors.joining(", ", "[", "]"))}
        );
        detectorWrapper.add(detStatus, BorderLayout.NORTH);
        detectorWrapper.add(detector, BorderLayout.CENTER);

        // 4. Výstupný pás
        QueueGroupPanel<Luggage> outfeed = new QueueGroupPanel<>(
                "#" + displayNum + " Výstupný pás prepraviek",
                new String[]{"#", "Batožina", "Cestujúci"},
                core -> ((AirportCore) core).getOutfeedTrayList(laneIndex),
                core -> ((AirportCore) core).getOutfeedCapacity(),
                l -> new Object[]{"", l.getId(), l.getPassenger().getId()}
        );

        // 5. Rad pred prebratím (Osobná prehliadka + Tabuľka)
        JPanel unloadingWrapper = new JPanel(new BorderLayout(0, 5));
        StatusPanel<Passenger> inspectionStatus = new StatusPanel<>(
                "Osobná prehliadka #" + displayNum,
                core -> ((AirportCore) core).getPassengerInPersonalInspection(laneIndex),
                p -> "Pasažier #" + p.getId()
        );
        QueueGroupPanel<Passenger> unloading = new QueueGroupPanel<>(
                "#" + displayNum + " Cestujúci pred prebratím prepraviek",
                passCols,
                core -> ((AirportCore) core).getUnloadingQueue(laneIndex),
                null,
                p -> new Object[]{"", p.getId(), p.getLuggageHandoverCount(),
                        p.getLuggageList().stream().map(l -> String.valueOf(l.getId())).collect(Collectors.joining(", ", "[", "]"))}
        );
        unloadingWrapper.add(inspectionStatus, BorderLayout.NORTH);
        unloadingWrapper.add(unloading, BorderLayout.CENTER);

        processesContainer.add(loading);
        processesContainer.add(infeedWrapper);
        processesContainer.add(detectorWrapper);
        processesContainer.add(outfeed);
        processesContainer.add(unloadingWrapper);

        this.add(processesContainer, BorderLayout.CENTER);

        // Registrácia pozorovateľov
        eventCore.registerObserver(loading);
        eventCore.registerObserver(xrayStatus);
        eventCore.registerObserver(infeed);
        eventCore.registerObserver(detStatus);
        eventCore.registerObserver(detector);
        eventCore.registerObserver(outfeed);
        eventCore.registerObserver(inspectionStatus);
        eventCore.registerObserver(unloading);
    }
}