
package model;

public class Admin extends User {

    public Admin(String username, String email, String password) {
        super(username, email, password);
    }

    public void addQuestion() {
        System.out.println("Admin can add new questions.");
    }

    @Override
    public void displayRole() {
        System.out.println("Role: Quiz Administrator");
    }
}
