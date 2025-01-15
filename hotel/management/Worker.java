package hotel.management;

public class Worker extends Person {
    private int workerID;
    private String password;

    public Worker(String firstName, String lastName, int age, String password, int workerID) {
        super(firstName, lastName, age);
        this.password = password;
        this.workerID = workerID;
    }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public void setWorkerID(int workerID) { this.workerID = workerID; }

    @Override
    public int getID() {
        return workerID;
    }

    @Override
    public String toString() {
        return "Worker: " + getFirstName() + " " + getLastName() + " (ID: " + workerID + ")";
    }
}