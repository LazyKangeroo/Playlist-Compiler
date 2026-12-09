package yt_api;

import playlist.UserPlaylist;
import track.Track;

//! GOOGLE API PACKAGES
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.YouTube.Search;
import com.google.api.services.youtube.model.Playlist;
import com.google.api.services.youtube.model.PlaylistListResponse;
import com.google.api.services.youtube.model.SearchListResponse;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Collection;

import org.mortbay.util.IO;

import com.google.api.services.youtube.model.Playlist;
import com.google.api.services.youtube.model.PlaylistSnippet;
import com.google.api.services.youtube.model.PlaylistStatus;
import com.google.api.services.youtube.model.PlaylistItem;
import com.google.api.services.youtube.model.PlaylistItemSnippet;
import com.google.api.services.youtube.model.PlaylistListResponse;
import com.google.api.services.youtube.model.PlaylistItemListResponse;
import com.google.api.services.youtube.model.ResourceId;

public class yt {
    private static final String CLIENT_SECRETS = "/client/client_secret.json";
    private static final Collection<String> SCOPES =
        Arrays.asList("https://www.googleapis.com/auth/youtube.force-ssl");

    private static final String APPLICATION_NAME = "Playlist-Compiler";
    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();

    private final YouTube youtubeService;

    /*
        Constructor
    */
    public yt() throws GeneralSecurityException, IOException {
        this.youtubeService = getService();
    }


    /**
     * Create an authorized Credential object.
     */
    public static Credential authorize(final NetHttpTransport httpTransport) throws IOException {
        // Load client secrets.
        InputStream in = yt.class.getResourceAsStream(CLIENT_SECRETS);

        if (in == null) {
            throw new IOException("Could not find client_secret.json");
        }

        GoogleClientSecrets clientSecrets =
          GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

        // Build flow and trigger user authorization request.
        GoogleAuthorizationCodeFlow flow =
            new GoogleAuthorizationCodeFlow.Builder(httpTransport, JSON_FACTORY, clientSecrets, SCOPES)
            .setDataStoreFactory(
                new FileDataStoreFactory(new File("tokens"))
            )
            .setAccessType("offline")
            .build();


        Credential credential =
            new AuthorizationCodeInstalledApp(flow, new LocalServerReceiver()).authorize("user");
        return credential;
    }

    /**
     * Build and return an authorized API client service.
     */
    public static YouTube getService() throws GeneralSecurityException, IOException {
        final NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
        Credential credential = authorize(httpTransport);
        return new YouTube.Builder(httpTransport, JSON_FACTORY, credential)
            .setApplicationName(APPLICATION_NAME)
            .build();
    }

    /**
     * Call function to create and excucute API
     */
    public SearchListResponse searchSongs(String query)
        throws  IOException {
            YouTube.Search.List request = youtubeService.search().list("snippet");

            request.setQ(query);
            request.setType("video");
            request.setMaxResults(10L);
            request.setOrder("relevance");

            return request.execute();
    }

    public boolean addSongs(Track track, UserPlaylist userPlaylist)
    throws IOException {

        PlaylistItem playlistItem = new PlaylistItem();

        ResourceId resourceId = new ResourceId();
        resourceId.setKind("youtube#video");
        resourceId.setVideoId(track.videoId);

        PlaylistItemSnippet snippet = new PlaylistItemSnippet();
        snippet.setPlaylistId(userPlaylist.id);
        snippet.setResourceId(resourceId);

        playlistItem.setSnippet(snippet);

        YouTube.PlaylistItems.Insert request = youtubeService.playlistItems().insert("snippet", playlistItem);

        PlaylistItem response = request.execute();

        if (response.getId() == null) {
            System.out.println(String.format("Failed to add song. [%s]",track.videoTitle));
            return false;
        }
        return true;
    }

    public PlaylistListResponse getPlaylistArray()
        throws IOException {

            YouTube.Playlists.List request = youtubeService.playlists().list("snippet,contentDetails");

            request.setMine(true);
            request.setMaxResults(15L);

            return request.execute();
    }

    public String createPlaylist(String title, String privacy)
        throws IOException {

            Playlist playlist = new Playlist();

            PlaylistSnippet snippet = new PlaylistSnippet();
            snippet.setTitle(title);

            PlaylistStatus status = new PlaylistStatus();
            status.setPrivacyStatus(privacy);

            playlist.setSnippet(snippet);
            playlist.setStatus(status);

            Playlist response = youtubeService.playlists()
                .insert("snippet,status", playlist)
                .execute();

            return response.getId();
        }
}