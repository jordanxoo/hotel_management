package hotel.management;
public class Worker extends Person {

    private int workerID;
    private String password;


    public Worker(String firstName, String lastName, int age, String password, int workerID)
    {
        super(firstName,lastName,age);

        this.password = password;

        this.workerID = workerID;
    }

    public int getWorkerID() {return workerID;}

    public String getPassword() {return password;}

    public void setPassword(String password) {this.password = password;}

    public void setWorkerID(int workerID) {this.workerID = workerID;}

    @Override
    public String toString() {
        return getFirstName() + " " + getLastName() + " (ID: " + workerID + ")";
    }
}



