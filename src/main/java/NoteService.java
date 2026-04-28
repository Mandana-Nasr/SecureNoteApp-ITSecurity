import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class NoteService {

    public void createNote(int userId, String content) {
        String sqlInsert = """
                INSERT INTO notes(user_id, content)values
                (?,?)""";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {

            psInsert.setInt(1, userId);
            psInsert.setString(2, content);
            psInsert.executeUpdate();
            System.out.println("Note created successfully");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void showMyNotes(int userId) {
        String sqlSelect = """
                SELECT * 
                FROM notes 
                WHERE user_id = ?""";


        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psSelect = conn.prepareStatement(sqlSelect)) {

            psSelect.setInt(1, userId);

            ResultSet rs = psSelect.executeQuery();

            System.out.println("Your notes:");
            System.out.println("---------------");

            while (rs.next()) {
                System.out.println("Note:" + rs.getString("note_id") + " " + rs.getString("reg_date") + " " + rs.getString("content"));

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteNotes(int userId, int noteID) {

        String sqlDelete = """
                DELETE FROM notes
                WHERE user_id = ? AND note_id = ?""";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psDelete = conn.prepareStatement(sqlDelete)) {

            psDelete.setInt(1, userId);
            psDelete.setInt(2, noteID);
            int rows = psDelete.executeUpdate();
            if (rows > 0) {
                System.out.println("Note deleted successfully");
            } else {
                System.out.println("No note with that id or you don't have permission!");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void updateNote(int userId, int noteId, String content) {
        String sqlUpdate = """
                UPDATE notes
                SET content = ? WHERE user_id = ? AND note_id = ?""";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psupdate = conn.prepareStatement(sqlUpdate)) {

            psupdate.setString(1, content);
            psupdate.setInt(2, userId);
            psupdate.setInt(3, noteId);

            psupdate.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    public void showAllNotes() {
        String sqlSelect = """
                SELECT notes.note_id, users.username, notes.content
                FROM notes
                JOIN users on users.user_id = notes.user_id""";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psSelect = conn.prepareStatement(sqlSelect)) {
            ResultSet rs = psSelect.executeQuery();

            System.out.println("------------All notes------------");
            while (rs.next()) {
                System.out.println(rs.getInt("note_id")+" "+rs.getString("username") + " " + rs.getString("content"));
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public void deleteNotesAdmin(int noteID) {

        String sqlDelete = """
                DELETE FROM notes
                WHERE note_id = ?""";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psDelete = conn.prepareStatement(sqlDelete)) {

            psDelete.setInt(1, noteID);
            int rows = psDelete.executeUpdate();
            if (rows > 0) {
                System.out.println("Note deleted successfully");
            } else {
                System.out.println("No note with that id!");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}

