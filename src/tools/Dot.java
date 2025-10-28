package tools;
import java.io.Serializable;
import java.util.ArrayList;

public class Dot implements Serializable {
    private static final long serialVersionUID = 2L;
    private double x = 0;
    private double y = 0;
    private double xStrength = 0;
    private double yStrength = 0;
    private boolean fixed = false;
    private ArrayList<Line> lines = new ArrayList<>();

    public Dot() {
    }

    public Dot(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Dot(double x, double y, boolean fixed) {
        this.x = x;
        this.y = y;
        this.fixed = fixed;
    }

    public double getX() {
        return x;
    }

    public double getNextX() {
        return x + xStrength;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public double getNextY() {
        return y + yStrength;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setXY(double x, double y) {
        setX(x);
        setY(y);
    }

    public double applyXStrength(double xStrength) {
        if (!isFixed())
            this.xStrength = this.xStrength + xStrength;
        return this.xStrength;
    }

    public double getXStrength() {
        return xStrength;
    }

    public void setXStrength(double xStrength) {
        if (!isFixed())
            this.xStrength = xStrength;
    }

    public double applyYStrength(double yStrength) {
        if (!isFixed())
            this.yStrength = this.yStrength + yStrength;
        return this.yStrength;
    }

    public double getYStrength() {
        return yStrength;
    }

    public void setYStrength(double yStrength) {
        if (!isFixed())
            this.yStrength = yStrength;
    }

    public void applyXYStrength(double xStrength, double yStrength) {
        applyXStrength(xStrength);
        applyYStrength(yStrength);
    }

    public void setXYStrength(double xStrength, double yStrength) {
        setXStrength(xStrength);
        setYStrength(yStrength);
    }

    public boolean isFixed() {
        return fixed;
    }

    public void setFixed(boolean fixed) {
        this.fixed = fixed;
        if (isFixed())
            xStrength = 0;
            yStrength = 0;
    }

    public double distance(Dot dot) {
        double xDif = getX() - dot.getX();
        double yDif = getY() - dot.getY();
        return Math.sqrt(xDif * xDif + yDif * yDif);
    }

    public double nextDistance(Dot dot) {
        double xDif = getNextX() - dot.getNextX();
        double yDif = getNextY() - dot.getNextY();
        return Math.sqrt(xDif * xDif + yDif * yDif);
    }

    public void addLine(Line line) {
        lines.add(line);
    }

    public ArrayList<Line> getLines() {
        return lines;
    }

    public int getNbLines() {
        return lines.size();
    }

    public boolean removeLine(Line line) {
        return lines.remove(line);
    }

    public void removeLines() {
        ArrayList<Line> copyLines = lines;
        lines = new ArrayList<>();
        for (Line line : copyLines)
            line.delete();
    }

    public void move() {
        setXY(getNextX(), getNextY());
    }
}
