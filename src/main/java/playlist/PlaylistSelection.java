package playlist;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.google.api.services.youtube.model.Playlist;
import com.google.api.services.youtube.model.PlaylistListResponse;

import yt_api.YT;

/*
    Handler
*/

public class PlaylistSelection {
    public static  UserPlaylist selectPlaylist(YT api, Scanner scanner) throws Exception {

        System.out.println("\nPlaylist Options:");
        System.out.println("(1) Existing Playlist.\n(2) New Playlist.");

        int n1 = scanner.nextInt();
        scanner.nextLine();

        //? Playlist Types
        switch (n1) {
            case 1:
                return existingPlaylist(api, scanner);
            case 2:
                return newPlaylist(api, scanner);
            default:
                System.err.println("No option selected.");
                scanner.close();
                return null;
        }
    }

    /*
        Existing Playlist Creator
    */
    private static UserPlaylist existingPlaylist(YT api, Scanner scanner) throws Exception {
        int index = 1;

        PlaylistListResponse playlistResponse = api.getExistingPlaylist();
        List<UserPlaylist> playlistArray = new ArrayList<>();

        System.out.println();
        for (Playlist playlist : playlistResponse.getItems()) {
            UserPlaylist existingPlaylist = new UserPlaylist(playlist.getSnippet().getTitle(), playlist.getStatus().getPrivacyStatus());
            existingPlaylist.setId(playlist.getId());

            playlistArray.add(existingPlaylist);

            System.out.println(String.format("(%s) Title: %s", index, existingPlaylist.title));

            index++;
        }

        //! Validate
        if (playlistArray.isEmpty()) {
            System.out.println("No existing Playlist found.");
            scanner.close();
            System.exit(0);
        }

        int n3 = scanner.nextInt();
        scanner.nextLine();

        //! Validate selection
        if (n3 < 1 || n3 > playlistArray.size()) {
            System.out.println("Invalid playlist selection.");
            scanner.close();
            System.exit(0);
        }

        return playlistArray.get(n3 - 1);
    }

    private static UserPlaylist newPlaylist(YT api, Scanner scanner) throws Exception {

        System.out.println("New Playlist Title: ");
        String title = scanner.nextLine();

        System.out.println("(1) Private\n(2) Public");
        int n2 = scanner.nextInt();
        scanner.nextLine();

        String privacy;
        switch (n2) {
            case 1:
                privacy = "private";
                break;
            case 2:
                privacy = "public";
                break;
            default:
                System.out.println("Invalid privacy selection.");
                scanner.close();
                System.exit(0);
                return null;
        }

        //! Initalise custom playlist
        UserPlaylist playlist = new UserPlaylist(title, privacy);
        String playlistId = api.createPlaylist(title, privacy);
        playlist.setId(playlistId);

        return playlist;
    }
}
