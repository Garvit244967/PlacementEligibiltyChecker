
public class Student {
    private final String name;
    private final int rollNo;
    private final double cgpa;
    private final int backlogs;

    public Student(String name, int rollNo, double cgpa, int backlogs) {
        this.name = name;
        this.rollNo = rollNo;
        this.cgpa = cgpa;
        this.backlogs = backlogs;
    }

    public String getName() {
        return name;
    }

    public int getRollNo() {
        return rollNo;
    }

    public double getCgpa() {
        return cgpa;
    }

    public int getBacklogs() {
        return backlogs;
    }

    public void display() {
        System.out.printf("%-12d %-22s %-10.2f %-10d%n",
                rollNo, name, cgpa, backlogs);
    }
}
