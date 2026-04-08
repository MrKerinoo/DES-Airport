package view.panels.simulation;

import core.CoreObserver;
import core.EventCore;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.util.Collection;
import java.util.function.Function;

/**
 * Kód vytvorený s pomocou AI, zdokumentované v kapitole 1.4
 */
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
        this.setPreferredSize(new Dimension(100,100));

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
            firstColumn.setPreferredWidth(50);
            firstColumn.setMaxWidth(70);
            firstColumn.setMinWidth(40);
        }

        if (title != null && !title.isEmpty()) {
            this.add(new JLabel(title), BorderLayout.NORTH);
        }

        this.add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refresh(EventCore eventCore) {
        if (eventCore.getIsWatching()) {
            Collection<T> originalData = this.dataSupplier.apply(eventCore);

            final java.util.List<T> snapshot = (originalData != null)
                    ? new java.util.ArrayList<>(originalData)
                    : new java.util.ArrayList<>();

            SwingUtilities.invokeLater(() -> {
                this.tableModel.setRowCount(0);
                int i = 1;
                for (T item : snapshot) {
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
}