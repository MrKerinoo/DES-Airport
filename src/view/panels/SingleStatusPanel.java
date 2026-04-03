package view.panels;

import core.AirportCore;
import core.CoreObserver;
import core.EventCore;
import javax.swing.*;
import java.awt.*;
import java.util.function.Function;

public class SingleStatusPanel extends JPanel implements CoreObserver {
    private final int laneIndex;
    private final String title;
    private final JLabel statusLabel;
    // Funkcia, ktorá z jadra vytiahne ten správny boolean (detector alebo tray)
    private final Function<AirportCore, Boolean> statusSupplier;

    public SingleStatusPanel(int laneIndex, String title, Function<AirportCore, Boolean> statusSupplier) {
        this.laneIndex = laneIndex;
        this.title = title;
        this.statusSupplier = statusSupplier;

        this.setLayout(new BorderLayout());
        this.statusLabel = new JLabel(title + ": VOĽNÝ", SwingConstants.CENTER);
        this.statusLabel.setOpaque(true);
        this.statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        this.statusLabel.setPreferredSize(new Dimension(0, 30));

        this.updateStyle(true); // Predvolene zelená
        this.add(this.statusLabel, BorderLayout.CENTER);
    }

    private void updateStyle(boolean isAvailable) {
        if (isAvailable) {
            this.statusLabel.setBackground(new Color(144, 238, 144)); // Zelená
            this.statusLabel.setText(title + ": VOĽNÝ");
        } else {
            this.statusLabel.setBackground(new Color(255, 182, 193)); // Červená
            this.statusLabel.setText(title + ": OBSADENÝ");
        }
    }

    @Override
    public void refresh(EventCore eventCore) {
        AirportCore core = (AirportCore) eventCore;
        // Zavoláme funkciu, ktorú sme dostali v konštruktore
        boolean isAvailable = this.statusSupplier.apply(core);

        SwingUtilities.invokeLater(() -> updateStyle(isAvailable));
    }
}