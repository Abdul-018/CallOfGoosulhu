import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Net.HttpRequest;
import com.badlogic.gdx.Net.HttpResponse;
import com.badlogic.gdx.Net.HttpResponseListener;
import com.badlogic.gdx.backends.headless.HeadlessPreferences;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.net.HttpStatus;
import com.badlogic.gdx.utils.Array;
import io.github.goldengoose.world.Leaderboard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LeaderboardTest {

    // saves go here so the real leaderboard on this pc is not touched
    @TempDir
    File saveFolder;

    private Net stubNet;
    private Array<Leaderboard.Entry> shown;
    private boolean shownOnline;

    @BeforeEach
    void setUp() {
        Application stubApp = mock(Application.class);
        FileHandle saveFile = new FileHandle(new File(saveFolder, "leaderboard"));
        when(stubApp.getPreferences(anyString())).thenAnswer(call -> new HeadlessPreferences(saveFile));
        doAnswer(call -> {
            call.getArgument(0, Runnable.class).run();
            return null;
        }).when(stubApp).postRunnable(any());

        stubNet = mock(Net.class);
        Gdx.app = stubApp;
        Gdx.net = stubNet;
    }

    @AfterEach
    void tearDown() {
        Gdx.app = null;
        Gdx.net = null;
    }

    private void serverReplies(int status, String body) {
        HttpResponse response = mock(HttpResponse.class);
        when(response.getStatus()).thenReturn(new HttpStatus(status));
        when(response.getResultAsString()).thenReturn(body);
        doAnswer(call -> {
            call.getArgument(1, HttpResponseListener.class).handleHttpResponse(response);
            return null;
        }).when(stubNet).sendHttpRequest(any(), any());
    }

    private void serverIsOffline() {
        doAnswer(call -> {
            call.getArgument(1, HttpResponseListener.class).failed(new RuntimeException("offline"));
            return null;
        }).when(stubNet).sendHttpRequest(any(), any());
    }

    private void show(Array<Leaderboard.Entry> entries, boolean online) {
        shown = entries;
        shownOnline = online;
    }

    private void assertEntry(Leaderboard.Entry entry, String name, int score) {
        assertEquals(name, entry.name);
        assertEquals(score, entry.score);
    }

    @Test
    void scoresAreSavedHighestFirst() {
        Leaderboard.addScore("Low", 100);
        Leaderboard.addScore("High", 300);
        Leaderboard.addScore("Middle", 200);

        Array<Leaderboard.Entry> saved = Leaderboard.load();
        assertEquals(3, saved.size);
        assertEntry(saved.get(0), "High", 300);
        assertEntry(saved.get(1), "Middle", 200);
        assertEntry(saved.get(2), "Low", 100);
    }

    @Test
    void onlyTopTenScoresAreKept() {
        for (int score = 1; score <= 12; score++) {
            Leaderboard.addScore("Player", score);
        }

        Array<Leaderboard.Entry> saved = Leaderboard.load();
        assertEquals(10, saved.size);
        assertEquals(12, saved.first().score);
        assertEquals(3, saved.peek().score);
    }

    @Test
    void missingNameBecomesNewPlayer() {
        Leaderboard.addScore(null, 20);
        Leaderboard.addScore("   ", 10);

        Array<Leaderboard.Entry> saved = Leaderboard.load();
        assertEntry(saved.get(0), "new_player", 20);
        assertEntry(saved.get(1), "new_player", 10);
    }

    @Test
    void onlineScoresAreShown() {
        serverReplies(200, """
            [{"document": {"fields": {"name": {"stringValue": "Ada"}, "score": {"integerValue": "500"}}}},
             {"readTime": "2026-12-28T10:00:00Z"}]""");

        Leaderboard.fetchTop(this::show);

        assertTrue(shownOnline);
        assertEquals(1, shown.size);
        assertEntry(shown.first(), "Ada", 500);
    }

    @Test
    void savedScoresAreShownWhenOffline() {
        Leaderboard.addScore("Local", 50);
        serverIsOffline();

        Leaderboard.fetchTop(this::show);

        assertFalse(shownOnline);
        assertEquals(1, shown.size);
        assertEntry(shown.first(), "Local", 50);
    }

    @Test
    void savedScoresAreShownWhenServerFails() {
        Leaderboard.addScore("Local", 50);
        serverReplies(500, "server error");

        Leaderboard.fetchTop(this::show);

        assertFalse(shownOnline);
        assertEquals(1, shown.size);
        assertEntry(shown.first(), "Local", 50);
    }

    @Test
    void submittedScoreIsSentWithShortenedName() {
        serverReplies(200, "[]");

        Leaderboard.submitAndFetch("ANameLongerThanSixteen", 250, this::show);

        ArgumentCaptor<HttpRequest> requests = ArgumentCaptor.forClass(HttpRequest.class);
        verify(stubNet, times(2)).sendHttpRequest(requests.capture(), any());
        String sent = requests.getAllValues().get(0).getContent();
        assertTrue(sent.contains("\"ANameLongerThanS\""));
        assertTrue(sent.contains("\"250\""));
        assertTrue(shownOnline);
    }

    @Test
    void submittedScoreIsKeptWhenOffline() {
        serverIsOffline();

        Leaderboard.submitAndFetch("Mert", 250, this::show);

        assertFalse(shownOnline);
        assertEquals(1, shown.size);
        assertEntry(shown.first(), "Mert", 250);
    }
}
