import java.util.List;
import java.util.Scanner;

import playlist.UserPlaylist;
import playlist.PlaylistSelection;
import track.TrackHandler;
import track.UnresolvedTrack;
import yt_api.YT;

public class Main {
    public static void main(String[] args) throws Exception {
        //! Create API
        //? One OAuth
        YT api = new YT();

        //! init scanner
        Scanner scanner = new Scanner(System.in);

        // Playlist Selection
        System.out.println("PLAYLIST-COMPILER");

        UserPlaylist userPlaylist = PlaylistSelection.selectPlaylist(api, scanner);

        // Get tracks
        List<UnresolvedTrack> unresolvedTracks = TrackHandler.handler(api, scanner, userPlaylist);

        if (!unresolvedTracks.isEmpty()) {
            System.out.println("The following tracks didn't get added to playlist:");

            for (UnresolvedTrack ut : unresolvedTracks) {
                System.out.println(String.format("Video Title: %s\nChannel Title: %s", ut.videoTitle, ut.channelTitle));
            }

        } else if (unresolvedTracks.isEmpty()) {
            System.out.println("All tracks successfully added to playlist.");
        }
        //TODO: have user manually check that all songs are correctly selected, and oppertunity to change it
        //TODO: Delete playlist options
        //TODO: Rename playlist
        //TODO: Remove songs from playlist

        //! Closing scanner
        scanner.close();
    }

}