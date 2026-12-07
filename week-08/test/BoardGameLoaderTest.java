import bg.sofia.uni.fmi.mjt.boardgames.io.BoardGameLoader;
import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardGameLoaderTest {
    private static final String HEADER =
        "ID;Name;Year Published;Min Players;Max Players;Play Time;Min Age;" +
            "Users Rated;Rating Average;BGG Rank;Complexity Average;Owned Users;Mechanics;Domains";

    private static final String GAME_1 =
        "1;Catan;1995;3;4;90;10;50000;7,2;100;2,3;60000;Trading,Dice Rolling;Strategy,Family";

    private static final String GAME_2 =
        "2;Chess;1475;2;2;60;6;100000;8,1;50;3,5;80000;Checkmate;Abstract";

    @Test
    void testLoadWithNullThrowsException() {
        assertThrows(IllegalArgumentException.class, ()-> BoardGameLoader.load(null));
    }

    @Test
    void testLoadWithBlankLinesSkips() throws IOException{
        String data = HEADER + "\n \n" + GAME_1 + "\n" + GAME_2;

        List<BoardGame> games = BoardGameLoader.load(new StringReader(data));

        assertEquals(2, games.size());
        assertEquals("Catan", games.get(0).name());
        assertEquals("Chess", games.get(1).name());
    }

    @Test
    void testLoadWithInvalidRecordsSkips() throws IOException{
        String invalidGame = "2;InvalidGame;1995";
        String data = HEADER + "\n" + GAME_1 + "\n" + GAME_2 + "\n" + invalidGame;

        List<BoardGame> games = BoardGameLoader.load(new StringReader(data));

        assertEquals(2, games.size());
        assertEquals("Catan", games.get(0).name());
        assertEquals("Chess", games.get(1).name());
    }

    @Test
    void testLoadWithEmptyRecords() throws IOException{
        List<BoardGame> games = BoardGameLoader.load(new StringReader(HEADER));

        assertTrue(games.isEmpty());
    }

    @Test
    void testLoadWithValidArgument() throws IOException {
        String data = HEADER + "\n" + GAME_1 + "\n" + GAME_2;

        List<BoardGame> games = BoardGameLoader.load(new StringReader(data));

        assertEquals(2, games.size());
        assertEquals("Catan", games.get(0).name());
        assertEquals("Chess", games.get(1).name());
    }
}
