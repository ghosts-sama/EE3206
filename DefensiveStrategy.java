package uno.ai;

import java.util.Comparator;
import java.util.List;

import uno.config.RuleSet;
import uno.model.card.Card;
import uno.model.card.NumberCard;
import uno.model.game.GameState;
import uno.model.player.Hand;
import uno.model.player.Player;


public class DefensiveStrategy extends AbstractAIStrategy {

    @Override
    protected Card selectCard(List<Card> playable, GameState state, Hand hand, RuleSet ruleSet) {
        boolean opponentAboutToWin = isAnyOpponentCloseToWinning(state, 3);

        return playable.stream()
                .max(Comparator.comparingInt(card -> evaluate(card, hand, opponentAboutToWin)))
                .orElse(playable.get(0));
    }

    private int evaluate(Card card, Hand hand, boolean opponentAboutToWin) {
        int points = officialPoints(card);

        if (opponentAboutToWin) {

            return points * 10;
        }


        if (card.isWild()) {
            return -50;
        }
        long sameColorCount = hand.getCards().stream()
                .filter(c -> !c.isWild() && c.getColor() == card.getColor())
                .count();
        return (int) sameColorCount * 15 + points;
    }

    protected int officialPoints(Card card) {
        if (card.isWild()) return 50; 
        if (card instanceof NumberCard num) return num.getNumber(); 
        return 20; 
    }

    private boolean isAnyOpponentCloseToWinning(GameState state, int threshold) {
        
    List<Player> players = state.getPlayers();
    if (players == null) {
        return false;
    }
    for (Player player : players) {
        if (player == state.getCurrentPlayer()) {
            continue;
        }
        if (player.handSize() <= threshold) {
            return true;
        }
    }
    return false;
    }}
