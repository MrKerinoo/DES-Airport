package view.panels.simulation;

import core.AirportCore;
import core.CoreObserver;
import core.EventCore;
import javax.swing.*;
import java.awt.*;

public class LoggerPanel extends JPanel implements CoreObserver {
    private final DefaultListModel<String> listModel;
    private final JList<String> logList;
    private final int MAX_LINES = 200;
    private String lastMessage = "";

    public LoggerPanel(EventCore eventCore) {
        this.setLayout(new BorderLayout());
        this.setPreferredSize(new Dimension(300, 200));
        this.setBorder(BorderFactory.createTitledBorder("Log udalostí (Posledných " + MAX_LINES + ")"));

        this.listModel = new DefaultListModel<>();
        this.logList = new JList<>(listModel);

        this.logList.setFont(new Font("Monospaced", Font.PLAIN, 12));

        this.add(new JScrollPane(logList), BorderLayout.CENTER);
        eventCore.registerObserver(this);
    }

    @Override
    public void refresh(EventCore eventCore) {
        AirportCore core = (AirportCore) eventCore;
        String message = core.getEventLog();

        if (message == null || message.isEmpty() || message.equals(this.lastMessage)) {
            return;
        }

        this.lastMessage = message;

        SwingUtilities.invokeLater(() -> {
            listModel.add(0, message);
            if (listModel.size() > MAX_LINES) {
                listModel.removeElementAt(listModel.size() - 1);
            }
        });
    }

    public void clearLog() {
        this.lastMessage = "";
        SwingUtilities.invokeLater(() -> {
            this.listModel.clear();
        });
    }
}