package track;

public class Track {
    // Inputted values
    public String name;
    public String artist;

    // Searched values (ID's)
    public String videoTitle;
    public String channelTitle;
    public String videoId;
    public String channelId;

    public Track(String track) {
        String[] parts = track.split("-");
        this.name = parts[0].trim();
        this.artist = parts[1].trim();
    }

    public void setIdValues(String videoTitle, String videoId,String channelTitle, String channelId) {
        this.videoId = videoId;
        this.channelId = channelId;
        this.videoTitle = videoTitle;
        this.channelTitle = channelTitle;
    }

    public String toString() {
        return String.format("Title: %s\nVideo ID: %s\nChannel Name: %s\nChannel ID: %s", this.videoTitle,this.videoId,this.channelTitle,this.channelId);
    }
}
