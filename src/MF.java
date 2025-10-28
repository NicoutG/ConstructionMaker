import javax.swing.*;

import tools.Simulation;

import java.awt.*;
import java.awt.event.*;

public class MF extends JFrame {

    private Simulation simulation;
    private SimulationPanel panel;
    private boolean isClosed = false; // <-- pour suivre l’état

    public MF(Simulation simulation) {
        this.simulation = simulation;
        build();
    }

    private void build() {
        setTitle("Simulation");
        setLayout(new BorderLayout());

        panel = new SimulationPanel(simulation);
        add(panel, BorderLayout.CENTER);

        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // --- Fermer la fenêtre quand on clique dessus ---
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose(); // ferme la fenêtre
            }
        });

        // --- Détecter la fermeture (clic ou croix) ---
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                isClosed = true; // la fenêtre est maintenant fermée
            }
        });

        setVisible(true);
    }

    /** Redessine la simulation */
    public void print() {
        panel.repaint();
    }

    /** Retourne true si la fenêtre a été fermée */
    public boolean isClosed() {
        return isClosed;
    }
}
