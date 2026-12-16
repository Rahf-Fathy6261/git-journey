package user;
public class Teacher extends User {

    public Teacher(String username, String password) {
        super(username, password);
    }

    @Override
    public void showMenu() {

        System.out.println("===== TEACHER MENU =====");
        System.out.println("1. Add Question");
        System.out.println("2. View Questions");
        System.out.println("3. Logout");
    }
}
