import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BoardGameTest {
    private static final String line =
        "1;Catan;1995;3;4;90;10;50000;7,2;100;2,3;60000;Trading,Dice Rolling;Strategy,Family";

    @Test
    void testOfWithNullArgumentThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(null));
    }

    @Test
    void testOfWithBlankArgumentThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> BoardGame.of(" "));
    }

    @Test
    void testOfWithNotEnoughFieldsThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->BoardGame.of(
            "1;Catan;1995;3;4;90;10;50000;7,2;100;2,3;60000;Trading,Dice Rolling"));
    }

    @Test
    void testOfWithMoreFieldsThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->BoardGame.of(
            "1;Catan;1995;3;4;90;10;50000;7,2;100;2,3;60000;Trading,Dice Rolling;Strategy;Family"));
    }

    @Test
    void testOfWithNegativeArgumentThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->BoardGame.of(
            "-1;Catan;1995;3;4;90;10;50000;7,2;100;2,3;60000;Trading,Dice Rolling;Strategy,Family"));
    }

    @Test
    void testOfWithInfiniteArgumentThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->BoardGame.of(
            "1;Catan;1995;3;4;90;10;50000;Infinity;100;2,3;60000;Trading,Dice Rolling;Strategy,Family"));
    }


    @Test
    void testOfWithValidArgument() {
        BoardGame game = BoardGame.of(line);

        assertEquals(1, game.id());
        assertEquals("Catan", game.name());
        assertEquals(1995, game.yearPublished());
        assertEquals(3, game.minPlayers());
        assertEquals(4, game.maxPlayers());
        assertEquals(90, game.playTime());
        assertEquals(10, game.minAge());
        assertEquals(50000, game.usersRated());
        assertEquals(7.2, game.ratingAverage());
        assertEquals(100, game.bggRank());
        assertEquals(2.3, game.complexityAverage());
        assertEquals(60000, game.ownedUsers());
        assertEquals(2, game.mechanics().size());
        assertEquals(2, game.domains().size());
    }
}
