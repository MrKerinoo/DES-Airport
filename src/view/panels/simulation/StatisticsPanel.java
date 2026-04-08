package view.panels.simulation;

import core.AirportCore;
import core.CoreObserver;
import core.EventCore;
import javax.swing.*;
import java.awt.*;
import java.util.List;

import static utils.TimeUtils.formatTime;

public class StatisticsPanel extends JPanel implements CoreObserver {

    // Lokálne
    private final JLabel lCapacity = new JLabel("0");
    private final JLabel lTimeSystem = new JLabel("00:00:00");
    private final JLabel lWaitLoading = new JLabel("0.00");
    private final JLabel lWaitUnloading = new JLabel("0.00");

    // Globálne
    private final JLabel gCapacity = new JLabel("0");
    private final JLabel gTimeSystem = new JLabel("00:00:00");
    private final JLabel gWaitLoading = new JLabel("0.00");
    private final JLabel gWaitUnloading = new JLabel("0.00");

    // IS
    private final JLabel gCapacityIS = new JLabel("<0.00, 0.00>");
    private final JLabel gTimeSystemIS = new JLabel("<00:00:00, 00:00:00>");
    private final JLabel gWaitLoadingIS = new JLabel("<0.00, 0.00>");
    private final JLabel gWaitUnloadingIS = new JLabel("<0.00, 0.00>");

    public StatisticsPanel(EventCore eventCore) {
        this.setLayout(new GridLayout(1, 2, 10, 0));
        this.setBorder(BorderFactory.createTitledBorder("Štatistické výstupy"));

        String[] descLocal = {
                "Celková kapacita:",
                "Čas v systéme:",
                "Vstupný rad:",
                "Výstupný rad:"
        };

        String[] descGlobal = {
                "Celková kapacita:",
                " ",
                "Čas v systéme:",
                " ",
                "Vstupný rad:",
                " ",
                "Výstupný rad:",
                " "
        };

        this.add(createStatsSection("Lokálne", descLocal,
                new JLabel[]{lCapacity, lTimeSystem, lWaitLoading, lWaitUnloading}));

        this.add(createGlobalStatsSection("Globálne", descGlobal,
                new JLabel[]{
                        gCapacity, gCapacityIS,
                        gTimeSystem, gTimeSystemIS,
                        gWaitLoading, gWaitLoadingIS,
                        gWaitUnloading, gWaitUnloadingIS
                }));

        eventCore.registerObserver(this);
    }

    private JPanel createStatsSection(String title, String[] labels, JLabel[] values) {
        JPanel p = new JPanel(new GridLayout(labels.length, 2, 5, 2));
        p.setBorder(BorderFactory.createTitledBorder(title));

        for (int i = 0; i < labels.length; i++) {
            JLabel descLabel = new JLabel(labels[i]);
            descLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

            values[i].setFont(new Font("Monospaced", Font.BOLD, 12));
            values[i].setForeground(new Color(0, 102, 204));

            p.add(descLabel);
            p.add(values[i]);
        }
        return p;
    }

    private JPanel createGlobalStatsSection(String title, String[] labels, JLabel[] values) {
        JPanel p = new JPanel(new GridLayout(labels.length, 2, 5, 2));
        p.setBorder(BorderFactory.createTitledBorder(title));

        for (int i = 0; i < labels.length; i++) {
            JLabel descLabel = new JLabel(labels[i]);

            boolean isISRow = (i % 2 == 1);
            descLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

            values[i].setFont(new Font("Monospaced", Font.BOLD, 12));
            values[i].setForeground(isISRow ? Color.BLACK : new Color(0, 102, 204));

            p.add(descLabel);
            p.add(values[i]);
        }
        return p;
    }

    private String formatIS(List<Double> ci, boolean asTime) {
        if (ci == null || ci.size() < 2) return "<N/A>";
        if (asTime) {
            return "<" + formatTime(ci.get(0)) + ", " + formatTime(ci.get(1)) + ">";
        }
        return String.format("<%.2f, %.2f>", ci.get(0), ci.get(1));
    }

    public void clearLocalStatistics() {
        SwingUtilities.invokeLater(() -> {
            lCapacity.setText("0");
            lTimeSystem.setText("00:00:00");
            lWaitLoading.setText("0.00");
            lWaitUnloading.setText("0.00");
        });
    }

    public void clearGlobalStatistics() {
        SwingUtilities.invokeLater(() -> {
            gCapacity.setText("0");
            gTimeSystem.setText("00:00:00");
            gWaitLoading.setText("0.00");
            gWaitUnloading.setText("0.00");

            // Reset intervalov spoľahlivosti
            gCapacityIS.setText("<0.00, 0.00>");
            gTimeSystemIS.setText("<00:00:00, 00:00:00>");
            gWaitLoadingIS.setText("<0.00, 0.00>");
            gWaitUnloadingIS.setText("<0.00, 0.00>");
        });
    }

    @Override
    public void refresh(EventCore eventCore) {
        AirportCore core = (AirportCore) eventCore;

        SwingUtilities.invokeLater(() -> {
            if (eventCore.getIsWatching()) {
                // LOKÁLNE
                lCapacity.setText(String.valueOf(core.getTotalCapacity()));
                lTimeSystem.setText(formatTime(core.getTotalTimeInSystem().getMean()));
                lWaitLoading.setText(String.format("%.2f", core.getMeanPassengerCountInLoadingQue().getMean()));
                lWaitUnloading.setText(String.format("%.2f", core.getMeanPassengerCountInUnloadingQue().getMean()));
            } else {
                // GLOBÁLNE + IS
                if (eventCore.getIsReplicationDone()) {
                    gCapacity.setText(String.format("%.2f", core.getGlobalTotalCapacity().getMean()));
                    gCapacityIS.setText(formatIS(core.getGlobalTotalCapacity().getConfidenceInterval95(), false));

                    gTimeSystem.setText(formatTime(core.getGlobalTotalTimeInSystem().getMean()));
                    gTimeSystemIS.setText(formatIS(core.getGlobalTotalTimeInSystem().getConfidenceInterval95(), true));

                    gWaitLoading.setText(String.format("%.2f", core.getGlobalMeanPassengerCountInLoadingQue().getMean()));
                    gWaitLoadingIS.setText(formatIS(core.getGlobalMeanPassengerCountInLoadingQue().getConfidenceInterval95(), false));

                    gWaitUnloading.setText(String.format("%.2f", core.getGlobalMeanPassengerCountInUnloadingQue().getMean()));
                    gWaitUnloadingIS.setText(formatIS(core.getGlobalMeanPassengerCountInUnloadingQue().getConfidenceInterval95(), false));
                }
            }
        });
    }


}