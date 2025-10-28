package tools;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Stack;

public class Simulation implements Serializable {
    private static final long serialVersionUID = 1L;
    private ArrayList<Model> models = new ArrayList<>();
    private double xStrength = 0;
    private double yStrength = 0;

    private int nbRepetPerLine = 10;
    private double targetTimeMs = 10.0; // 100 fps
    private double smoothing = 0.1;

    public Simulation() {

    }

    public void addModel(Model model) {
        models.add(model);
    }

    public ArrayList<Model> getModels() {
        return models;
    }

    public int getNbModels() {
        return models.size();
    }

    public boolean removeModel(Model model) {
        boolean rem = models.remove(model);
        return rem;
    }

    public void addDot(Dot dot) {
        models.add(new Model(dot));
    }

    public ArrayList<Dot> getDots() {
        HashSet<Dot> dotsSet = new HashSet<>();
        for (Model model : models)
            dotsSet.addAll(model.getDots());
        return new ArrayList<>(dotsSet);
    }

    public int getNbDots() {
        return getDots().size();
    }

    public boolean removeDot(Dot dot) {
        boolean rem = false;
        for (Model model : models)
            rem = rem || model.removeDot(dot);
        return rem;
    }

    public ArrayList<Line> getLines() {
        ArrayList<Line> lines = new ArrayList<>();
        for (Model model : models)
            lines.addAll(model.getLines());
        return lines;
    }

    public double getXStrength() {
        return xStrength;
    }

    public void setXStrength(double xStrength) {
        this.xStrength = xStrength;
    }

    public double getYStrength() {
        return yStrength;
    }

    public void setYStrength(double yStrength) {
        this.yStrength = yStrength;
    }

    public void setXYStrength(double xStrength, double yStrength) {
        setXStrength(xStrength);
        setYStrength(yStrength);
    }

    public void tick() {
        ArrayList<Dot> dots = getDots();
        for (Dot dot : dots)
            dot.applyXYStrength(xStrength, yStrength);
        rectifyStrengthsAdaptative();
        for (Dot dot : dots)
            dot.move();
    }

    public void unify(Model model1, Model model2) {
        Model model3 = new Model();
        for (Dot dot : model1.getDots())
            model3.addDot(dot);
        for (Dot dot : model2.getDots())
            model3.addDot(dot);
        removeModel(model1);
        removeModel(model2);
        addModel(model3);
    }

    public void unifyAll() {
        Model model2 = getAllAsModel();
        models = new ArrayList<>();
        models.add(model2);
    }

    public void reset() {
        models = new ArrayList<>();
        xStrength = 0;
        yStrength = 0;
    }

    public ArrayList<ArrayList<Line>> getGroupsLines() {
        ArrayList<ArrayList<Line>> groupsLines = new ArrayList<>();
        ArrayList<Dot> dots = getDots();
        HashSet<Dot> visitedDots = new HashSet<>();
        for (Dot dot : dots) {
            if (dot.isFixed() || visitedDots.contains(dot))
                continue;
            ArrayList<Line> lines = getLinesGroup(dot);
            for (Line line : lines) {
                visitedDots.add(line.getDot1());
                visitedDots.add(line.getDot2());
            }
            groupsLines.add(lines);
        }
        return groupsLines;
    }

    public double getTargetTime() {
        return targetTimeMs;
    }

    public void setTargetTime(double ms) {
        targetTimeMs = ms;
    }

    public boolean save(String path) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(this);
            System.out.println("Saved");
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveAsModel(String path) {
        return getAllAsModel().save(path);
    }

    public boolean load(String path) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            Simulation sim = (Simulation) ois.readObject();
            this.models = sim.models;
            this.xStrength = sim.xStrength;
            this.yStrength = sim.yStrength;
            System.out.println("Loaded");
            return true;
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean loadModel(String path) {
        Model model = new Model();
        boolean loaded = model.load(path);
        if (loaded) {
            models.add(model);
        }
        return loaded;
    }

    private Model getAllAsModel() {
        Model model2 = new Model();
        for (Model model : models)
            for (Dot dot : model.getDots())
                model2.addDot(dot);
        return model2;
    }

    private ArrayList<Line> getLinesGroup(Dot startDot) {
        ArrayList<Line> groupLines = new ArrayList<>();
        HashSet<Dot> visitedDots = new HashSet<>();
        Stack<Dot> stack = new Stack<>();
        
        stack.push(startDot);
        visitedDots.add(startDot);
        
        while (!stack.isEmpty()) {
            Dot current = stack.pop();
            if (!current.isFixed())
                for (Line line : current.getLines()) {
                    if (groupLines.contains(line)) continue;
                    if (line.getDot1().equals(current) || line.getDot2().equals(current)) {
                        groupLines.add(line);
                        Dot other = line.getDot1().equals(current) ? line.getDot2() : line.getDot1();
                        if (!visitedDots.contains(other)) {
                            visitedDots.add(other);
                            stack.push(other);
                        }
                    }
                }
        }
        
        return groupLines;
    }

    private void rectifyStrengths(int nbRepetPerLine) {
        for (ArrayList<Line> lines : getGroupsLines()) {
            int nbLines = lines.size();
            int nbRepet = 1;
            if (1 < nbLines)
                nbRepet = nbRepetPerLine * nbLines;

            for (int i = 0; i < nbRepet; i++)
                for (Line line : lines)
                    line.rectifyStrengths(nbRepet);
        }
    }

    private void rectifyStrengthsAdaptative() {
        long start = System.nanoTime();

        rectifyStrengths(nbRepetPerLine);

        long end = System.nanoTime();
        double elapsedMs = (end - start) / 1e6;

        double ratio = targetTimeMs / elapsedMs;
        double newNb = nbRepetPerLine * Math.pow(ratio, smoothing);
        nbRepetPerLine = (int) Math.max(1, Math.min(200, newNb));
    }

}
