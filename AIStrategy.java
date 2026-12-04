package uno.ai;

import java.util.List;
import uno.config.RuleSet;
import uno.model.game.GameState;
import uno.model.game.Move;
import uno.model.player.Hand;
import uno.model.player.Player;

public interface AIStrategy {

    Move decideMove(GameState state, Hand hand, RuleSet ruleSet);

    default String getStrategyName() {
        return getClass().getSimpleName();
    }
}
