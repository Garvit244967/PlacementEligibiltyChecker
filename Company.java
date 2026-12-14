
public class Company {
    private final String name;
    private final double minCgpa;
    private final int maxBacklogs;

    public Company(String name, double minCgpa, int maxBacklogs) {
        this.name = name;
        this.minCgpa = minCgpa;
        this.maxBacklogs = maxBacklogs;
    }

    public String getName() {
        return name;
    }

    public double getMinCgpa() {
        return minCgpa;
    }

    public int getMaxBacklogs() {
        return maxBacklogs;
    }
}
