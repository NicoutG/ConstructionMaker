import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import tools.Dot;
import tools.Line;
import tools.Simulation;

public class SimulationPanel extends JPanel {
    private final Simulation simulation;
    private Dot selectedDot = null;    
    private Line selectedLine = null;
    private double scale = 1.0;
    private SelectionInfoPanel infoPanel;

    private double offsetX = 0;
    private double offsetY = 0;
    private Point lastMousePos = null;
    private boolean panning = false;

    public SimulationPanel(Simulation simulation) {
        this.simulation = simulation;
        setLayout(null);

        // Zoom molette
        addMouseWheelListener(e -> {
            double oldScale = scale;
            double delta = 0.1 * e.getPreciseWheelRotation();
            scale = Math.max(0.1, scale - delta);

            // Centre de l'écran en pixels
            int width = getWidth();
            int height = getHeight();
            double centerXpx = width / 2.0;
            double centerYpx = height / 2.0;

            // Convertir en coordonnées simulation
            double centerSimX = (centerXpx - offsetX - width/2.0) / oldScale;
            double centerSimY = -(centerYpx - offsetY - height/2.0) / oldScale;

            // Recalculer offset pour garder le centre fixé
            offsetX = centerXpx - (centerSimX * scale + width/2.0);
            offsetY = centerYpx + (centerSimY * scale - height/2.0);

            repaint();
        });


        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMousePos = e.getPoint();

                if (e.getButton() == MouseEvent.BUTTON3) {
                    Dot nearestDot = getDotAtPixel(e.getX(), e.getY());
                    Line nearestLine = nearestDot == null ? getLineAtPixel(e.getX(), e.getY()) : null;

                    if (nearestDot == null && nearestLine == null) {
                        panning = true;
                    } else {
                        if (nearestDot != null) simulation.removeDot(nearestDot);
                        else if (nearestLine != null) nearestLine.delete();

                        selectedDot = null;
                        selectedLine = null;
                        if (infoPanel != null) infoPanel.updateSelection(null, null);
                    }
                    repaint();
                } else if (e.getButton() == MouseEvent.BUTTON1) {
                    double x = (e.getX() - getWidth() / 2.0 - offsetX) / scale;
                    double y = (getHeight() / 2.0 - e.getY() + offsetY) / scale;

                    Dot clickedDot = getDotAtPixel(e.getX(), e.getY());
                    Line clickedLine = getLineAtPixel(e.getX(), e.getY());

                    if (clickedDot != null) {
                        if (selectedDot != null && selectedDot != clickedDot) {
                            new Line(selectedDot, clickedDot);
                            selectedDot = clickedDot;
                            selectedLine = null;
                        } else {
                            selectedDot = clickedDot;
                            selectedLine = null;
                        }
                        if (infoPanel != null) infoPanel.updateSelection(selectedDot, null);
                    } else if (clickedLine != null) {
                        selectedLine = clickedLine;
                        selectedDot = null;
                        if (infoPanel != null) infoPanel.updateSelection(null, selectedLine);
                    } else {
                        if (selectedDot == null && selectedLine == null) {
                            Dot newDot = new Dot(x, y);
                            simulation.addDot(newDot);
                            if (infoPanel != null) infoPanel.updateSelection(newDot, null);
                        } else {
                            selectedDot = null;
                            selectedLine = null;
                            if (infoPanel != null) infoPanel.updateSelection(null, null);
                        }
                    }
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    panning = false;
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (panning) {
                    Point current = e.getPoint();
                    offsetX += current.x - lastMousePos.x;
                    offsetY += current.y - lastMousePos.y;
                    lastMousePos = current;
                    repaint();
                }
            }
        });
    }

    public void reset() {
        selectedDot = null;
        selectedLine = null;
        scale = 1;
        offsetX = 0;
        offsetY = 0;
        repaint();
    }

    public void setInfoPanel(SelectionInfoPanel infoPanel) {
        this.infoPanel = infoPanel;
    }

    private Dot getDotAtPixel(int px, int py) {
        double threshold = 10;
        for (Dot dot : simulation.getDots()) {
            double sx = getWidth() / 2.0 + dot.getX() * scale + offsetX;
            double sy = getHeight() / 2.0 - dot.getY() * scale + offsetY;
            if (Math.hypot(px - sx, py - sy) <= threshold) return dot;
        }
        return null;
    }

    private Line getLineAtPixel(int px, int py) {
        double threshold = 5;
        for (Line line : simulation.getLines()) {
            double x1 = getWidth() / 2.0 + line.getDot1().getX() * scale + offsetX;
            double y1 = getHeight() / 2.0 - line.getDot1().getY() * scale + offsetY;
            double x2 = getWidth() / 2.0 + line.getDot2().getX() * scale + offsetX;
            double y2 = getHeight() / 2.0 - line.getDot2().getY() * scale + offsetY;
            if (ptLineDistance(x1, y1, x2, y2, px, py) <= threshold) return line;
        }
        return null;
    }

    private double ptLineDistance(double x1, double y1, double x2, double y2, double px, double py) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        if (dx == 0 && dy == 0) return Math.hypot(px - x1, py - y1);
        double t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy);
        t = Math.max(0, Math.min(1, t));
        double projX = x1 + t * dx;
        double projY = y1 + t * dy;
        return Math.hypot(projX - px, projY - py);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (simulation == null) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // --- Grille (coordonnées écran) ---
        int gridSize = (int)(10 * scale); // grille 10 unités simulation adaptée au zoom
        int offsetXpx = (int)offsetX;
        int offsetYpx = (int)offsetY;

        int centerX = width / 2 + offsetXpx;
        int centerY = height / 2 + offsetYpx;

        // lignes verticales
        for (int x = centerX % gridSize; x < width; x += gridSize) {
            g2.setColor((x == centerX) ? Color.DARK_GRAY : new Color(200, 200, 200));
            g2.drawLine(x, 0, x, height);
        }
        // lignes horizontales
        for (int y = centerY % gridSize; y < height; y += gridSize) {
            g2.setColor((y == centerY) ? Color.DARK_GRAY : new Color(200, 200, 200));
            g2.drawLine(0, y, width, y);
        }

        // --- Transformation pour les objets ---
        g2.translate(width / 2.0 + offsetX, height / 2.0 + offsetY);
        g2.scale(scale, -scale); // inverser Y pour le système simulation

        // --- Lignes ---
        for (Line line : simulation.getLines()) {
            g2.setColor(line == selectedLine ? Color.BLUE : Color.GRAY);
            Dot d1 = line.getDot1();
            Dot d2 = line.getDot2();
            g2.setStroke(new BasicStroke((float)(0.5 + 3 * line.getRigidity())));
            g2.drawLine((int)d1.getX(), (int)d1.getY(), (int)d2.getX(), (int)d2.getY());
        }

        // --- Points ---
        int radius = 6;
        for (Dot dot : simulation.getDots()) {
            if (dot.isFixed()) {
                g2.setColor(Color.BLACK);
                g2.fillOval((int)dot.getX() - radius/2 - 2, (int)dot.getY() - radius/2 - 2, radius+4, radius+4);
            }
            g2.setColor(dot == selectedDot ? Color.GREEN : Color.RED);
            g2.fillOval((int)dot.getX() - radius/2, (int)dot.getY() - radius/2, radius, radius);
        }
    }

}
