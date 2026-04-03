package view.panels;

import core.AirportCore;
import core.CoreObserver;
import core.EventCore;
import view.panels.tables.TablePanel;

import java.awt.*;
import java.util.Collection;
import java.util.function.Function;
import javax.swing.*;

public class QueueGroupPanel<T> extends JPanel implements CoreObserver {
    private final JLabel countLabel;
    private final JLabel statusBadge; // Štvorec pre X/Y
    private final TablePanel<T> tablePanel;
    private final Function<EventCore, Collection<T>> dataSupplier;
    private final Function<AirportCore, Integer> capacitySupplier;

    public QueueGroupPanel(String title, String[] columnNames,
                           Function<EventCore, Collection<T>> dataSupplier,
                           Function<AirportCore, Integer> capacitySupplier, // Môže byť null
                           Function<T, Object[]> rowMapper) {
        this.setLayout(new BorderLayout());
        this.dataSupplier = dataSupplier;
        this.capacitySupplier = capacitySupplier;

        // --- HLAVIČKA ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        headerPanel.setBackground(new Color(242, 242, 242));

        // Text vľavo (Titulok a doplňujúci text)
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));

        this.countLabel = new JLabel("V rade: 0");
        this.countLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        this.countLabel.setForeground(Color.DARK_GRAY);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(this.countLabel);

        // Badge vpravo (X/Y alebo len prázdny priestor)
        this.statusBadge = new JLabel("", SwingConstants.CENTER);
        this.statusBadge.setOpaque(true);
        this.statusBadge.setFont(new Font("Monospaced", Font.BOLD, 15));
        this.statusBadge.setPreferredSize(new Dimension(70, 35));

        // Ak nemáme kapacitu, schováme štvorec (badge)
        if (capacitySupplier == null) {
            this.statusBadge.setVisible(false);
        } else {
            this.statusBadge.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        }

        headerPanel.add(textPanel, BorderLayout.WEST);
        headerPanel.add(this.statusBadge, BorderLayout.EAST);

        // TABUĽKA
        this.tablePanel = new TablePanel<>("", columnNames, dataSupplier, rowMapper);

        this.add(headerPanel, BorderLayout.NORTH);
        this.add(this.tablePanel, BorderLayout.CENTER);
        this.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
    }

    @Override
    public void refresh(EventCore eventCore) {
        this.tablePanel.refresh(eventCore);

        AirportCore core = (AirportCore) eventCore;
        Collection<T> data = this.dataSupplier.apply(eventCore);
        int count = (data != null) ? data.size() : 0;

        SwingUtilities.invokeLater(() -> {
            // Vždy aktualizujeme text vľavo
            this.countLabel.setText("V rade: " + count);

            // Ak máme nastavenú kapacitu, aktualizujeme "štvorec" (Badge)
            if (capacitySupplier != null) {
                int capacity = capacitySupplier.apply(core);
                this.statusBadge.setText(count + "/" + capacity);

                // Zmena farby podľa zaplnenia
                double percent = (capacity > 0) ? (double) count / capacity : 0;
                if (percent >= 1.0) {
                    this.statusBadge.setBackground(new Color(255, 150, 150)); // Červená
                } else if (percent >= 0.7) {
                    this.statusBadge.setBackground(new Color(255, 255, 180)); // Žltá
                } else {
                    this.statusBadge.setBackground(new Color(200, 255, 200)); // Zelená
                }
            }
        });
    }
}