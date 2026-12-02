package games.saboteur;

import core.Game;
import core.components.Deck;
import games.GameType;
import games.saboteur.components.SaboteurCard;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class SaboteurDealTest {

    /** Every card in deal order (each hand, then the draw pile) of a fresh one-round game. */
    private static List<String> deal(long seed) {
        SaboteurGameParameters params = new SaboteurGameParameters();
        params.setParameterValue("singleRoundEpisode", true);
        params.setRandomSeed(seed);
        Game game = new Game(GameType.Saboteur, new SaboteurForwardModel(), new SaboteurGameState(params, 3));
        SaboteurGameState state = (SaboteurGameState) game.getGameState();
        List<String> cards = new ArrayList<>();
        for (Deck<SaboteurCard> hand : state.getPlayerDecks()) {
            for (SaboteurCard c : hand.getComponents()) cards.add(c.toString());
        }
        for (SaboteurCard c : state.getDrawDeck().getComponents()) cards.add(c.toString());
        return cards;
    }

    @Test
    public void aSeedDealsTheSameCardsWhateverRanBefore() {
        List<String> first = deal(100000L);
        List<Object> keep = new ArrayList<>();
        for (int round = 0; round < 5; round++) {
            // Objects hashed by identity get new hash codes each time; a deck built by walking a
            // HashMap keyed on them came out in a different order, so the same seed dealt other cards.
            for (int i = 0; i < 997; i++) {
                Object o = new Object();
                o.hashCode();
                keep.add(o);
            }
            assertEquals("seed 100000, game " + (round + 2), first, deal(100000L));
        }
    }

    @Test
    public void differentSeedsDealDifferentCards() {
        assertNotEquals(deal(100000L), deal(100001L));
    }
}
