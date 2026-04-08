package view.panels.simulation;

import core.CoreObserver;
import core.EventCore;
import javax.swing.*;
import java.awt.*;
import java.util.function.Function;

/**
 * Kód vytvorený s pomocou AI, zdokumentované v kapitole 1.4
 */
public class StatusPanel<T> extends JPanel implements CoreObserver {
    private final JLabel statusLabel;
    private final Function<EventCore, T> processingProvider;
    private final Function<T, String> formatter;

    public StatusPanel(String title,
                       Function<EventCore, T> processingProvider,
                       Function<T, String> formatter) {
        this.processingProvider = processingProvider;
        this.formatter = formatter;

        this.setLayout(new BorderLayout());
        this.setBorder(BorderFactory.createTitledBorder(title));

        this.statusLabel = new JLabel("VOĽNÉ");
        this.statusLabel.setOpaque(true);
        this.statusLabel.setBackground(Color.LIGHT_GRAY);
        this.statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        this.statusLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        this.statusLabel.setPreferredSize(new Dimension(0, 30));

        this.add(statusLabel, BorderLayout.CENTER);
    }

    @Override
    public void refresh(EventCore eventCore) {
        T processingItem = processingProvider.apply(eventCore);

        if (eventCore.getIsWatching()) {
            SwingUtilities.invokeLater(() -> {
                if (processingItem == null) {
                    statusLabel.setText("VOĽNÉ");
                    statusLabel.setBackground(Color.LIGHT_GRAY);
                    statusLabel.setForeground(Color.BLACK);
                } else {
                    statusLabel.setText("AKTUÁLNE: " + formatter.apply(processingItem));
                    statusLabel.setBackground(new Color(144, 238, 144)); // Svetlozelená
                    statusLabel.setForeground(new Color(0, 100, 0)); // Tmavozelená
                }
            });
        }

    }
}