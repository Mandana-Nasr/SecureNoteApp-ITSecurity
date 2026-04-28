
import java.util.Scanner;

public class SecureNotesApp {

    static void main() {
        int choiceInt;

        UserService userService = new UserService();

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("----------Home page----------");
            System.out.println("1- User registration");
            System.out.println("2- Login system");
            System.out.println("Please enter your choice! (1-2)");

            String choice = sc.nextLine();
            try {
                choiceInt = Integer.parseInt(choice);

            } catch (Exception e) {
                System.out.println("Please enter a valid choice! (1-2)");
                continue;
            }


            switch (choiceInt) {
                case 1:
                    boolean registered = false;
                    while (!registered) {
                        System.out.println("Please enter your username: ");
                        String username = sc.nextLine();
                        System.out.println("Please enter your password: ");
                        String password = sc.nextLine();
                        registered = userService.registerUser(username, password);
                    }
                    break;
                case 2:
                    System.out.println("Please enter your user name: ");
                    String username1 = sc.nextLine();
                    System.out.println("Please enter your password: ");
                    String password2 = sc.nextLine();
                    userService.loginUser(username1, password2);
                    break;

                default:
                    System.out.println("Wrong choice! Choose a number between 1-2!");
            }

        }
    }
}
