package uno.ai;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import uno.config.RuleSet;
import uno.model.card.*;
import uno.model.game.GameState;
import uno.model.player.Hand;
import uno.model.player.Player;

public class AggressiveStrategy extends AbstractAIStrategy {

    @Override
    protected Card selectCard(List<Card> playable, GameState state, Hand hand, RuleSet ruleSet) {

        int minOpponentCards = getMinOpponentHandSize(state);

        return playable.stream()
                .max(Comparator.comparingInt(card -> evaluateCard(card, hand, minOpponentCards)))
                .orElse(playable.get(0));
    }

    private int evaluateCard(Card card, Hand hand, int minOpponentCards) {
        int score = 0;


        if (card instanceof DrawTwoCard) {
            score += 75;
        } else if (card instanceof SkipCard || card instanceof ReverseCard) {
            score += 65;
        } else if (card instanceof WildDrawFourCard) {
            
            score += (hand.size() <= 4 || minOpponentCards <= 2) ? 120 : 50;
        } else if (card instanceof WildCard) {

            score += (hand.size() <= 3) ? 90 : 30;
        } else if (card instanceof NumberCard num) {

            score += 20 + num.getNumber();
        }


        if (!card.isWild()) {
            int sameColorCount = countColor(hand, card.getColor());
            score += sameColorCount * 15;
        }


        if (hand.size() == 2 && !card.isWild() && !(card instanceof NumberCard)) {
            score += 200;
        }


        if (minOpponentCards <= 2) {
            if (card instanceof WildDrawFourCard || card instanceof DrawTwoCard 
                    || card instanceof SkipCard || card instanceof ReverseCard) {
                score += 100;
            }
        }

        return score;
    }


    @Override
    protected Color pickColor(Hand hand, Card excluding) {
        Map<Color, Integer> counts = new EnumMap<>(Color.class);
        for (Card c : hand.getCards()) {
            if (c == excluding || c.isWild()) {
                continue;
            }
            counts.merge(c.getColor(), 1, Integer::sum);
        }

        Color bestColor = Color.RED;
        int maxCount = -1;
        for (Color color : new Color[]{Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE}) {
            int count = counts.getOrDefault(color, 0);
            if (count > maxCount) {
                maxCount = count;
                bestColor = color;
            }
        }
        return bestColor;
    }

    private int countColor(Hand hand, Color targetColor) {
        int count = 0;
        for (Card c : hand.getCards()) {
            if (!c.isWild() && c.getColor() == targetColor) {
                count++;
            }
        }
        return count;
    }

    private int getMinOpponentHandSize(GameState state) {
        List<Player> players = state.getPlayers();
        int min = Integer.MAX_VALUE;
        if (players == null) {
            return min;
        }
        for (Player player : players) {
            if (player == state.getCurrentPlayer()) {
                continue;
            }
            min = Math.min(min, player.handSize());
        }
        return min;
    }
}
