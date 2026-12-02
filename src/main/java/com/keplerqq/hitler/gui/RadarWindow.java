// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.gui;

import com.keplerqq.hitler.HitlerMod;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

public final class RadarWindow {
    private final JFrame frame = new JFrame("External Radar — Keplerqq port of ProMcHacks' " + HitlerMod.DISPLAY_NAME);
    private final JLabel near50 = new JLabel();
    private final JLabel near30 = new JLabel();
    private final JLabel near10 = new JLabel();
    private final JLabel closest = new JLabel();
    private final JLabel angle = new JLabel();

    public RadarWindow(Runnable onClose) {
        frame.add(row(10, closest), BorderLayout.NORTH);
        frame.add(row(10, angle), BorderLayout.CENTER);
        frame.add(row(25, near50, near30, near10), BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                onClose.run();
            }
        });
        update(0, 0, 0, "null", 0);
        frame.pack();
        frame.setVisible(true);
    }

    public void update(int count50, int count30, int count10, String playerName, int yaw) {
        near50.setText("Players Near 50 Blocks: " + count50);
        near30.setText("Players Near 30 Blocks: " + count30);
        near10.setText("Players Near 10 Blocks: " + count10);
        closest.setText("Closest player: " + playerName);
        angle.setText("Fov of closest player: " + yaw);
    }

    public void focus() {
        frame.toFront();
    }

    public void close() {
        frame.dispose();
    }

    private static JPanel row(int gap, JLabel... labels) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 10));
        row.setBackground(Color.WHITE);
        for (JLabel label : labels) {
            row.add(label);
        }
        return row;
    }
}
