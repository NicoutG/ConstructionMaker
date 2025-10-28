package tools;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;

public class Model implements Serializable {
    private static final long serialVersionUID = 4L;
    private ArrayList<Dot> dots = new ArrayList<>();

    public Model() {

    }

    public Model(Dot ... dots) {
        if (dots != null)
            for (Dot dot : dots)
                this.dots.add(dot);
    }

    public void addDot(Dot dot) {
        dots.add(dot);
    }

    public ArrayList<Dot> getDots() {
        return dots;
    }

    public int getNbDots() {
        return dots.size();
    }

    public boolean removeDot(Dot dot) {
        dot.removeLines();
        return dots.remove(dot);
    }

    public ArrayList<Line> getLines() {
        HashSet<Line> linesSet = new HashSet<>();
        for (Dot dot : dots)
            linesSet.addAll(dot.getLines());
        return new ArrayList<>(linesSet);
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

    public boolean load(String path) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            Model model = (Model)ois.readObject();
            this.dots = model.dots;
            for (Dot dot : dots)
                dot.setXYStrength(0, 0);
            System.out.println("Loaded");
            return true;
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }
}
