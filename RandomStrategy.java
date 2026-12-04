package uno.ai;

import java.util.List;
import java.util.Random;

import uno.config.RuleSet;
import uno.model.card.Card;
import uno.model.game.GameState;
import uno.model.player.Hand;
import uno.model.player.Player;
import uno.model.card.Color;

public class RandomStrategy extends AbstractAIStrategy {

    private static final Color[] Colors = {
        Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE
    };
    
    private final Random random;

    public RandomStrategy() {
        this(new Random());
    }

    public RandomStrategy(Random random) {
        this.random = (random == null) ? new Random() : random;
    }

    @Override
    protected Card selectCard(List<Card> playable, GameState state, Hand hand, RuleSet ruleSet) {
        return playable.get(random.nextInt(playable.size()));
    }
    
    @Override
    protected Color pickColor(Hand hand, Card excluding) {
        int color = random.nextInt(4);
        return Colors[color];
    }
}
