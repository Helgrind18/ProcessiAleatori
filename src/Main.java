import gui.SimulationGUI;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(SimulationGUI::new);
    }
}