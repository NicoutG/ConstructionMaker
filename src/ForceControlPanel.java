import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import tools.Simulation;

public class ForceControlPanel extends JPanel {
    private Simulation simulation;
    private Point center;
    private Point arrowTip;

    private final int ZERO_RADIUS = 5;   // rayon autour du centre pour mettre force à 0
    private final int MAX_FORCE = 5;     // max force affichée sur axes

    public ForceControlPanel(Simulation simulation) {
        this.simulation = simulation;
        setPreferredSize(new Dimension(200, 200));
        setBackground(Color.WHITE);

        addHierarchyListener(_ -> {
            if (arrowTip == null) updateArrowTipFromSimulation();
        });

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { updateArrow(e.getPoint()); }
            @Override
            public void mouseDragged(MouseEvent e) { updateArrow(e.getPoint()); }
        };
        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
    }

    private void updateArrow(Point p) {
        arrowTip = p;
        updateSimulationForce();
        repaint();
    }

    private void updateSimulationForce() {
        if (center == null || arrowTip == null) return;

        double dx = arrowTip.x - center.x;
        double dy = center.y - arrowTip.y; // y inversé

        if (Math.hypot(dx, dy) < ZERO_RADIUS) {
            simulation.setXYStrength(0, 0);
        } else {
            double scaleX = (double)(getWidth()/2 - 20) / MAX_FORCE;
            double scaleY = (double)(getHeight()/2 - 20) / MAX_FORCE;
            simulation.setXYStrength(dx / scaleX, dy / scaleY);
        }
    }

    public void updateArrowTipFromSimulation() {
        if (center == null) return;
        double scaleX = (double)(getWidth()/2 - 20) / MAX_FORCE;
        double scaleY = (double)(getHeight()/2 - 20) / MAX_FORCE;
        int x = center.x + (int)(simulation.getXStrength() * scaleX);
        int y = center.y - (int)(simulation.getYStrength() * scaleY);
        arrowTip = new Point(x, y);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth();
        int h = getHeight();
        center = new Point(w/2, h/2);
        if (arrowTip == null) updateArrowTipFromSimulation();

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Axes
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawLine(center.x, 0, center.x, h);
        g2.drawLine(0, center.y, w, center.y);

        // Graduations dynamiques
        g2.setColor(Color.GRAY);
        double pxPerUnitX = (double)(w/2 - 20) / MAX_FORCE;
        double pxPerUnitY = (double)(h/2 - 20) / MAX_FORCE;
        for (int i = -MAX_FORCE; i <= MAX_FORCE; i++) {
            if (i == 0) continue;
            int px = center.x + (int)(i * pxPerUnitX);
            int py = center.y - (int)(i * pxPerUnitY);
            g2.drawLine(px, center.y - 3, px, center.y + 3); // X
            g2.drawLine(center.x - 3, py, center.x + 3, py); // Y
        }

        // Flèche ou point
        if (arrowTip != null) {
            g2.setColor(Color.RED);
            double dx = arrowTip.x - center.x;
            double dy = arrowTip.y - center.y;
            if (Math.hypot(dx, dy) < ZERO_RADIUS) {
                g2.fillOval(center.x - 3, center.y - 3, 6, 6);
            } else {
                g2.drawLine(center.x, center.y, arrowTip.x, arrowTip.y);
                int len = 10;
                double angle = Math.atan2(dy, dx);
                int x1 = (int) (arrowTip.x - len * Math.cos(angle - Math.PI/6));
                int y1 = (int) (arrowTip.y - len * Math.sin(angle - Math.PI/6));
                int x2 = (int) (arrowTip.x - len * Math.cos(angle + Math.PI/6));
                int y2 = (int) (arrowTip.y - len * Math.sin(angle + Math.PI/6));
                g2.fillPolygon(new int[]{arrowTip.x, x1, x2}, new int[]{arrowTip.y, y1, y2}, 3);
            }
        }

        // Affichage valeurs de force
        g2.setColor(Color.RED);
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        String fx = String.format("Fx: %.2f", simulation.getXStrength());
        String fy = String.format("Fy: %.2f", simulation.getYStrength());
        g2.drawString(fx, 5, 15);
        g2.drawString(fy, 5, 30);
    }
}
