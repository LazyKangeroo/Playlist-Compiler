import java.util.Scanner;

import com.google.api.services.youtube.model.SearchListResponse;
import com.google.api.services.youtube.model.SearchResult;

import playlist.UserPlaylist;

import java.util.ArrayList;
import java.util.List;

import track.Track;
import yt_api.yt;

public class Main {
    public static void main(String[] args) throws Exception {
        //! Create API
        //? One OAuth
        yt api = new yt();

        //! init scanner
        Scanner scanner = new Scanner(System.in);

        // Create playlist
        System.out.println("PLAYLIST-COMPILER");

        System.out.println("Title: ");
        String title = scanner.nextLine();

        System.out.println("(1) Private\n(2) Public");
        int n = scanner.nextInt();
        String privacy;
        switch (n) {
            case 1:
                privacy = "private";
                break;
            default:
                privacy = "public";
                break;
        }

        //! Initalise custom playlist
        UserPlaylist userPlaylist = new UserPlaylist(title, privacy);
        String playlistId = api.createPlaylist(title, privacy);
        userPlaylist.setId(playlistId);

        //System.out.println(userPlaylist.toString());

        // Get tracks
        System.out.println("--TRACKS--\n\nFormat: <title> - <artist>\n(Type '#' to finish)\n");

        List<String> lines = new ArrayList<>();

        while (true) {
            String line = scanner.nextLine();
            if (line.isEmpty()) {
                continue;
            } else if (line.equals("#")) {
                break;
            }
            lines.add(line);
        }
        //! Close scanner
        scanner.close();

        System.out.println("------------------------------------");

        //! Get values from lines
        List<Track> songs = new ArrayList<>();
        for (String item : lines) {
            Track track = new Track(item);
            songs.add(track);
        }

        //? Search songs
        for (Track track : songs) {

            SearchListResponse response = api.searchSongs(String.format("%s by %s", track.name, track.artist));

            if (songs.isEmpty()) {
              System.out.println(String.format("No tracks found. [%s]", track.name));
              continue;
            }

            SearchResult result = response.getItems().get(0);

            String videoTitle = result.getSnippet().getTitle();
            String videoId = result.getId().getVideoId();
            String channelId = result.getId().getChannelId();
            String channelTitle = result.getSnippet().getChannelTitle();

            track.setIdValues(videoTitle,videoId,channelTitle,channelId);

            boolean additionStatus =  api.addSongs(track, userPlaylist);
            if (!additionStatus) {
                //? Unsuccessful addition
                // TODO: Add array for failed additions, then make que for them
                continue;
            }
        }

        // for (Track track: songs) {
        //    System.out.println(track.toString());
        // }
    }

}