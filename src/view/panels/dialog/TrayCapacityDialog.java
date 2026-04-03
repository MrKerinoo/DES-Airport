package view.panels.dialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TrayCapacityDialog extends JDialog {
    private final JTextField inputTrayCap;
    private final JTextField outputTrayCap;
    private boolean confirmed = false;

    public TrayCapacityDialog(Frame parent) {
        super(parent, "Nastavenie kapacít pásov", true);
        this.setLayout(new BorderLayout(10, 10));
        this.setResizable(false);

        // --- FORMULÁR ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 30, 10, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Kapacita vstupného pásu:"), gbc);
        gbc.gridx = 1;
        this.inputTrayCap = new JTextField("4", 8);
        formPanel.add(this.inputTrayCap, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Kapacita výstupného pásu:"), gbc);
        gbc.gridx = 1;
        this.outputTrayCap = new JTextField("5", 8);
        formPanel.add(this.outputTrayCap, gbc);

        // --- TLAČIDLÁ ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));

        // Tlačidlo Zrušiť - Text bude červený
        JButton cancelBtn = new JButton("Zrušiť");
        cancelBtn.setForeground(Color.RED);

        // Tlačidlo Spustiť - Necháme mu modrý text alebo predvolený?
        // Ak chceš rovnaký štýl ako "Spustiť" v ControlPaneli, stačí ho nechať takto:
        JButton confirmBtn = new JButton("Spustiť");

        buttonPanel.add(cancelBtn);
        buttonPanel.add(confirmBtn);

        this.add(formPanel, BorderLayout.CENTER);
        this.add(buttonPanel, BorderLayout.SOUTH);

        // --- LOGIKA ---
        confirmBtn.addActionListener(e -> {
            try {
                // Rýchla validácia čísel
                Integer.parseInt(this.inputTrayCap.getText());
                Integer.parseInt(this.outputTrayCap.getText());
                this.confirmed = true;
                this.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Zadaj platné celé čísla!");
            }
        });

        cancelBtn.addActionListener(e -> {
            this.confirmed = false;
            this.dispose();
        });

        this.pack();
        this.setLocationRelativeTo(parent);
    }

    public boolean isConfirmed() {
        return this.confirmed;
    }

    public int getInputTrayCap() {
        try {
            return Integer.parseInt(this.inputTrayCap.getText());
        } catch (NumberFormatException e) {
            return 4; // fallback
        }
    }

    public int getOutputTrayCap() {
        try {
            return Integer.parseInt(this.outputTrayCap.getText());
        } catch (NumberFormatException e) {
            return 5; // fallback
        }
    }
}