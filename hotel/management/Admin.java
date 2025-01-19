package hotel.management;

public class Admin extends Person {
    private int adminID;
    private String password;

    public Admin(String firstName, String lastName, int age, String password, int adminID) {
        super(firstName, lastName, age);
        this.password = password;
        this.adminID = adminID;
    }

    public String getPassword() { return password; }
    public void setPassword(String password) {
        this.password = password;
    }
    public void setAdminID(int adminID) {
        this.adminID = adminID;
    }

    @Override
    public int getID() {
        return adminID;
    }

    @Override
    public String toString() {
        return "Admin: " + getFirstName() + " " + getLastName() + " (ID: " + adminID + ")";
    }
}