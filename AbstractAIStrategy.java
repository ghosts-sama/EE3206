package uno.ai;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import uno.config.RuleSet;
import uno.engine.RuleValidator;
import uno.model.card.Card;
import uno.model.card.Color;
import uno.model.card.DrawTwoCard;
import uno.model.card.NumberCard;
import uno.model.card.WildCard;
import uno.model.card.WildDrawFourCard;
import uno.model.game.GameState;
import uno.model.game.Move;
import uno.model.player.Hand;
import uno.model.player.Player;

public abstract class AbstractAIStrategy implements AIStrategy {

    protected final RuleValidator validator = new RuleValidator();

    @Override
    public final Move decideMove(GameState state, Hand hand, RuleSet ruleSet) {
        List<Card> playable = playableCards(state, hand, ruleSet);
        if (playable.isEmpty()) {
            return Move.drawCard();
        }
        Card chosen = selectCard(playable, state, hand, ruleSet);
        return buildMove(chosen, hand);
    }

    protected abstract Card selectCard(List<Card> playable, GameState state, Hand hand, RuleSet ruleSet);

    protected List<Card> playableCards(GameState state, Hand hand, RuleSet ruleSet) {
        List<Card> result = new ArrayList<>();
        for (Card card : hand.getCards()) {
            if (validator.canPlay(card, state, ruleSet)) {
                result.add(card);
            }
        }
        return result;
    }

    protected Move buildMove(Card card, Hand hand) {
        boolean callUno = hand.size() == 2;
        if (card.isWild()) {
            return Move.playCard(card, pickColor(hand, card), callUno);
        }
        return Move.playCard(card, callUno);
    }

    protected Color pickColor(Hand hand, Card excluding) {
        Map<Color, Integer> counts = new EnumMap<>(Color.class);
        for (Card card : hand.getCards()) {
            if (card == excluding || card.isWild()) {
                continue;
            }
            counts.merge(card.getColor(), 1, Integer::sum);
        }
        Color best = Color.RED;
        int bestCount = -1;
        for (Color color : new Color[] {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE}) {
            int count = counts.getOrDefault(color, 0);
            if (count > bestCount) {
                best = color;
                bestCount = count;
            }
        }
        return best;
    }

    protected static int strength(Card card) {
        if (card instanceof WildDrawFourCard) {
            return 100;
        }
        if (card instanceof WildCard) {
            return 80;
        }
        if (card instanceof DrawTwoCard) {
            return 60;
        }
        if (card instanceof NumberCard numberCard) {
            return numberCard.getNumber();
        }
        return 40;
    }
}
