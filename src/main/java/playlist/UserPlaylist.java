package playlist;

public class UserPlaylist {
    public String title;
    public String privacy;

    public String id;

    public UserPlaylist(String title, String privacy) {
        this.title = title;
        this.privacy = privacy;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String toString() {
        return String.format("Title: %s\nPrivacy Status: %s\nID: %s", this.title,this.privacy,this.id);
    }
}
