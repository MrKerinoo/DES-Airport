package view.panels.tables;

import core.CoreObserver;
import core.EventCore;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.util.Collection;
import java.util.function.Function;

public class TablePanel<T> extends JPanel implements CoreObserver {
    private final DefaultTableModel tableModel;
    private final Function<EventCore, Collection<T>> dataSupplier;
    private final Function<T, Object[]> rowMapper;

    public TablePanel(String title, String[] columnNames,
                      Function<EventCore, Collection<T>> dataSupplier,
                      Function<T, Object[]> rowMapper) {
        this.setLayout(new BorderLayout());
        this.dataSupplier = dataSupplier;
        this.rowMapper = rowMapper;

        this.tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(this.tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        if (columnNames.length > 0 && columnNames[0].equals("#")) {
            TableColumn firstColumn = table.getColumnModel().getColumn(0);
            firstColumn.setPreferredWidth(50); // Ideálna šírka
            firstColumn.setMaxWidth(70);      // Maximálna šírka (nepustí ho ďalej)
            firstColumn.setMinWidth(40);      // Minimálna šírka
        }

        // Ak title nie je prázdny, pridáme ho (v QueueGroupPanel ho posielaš prázdny, čo je správne)
        if (title != null && !title.isEmpty()) {
            this.add(new JLabel(title), BorderLayout.NORTH);
        }

        this.add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refresh(EventCore eventCore) {
        // 1. Získame referenciu na dáta (sme v simulačnom vlákne)
        Collection<T> originalData = this.dataSupplier.apply(eventCore);

        // 2. Urobíme KÓPIU (snapshot) hneď teraz, kým sme v simulačnom vlákne.
        // Týmto "zmrazíme" stav zoznamu pre potreby GUI.
        final java.util.List<T> snapshot = (originalData != null)
                ? new java.util.ArrayList<>(originalData)
                : new java.util.ArrayList<>();

        // 3. Swingu pošleme už len túto kópiu (snapshot), ktorú už simulácia nebude meniť
        SwingUtilities.invokeLater(() -> {
            this.tableModel.setRowCount(0);
            int i = 1;
            for (T item : snapshot) { // Tu čítame zo snapshotu, nie z originálu!
                Object[] row = this.rowMapper.apply(item);
                if (row != null && row.length > 0) {
                    row[0] = i + ".";
                }
                this.tableModel.addRow(row);
                i++;
            }
        });
    }
}