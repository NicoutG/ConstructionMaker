package tools;
import java.io.Serializable;
import java.util.Random;

public class Line implements Serializable {
    private static final long serialVersionUID = 3L;
    private double length;
    private Dot dot1;
    private Dot dot2;
    private double rigidity = 1; // 1.0 = rigid, 0.01 = elastic

    public Line(Dot dot1, Dot dot2) {
        setLength(dot1.distance(dot2));
        if (!alreadyExists(dot1, dot2)) {
            this.dot1 = dot1;
            this.dot2 = dot2;
            dot1.addLine(this);
            dot2.addLine(this);
        }
    }

    public Line(Dot dot1, Dot dot2, double length) {
        setLength(length);
        if (!alreadyExists(dot1, dot2)) {
            this.dot1 = dot1;
            this.dot2 = dot2;
            dot1.addLine(this);
            dot2.addLine(this);
        }
    }

    public Line(Dot dot1, Dot dot2, double length, double rigidity) {
        setLength(length);
        this.rigidity = rigidity;
        if (!alreadyExists(dot1, dot2)) {
            this.dot1 = dot1;
            this.dot2 = dot2;
            dot1.addLine(this);
            dot2.addLine(this);
        }
    }

    public double getLength() {
        return length;
    }

    public double getDistance() {
        return dot1.distance(dot2);
    }

    public void setLength(double length) {
        if (length < 0)
            System.out.println("Warning : Negative or null length");
        this.length = Math.abs(length);
    }

    public Dot getDot1() {
        return dot1;
    }

    public Dot getDot2() {
        return dot2;
    }

    public double getRigidity() {
        return rigidity;
    }

    public void setRigidity(double rigidity) {
        if (rigidity < 0 || 1 < rigidity)
            System.out.println("Warning : Rigidity must be beetween 0 and 1");
        this.rigidity = Math.max(0, Math.min(rigidity, 1));
    }

    public void rectifyStrengths(int nbRepet) {
        int numberFixed = (dot1.isFixed() ? 1 : 0) + (dot2.isFixed() ? 1 : 0);
        if (numberFixed < 2) {
            double nextDistance = dot1.nextDistance(dot2);
            double difDist = nextDistance - length;
            if (difDist != 0) {
                double xDif = dot2.getNextX() - dot1.getNextX();
                double yDif = dot2.getNextY() - dot1.getNextY();
                double distance = nextDistance;
                while (xDif == 0 && yDif == 0) {
                    Random random = new Random();
                    xDif = 1 - 2 * random.nextDouble();
                    yDif = 1 - 2 * random.nextDouble();
                    distance = Math.sqrt(xDif * xDif + yDif * yDif);
                }
                double normalize = rigidity * difDist / (distance * nbRepet);
                if (numberFixed == 0)
                    normalize = normalize / 2;
                double xStrengthDot1 = xDif * normalize;
                double yStrengthDot1 = yDif * normalize;
                if (!dot1.isFixed())
                    dot1.applyXYStrength(xStrengthDot1, yStrengthDot1);
                if (!dot2.isFixed())
                    dot2.applyXYStrength(-xStrengthDot1, -yStrengthDot1);
            }
        }
    }

    public void delete() {
        dot1.removeLine(this);
        dot2.removeLine(this);
    }

    private boolean alreadyExists(Dot dot1, Dot dot2) {
        for (Line line : dot1.getLines())
            if (line.getDot1() == dot2 || line.getDot2() == dot2)
                return true;
        for (Line line : dot1.getLines())
            if (line.getDot1() == dot2 || line.getDot2() == dot2)
                return true;
        return false;
    }
}
