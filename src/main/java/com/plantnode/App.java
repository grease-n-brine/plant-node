package com.plantnode;

import javax.swing.SwingUtilities;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PlantNodeFrame().setVisible(true));
    }
}
