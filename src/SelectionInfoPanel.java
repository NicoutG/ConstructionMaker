import javax.swing.*;
import java.awt.*;
import tools.Dot;
import tools.Line;

public class SelectionInfoPanel extends JPanel {
    private JLabel titleLabel;
    private JLabel infoLabel;
    private JButton fixButton;
    private JSlider rigiditySlider;
    private JLabel rigidityValueLabel;
    private JTextField lengthField;
    private JLabel lengthLabel;
    private JPanel lengthPanel;

    private Dot selectedDot = null;
    private Line selectedLine = null;

    public SelectionInfoPanel(SimulationPanel simulationPanel) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Info selection"));

        titleLabel = new JLabel("No object selected");
        infoLabel = new JLabel("<html></html>");
        infoLabel.setVerticalAlignment(SwingConstants.TOP);
        JScrollPane infoScroll = new JScrollPane(infoLabel);
        infoScroll.setPreferredSize(new Dimension(180, 90));

        fixButton = new JButton("Fix");
        fixButton.setVisible(false);
        fixButton.addActionListener(_ -> {
            if (selectedDot != null) {
                selectedDot.setFixed(!selectedDot.isFixed());
                updateDotInfo(selectedDot);
                simulationPanel.repaint();
            }
        });

        rigiditySlider = new JSlider(0, 100, 50);
        rigiditySlider.setVisible(false);
        rigiditySlider.setPaintTicks(true);
        rigiditySlider.setPaintLabels(true);
        rigiditySlider.setMajorTickSpacing(25);
        rigiditySlider.setMinorTickSpacing(5);

        rigidityValueLabel = new JLabel("Rigidity: 0.50");
        rigidityValueLabel.setVisible(false);

        rigiditySlider.addChangeListener(_ -> {
            if (selectedLine != null) {
                double rigidity = rigiditySlider.getValue() / 100.0;
                selectedLine.setRigidity(rigidity);
                rigidityValueLabel.setText(String.format("Rigidity: %.2f", rigidity));
                simulationPanel.repaint();
            }
        });

        // Champ éditable pour la longueur + label
        lengthLabel = new JLabel("Length: ");
        lengthField = new JTextField(6);
        lengthField.addActionListener(_ -> {
            if (selectedLine != null) {
                try {
                    double newLength = Double.parseDouble(lengthField.getText().replace(',', '.'));
                    selectedLine.setLength(newLength);
                    simulationPanel.repaint();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Valeur invalide", "Erreur", JOptionPane.ERROR_MESSAGE);
                    lengthField.setText(String.format("%.2f", selectedLine.getLength()));
                }
            }
        });
        lengthPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        lengthPanel.add(lengthLabel);
        lengthPanel.add(lengthField);
        lengthPanel.setVisible(false);

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(infoScroll, BorderLayout.CENTER);

        // Bottom panel vertical
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.add(fixButton);
        bottomPanel.add(Box.createVerticalStrut(5));
        bottomPanel.add(lengthPanel);
        bottomPanel.add(Box.createVerticalStrut(5));
        bottomPanel.add(rigiditySlider);
        bottomPanel.add(rigidityValueLabel);

        add(topPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(200, 250));
        setVisible(false);
    }

    public void updateSelection(Dot dot, Line line) {
        this.selectedDot = dot;
        this.selectedLine = line;

        if (dot != null) {
            updateDotInfo(dot);
            setVisible(true);
        } else if (line != null) {
            updateLineInfo(line);
            setVisible(true);
        } else {
            setVisible(false);
        }
        revalidate();
        repaint();
    }

    private void updateDotInfo(Dot dot) {
        titleLabel.setText("Dot selected");
        infoLabel.setText(String.format("<html>X: %.2f<br>Y: %.2f<br>Fixed: %s</html>",
                dot.getX(), dot.getY(), dot.isFixed() ? "Yes" : "No"));
        fixButton.setText(dot.isFixed() ? "Unfix" : "Fix");
        fixButton.setVisible(true);

        rigiditySlider.setVisible(false);
        rigidityValueLabel.setVisible(false);
        lengthPanel.setVisible(false);
    }

    private void updateLineInfo(Line line) {
        titleLabel.setText("Line selected");

        double x1 = line.getDot1().getX();
        double y1 = line.getDot1().getY();
        double x2 = line.getDot2().getX();
        double y2 = line.getDot2().getY();
        infoLabel.setText(String.format(
                "<html>Dot1: (%.2f, %.2f)<br>Dot2: (%.2f, %.2f)<br>Distance: %.2f</html>",
                x1, y1, x2, y2, line.getDistance()
        ));

        // Affichage du champ Length
        lengthPanel.setVisible(true);
        lengthField.setText(String.format("%.2f", line.getLength()));

        fixButton.setVisible(false);

        rigiditySlider.setVisible(true);
        rigidityValueLabel.setVisible(true);
        rigiditySlider.setValue((int)(line.getRigidity() * 100));
        rigidityValueLabel.setText(String.format("Rigidity: %.2f", line.getRigidity()));
    }
}
