package hotel.management;

public class Admin extends Person {

    private int adminID;
    private String password;


    public Admin(String firstName, String lastName, int age, String password, int adminID)
    {
        super(firstName,lastName,age);

        this.password = password;

        this.adminID = adminID;
    }

    public int getAdminID() {return adminID;}

    public String getPassword() {return password;}

    public void setPassword(String password) {this.password = password;}

    public void setAdminID(int adminID) {this.adminID = adminID;}
}

