package track;

public class UnresolvedTrack {
    public String videoTitle;
    public String videoId;
    public String channelTitle;
    public String channelId;

    public UnresolvedTrack(String videoTitle, String videoId, String channelTitle, String channelId) {
        this.channelId = channelId;
        this.channelTitle = channelTitle;
        this.videoId = videoId;
        this.videoTitle = videoTitle;
    }

    // TODO: Make unresloved handler
    // TODO: Unresloved que for start up of application
    // TODO: Unresloved save point after searches complete
    // TODO: Removing unresolved after being resloved
}
