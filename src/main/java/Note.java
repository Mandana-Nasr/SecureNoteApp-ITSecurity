public class Note {
    private int noteID;
    private int userID;
    private String content;

    public void  setNoteID(int noteID) {
        this.noteID = noteID;
    }
    public int getNoteID() {
        return noteID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }
    public int getUserID() {
        return userID;
    }

    public void setContent(String content) {
        this.content = content;
    }
    public String getContent() {
        return content;
    }


}
