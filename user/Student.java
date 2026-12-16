package user;


public class Student extends User {

    public Student(String username, String password) {
        super(username, password);
    }

    @Override
    public void showMenu() {

        System.out.println("===== STUDENT MENU =====");
        System.out.println("1. Start Quiz");
        System.out.println("2. View Score");
        System.out.println("3. Logout");
    }
}
