import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.Scanner;

public class UserService {
    Scanner sc = new Scanner(System.in);
    NoteService noteService = new NoteService();

    public boolean registerUser(String username, String password) {

        String sqlSelect = """
                SELECT *
                FROM users
                WHERE username = ?""";

        String sqlInsert = """
                INSERT INTO users(username, password_hash)values
                (?, ?)""";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psSelect = conn.prepareStatement(sqlSelect)) {

            psSelect.setString(1, username);
            ResultSet rs = psSelect.executeQuery();

            if (rs.next()) {
                System.out.println("User already exists! Try again.");
                return false;
            } else {
                try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                    psInsert.setString(1, username);

                    psInsert.setString(2, hashSHA256(password));
                    psInsert.executeUpdate();
                    System.out.println("User successfully inserted!");
                    return true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }

    }

    public static String hashSHA256(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hashedPassword = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashedPassword);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not working", e);
        }
    }

    public void loginUser(String username, String password) {
        String sqlSelect = """
                SELECT *
                FROM users
                WHERE username = ? AND password_hash = ?""";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psSelect = conn.prepareStatement(sqlSelect)) {

            psSelect.setString(1, username);
            psSelect.setString(2, hashSHA256(password));
            ResultSet rs = psSelect.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");
                String name = rs.getString("username");
                String usersRoles = rs.getString("role");

                if (usersRoles.equals("ADMIN")) {
                    adminMenu(userId, username);


                } else {
                    userMenu(userId, username);
                }

            } else {
                System.out.println("Username or password is incorrect!");
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();

        }

    }

    public void changePassword(int userId, String oldPassword) {
        String sqlUpdate = """
                UPDATE users
                SET password_hash = ?
                WHERE user_id = ? AND password_hash = ?""";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {

            System.out.println("Enter new password!");
            String newPassword = sc.nextLine();

            psUpdate.setString(1, hashSHA256(newPassword));
            psUpdate.setInt(2, userId);
            psUpdate.setString(3, hashSHA256(oldPassword));

            int rs = psUpdate.executeUpdate();
            if (rs > 0) {
                System.out.println("Password has been changed!");
            } else {
                System.out.println("Wrong password!");
            }
        } catch (Exception e) {
            e.printStackTrace();

        }
    }


    public void userMenu(int userId, String name) {
        boolean loggedIn = true;

        while (loggedIn) {

            System.out.println("Welcome " + name + "!");
            System.out.println("---------------------------");
            System.out.println("1- Create note");
            System.out.println("2- Show my notes");
            System.out.println("3- Logout");
            System.out.println("4- Change password");
            System.out.println("5- Delete note");
            System.out.println("6- Edit note");
            String inlogChoice = sc.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(inlogChoice);

            } catch (NumberFormatException e) {
                System.out.println("Wrong choice! Choose a number between 1 and 6!");
                continue;
            }
            switch (choice) {
                case 1:
                    System.out.println("Please write your note!");
                    String note = sc.nextLine();
                    noteService.createNote(userId, note);
                    break;
                case 2:
                    noteService.showMyNotes(userId);
                    break;
                case 3:
                    loggedIn = false;
                    return;

                case 4:
                    System.out.println("Insert your old password!");
                    String oldPassword = sc.nextLine();
                    changePassword(userId, oldPassword);
                    break;

                case 5:
                    noteService.showMyNotes(userId);
                    System.out.println("Press the number of note to delete");
                    String deleteNote = sc.nextLine();
                    int intDeleteNoteId = Integer.parseInt(deleteNote);
                    noteService.deleteNotes(userId, intDeleteNoteId);
                    break;

                case 6:
                    noteService.showMyNotes(userId);
                    System.out.println("Press the number of note to edit");
                    String editNote = sc.nextLine();
                    int intEditNoteId = Integer.parseInt(editNote);
                    System.out.println("Insert your new content");
                    String newContent = sc.nextLine();
                    noteService.updateNote(userId, intEditNoteId, newContent);
                    break;

                default:
                    System.out.println("Wrong choice! Choose a number between 1-6!");
            }
        }
    }


    public void adminMenu(int userId, String username) {

        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("Welcome " + username + "!");
            System.out.println("---------------------------");
            System.out.println("1- Show all notes");
            System.out.println("2- delete note");
            System.out.println("3- logout");
            System.out.println("");
            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            }catch (NumberFormatException e) {
                System.out.println("Wrong choice! Choose a number between 1-3!");
                continue;
            }

            switch (choice) {
                case 1:
                    noteService.showAllNotes();
                    break;

                case 2:
                    noteService.showAllNotes();
                    System.out.println("Press the number of note to delete");
                    String deleteNote = sc.nextLine();
                    noteService.deleteNotesAdmin(Integer.parseInt(deleteNote));
                    break;

                case 3:
                    loggedIn = false;
                    return;

                default:
                    System.out.println("Wrong choice! Choose a number between 1-3!");
            }
        }
    }

}
