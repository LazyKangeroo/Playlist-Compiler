package track;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.api.services.youtube.model.SearchListResponse;
import com.google.api.services.youtube.model.SearchResult;

import playlist.UserPlaylist;
import yt_api.YT;

public class TrackHandler {
    public static List<UnresolvedTrack> handler(YT api, Scanner scanner , UserPlaylist playlist) throws Exception {

        System.out.println("--TRACKS--\n\nFormat: <title> - <artist>\n(Type '#' to finish)\n");

        List<String> songList = new ArrayList<>();

        while (true) {
            String unformatedLine = scanner.nextLine();
            if (unformatedLine.isEmpty()) {
                continue;
            } else if (unformatedLine.contains("#")) {
                break;
            }
            songList.add(unformatedLine);
        }
        System.out.println("------------------------------------");

        // Format Tracks
        List<Track> trackList = formateTrack(songList);
        // Search Tracks
        trackList = searchTracks(api, trackList);

        // Adding songs
        List<UnresolvedTrack> unresolvedTracks = new ArrayList<>();
        for (Track track : trackList) {
            if (!addSong(api, track, playlist)) {
                unresolvedTracks.add(
                    new UnresolvedTrack(track.videoTitle, track.videoId, track.channelTitle, track.channelId)
                );
            }
        }
        return unresolvedTracks;
    }

    private static List<Track> formateTrack(List<String> songList) throws Exception {
        List<Track> songs = new ArrayList<>();
        for (String item : songList) {
            Track track = new Track(item);
            songs.add(track);
        }
        return songs;
    }

    private static List<Track> searchTracks(YT api, List<Track> trackList) throws Exception {
        for (Track track : trackList) {

            SearchListResponse searchResponse = api.searchSongs(String.format("%s by %s", track.name, track.artist));

            // Validate response
            if (searchResponse == null ||
                searchResponse.getItems() == null ||
                searchResponse.getItems().isEmpty()) {

                System.out.println(String.format("No tracks found. [%s]", track.name));
                continue;
            }

            // Get first search result
            SearchResult result = searchResponse.getItems().get(0);

            String videoTitle = result.getSnippet().getTitle();
            String videoId = result.getId().getVideoId();
            String channelId = result.getSnippet().getChannelId();
            String channelTitle = result.getSnippet().getChannelTitle();

            track.setIdValues(videoTitle,videoId,channelTitle,channelId);
        }

        return trackList;
    }

    private static boolean addSong(YT api, Track track, UserPlaylist playlist) throws Exception {
        boolean additionStatus = api.addSongs(track, playlist);

        if (!additionStatus) {
            System.err.println("Failed to add: " + track.name);
            return  false;
        }
        return true;
    }

}
