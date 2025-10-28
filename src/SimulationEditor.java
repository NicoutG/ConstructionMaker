import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Hashtable;
import tools.Simulation;

public class SimulationEditor extends JFrame {
    private SimulationPanel panel;
    private ForceControlPanel forcePanel;
    private Thread simulationThread;
    private boolean running = false;
    private int fps = 30;

    private final String PATH_SIMULATIONS = "/data/simulations";
    private final String PATH_MODELS = "/data/models";

    public SimulationEditor(Simulation simulation) {
        // --- Panel principal ---
        this.panel = new SimulationPanel(simulation);
        SelectionInfoPanel selectionInfoPanel = new SelectionInfoPanel(panel);
        panel.setInfoPanel(selectionInfoPanel);

        setTitle("Simulation Editor");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(panel, BorderLayout.CENTER);

        // --- Panel boutons en haut ---
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(0, 1, 5, 5)); // une colonne, espacements verticaux

        JButton saveBtn = new JButton("Save Simulation");
        JButton loadBtn = new JButton("Load Simulation");
        JButton saveModelBtn = new JButton("Save Model");
        JButton loadModelBtn = new JButton("Load Model");
        JButton simulateBtn = new JButton("Simulate / Pause");
        JButton resetBtn = new JButton("Reset");

        // --- Slider FPS ---
        JSlider fpsSlider = new JSlider(1, 100, fps);
        fpsSlider.setMinorTickSpacing(5);
        fpsSlider.setPaintTicks(true);
        fpsSlider.setPaintLabels(true);
        Hashtable<Integer, JLabel> labels = new Hashtable<>();
        labels.put(20, new JLabel("20"));
        labels.put(40, new JLabel("40"));
        labels.put(60, new JLabel("60"));
        labels.put(80, new JLabel("80"));
        labels.put(100, new JLabel("100"));
        fpsSlider.setLabelTable(labels);
        fpsSlider.addChangeListener(_ -> fps = fpsSlider.getValue());

        buttonsPanel.add(saveBtn);
        buttonsPanel.add(loadBtn);
        buttonsPanel.add(saveModelBtn);
        buttonsPanel.add(loadModelBtn);
        buttonsPanel.add(simulateBtn);
        buttonsPanel.add(resetBtn);
        buttonsPanel.add(new JLabel("FPS:"));
        buttonsPanel.add(fpsSlider);

        // --- ForceControlPanel centré et carré --- 
        forcePanel = new ForceControlPanel(simulation); 
        forcePanel.setPreferredSize(new Dimension(200, 200)); // carré forceContainer.add(forcePanel);

        // --- Conteneur Est ---
        JPanel eastContainer = new JPanel();
        eastContainer.setLayout(new BoxLayout(eastContainer, BoxLayout.Y_AXIS));

        eastContainer.add(buttonsPanel);
        eastContainer.add(Box.createRigidArea(new Dimension(0, 10))); // petit espace
        eastContainer.add(selectionInfoPanel);
        eastContainer.add(Box.createRigidArea(new Dimension(0, 10))); // petit espace
        eastContainer.add(forcePanel);

        add(eastContainer, BorderLayout.EAST);

        // --- Actions des boutons ---
        saveBtn.addActionListener(_ -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setCurrentDirectory(new File(getProjectPath() + PATH_SIMULATIONS));
            chooser.setSelectedFile(new File("simulation.dat"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                simulation.save(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        loadBtn.addActionListener(_ -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setCurrentDirectory(new File(getProjectPath() + PATH_SIMULATIONS));
            chooser.setSelectedFile(new File("simulation.dat"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                simulation.load(chooser.getSelectedFile().getAbsolutePath());
                panel.repaint();
                forcePanel.updateArrowTipFromSimulation();
            }
        });

        saveModelBtn.addActionListener(_ -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setCurrentDirectory(new File(getProjectPath() + PATH_MODELS));
            chooser.setSelectedFile(new File("model.dat"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                simulation.saveAsModel(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        loadModelBtn.addActionListener(_ -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setCurrentDirectory(new File(getProjectPath() + PATH_MODELS));
            chooser.setSelectedFile(new File("model.dat"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                simulation.loadModel(chooser.getSelectedFile().getAbsolutePath());
                panel.repaint();
            }
        });

        simulateBtn.addActionListener(_ -> {
            if (running) {
                running = false;
            } else {
                running = true;
                simulationThread = new Thread(() -> {
                    while (running) {
                        long start = System.currentTimeMillis();
                        long target = 1000 / fps;
                        simulation.setTargetTime(target);
                        simulation.tick();
                        panel.repaint();
                        long end = System.currentTimeMillis();
                        long duration = end - start;
                        try {
                            Thread.sleep(Math.max(0, target - duration));
                        } catch (InterruptedException ex) {}
                    }
                });
                simulationThread.start();
            }
        });

        resetBtn.addActionListener(_ -> {
            running = false;
            simulation.reset();
            panel.reset();
            forcePanel.updateArrowTipFromSimulation();
        });

        setVisible(true);
    }

    private String getProjectPath() {
        File project = new File(System.getProperty("user.dir"));
        return project.getAbsolutePath();
    }

    public static void main(String[] args) {
        new SimulationEditor(new Simulation());
    }
}
