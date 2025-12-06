package blackjack;

import javafx.collections.ListChangeListener;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.util.HashMap;
import java.util.Map;

public class PlayerView {

    private final Player player;
    private final Group handGroup = new Group();
    private final Scene scene;
    private final BlackJack game;

    private final Map<Card, Group> cardNodes = new HashMap<>();

    private final Text nameText = new Text();
    private final Text moneyText = new Text();
    private final Text bustX = new Text("X");
    private final Text standText = new Text("STAND");

    // Dealer hole-card flags (view-only)
    private final boolean isDealer;
    private boolean hideFirstCard;
    private boolean firstCardRevealed = false;

    public PlayerView(Player player, Scene scene, BlackJack game) {
        this.game = game;
        this.player = player;
        this.scene = scene;

        this.isDealer = (player instanceof PlayerAI) && ((PlayerAI) player).isDealer();
        this.hideFirstCard = isDealer;

        // --- Name text ---
        nameText.setText(player.getName());
        nameText.setFill(Color.BLACK);
        nameText.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        nameText.setTranslateY(-10);

        // --- Money text ---
        moneyText.setText("Bet $" + player.getBet() + "/$" + player.getMoney());
        moneyText.setFill(Color.BLACK);
        moneyText.setStyle("-fx-font-size: 14px;");
        moneyText.setTranslateY(10);

        // --- Bust X ---
        bustX.setFill(Color.RED);
        bustX.setStyle("-fx-font-size: 80px; -fx-font-weight: bold;");
        bustX.setVisible(false);

        // --- STAND icon (non-dealer players) ---
        standText.setFill(Color.DARKGREEN);
        standText.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        // squish horizontally to feel like an icon
        standText.setScaleX(0.6);
        standText.setScaleY(0.9);
        standText.setVisible(false);
        standText.setManaged(false);
        // position to the right of the name/money area
        standText.setTranslateX(100);
        standText.setTranslateY(0);

        hideInfo();

        handGroup.getChildren().addAll(nameText, moneyText, bustX, standText);

        // Listen for future hand changes
        player.getHand().addListener((ListChangeListener<Card>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Card c : change.getAddedSubList()) {
                        addCardNodeFor(c);
                    }
                }
                if (change.wasRemoved()) {
                    for (Card c : change.getRemoved()) {
                        Group node = cardNodes.remove(c);
                        if (node != null) {
                            handGroup.getChildren().remove(node);
                        }
                    }
                }
            }
            relayoutCards();
        });

        // Handle any cards that were already in the hand (e.g. loaded game)
        for (Card c : player.getHand()) {
            addCardNodeFor(c);
        }
        relayoutCards();
    }

    public Group getHandGroup() {
        return handGroup;
    }

    public Player getPlayer() {
        return player;
    }

    // Called each "Next Turn" click to refresh name money + highlight + stand icon
    public void updateNameAndMoney() {
        nameText.setText(player.getName());
        moneyText.setText("Bet $" + player.getBet() + "/$" + player.getMoney());

        if (game.getTurn() == player.getTurnID()) {
            nameText.setFill(Color.YELLOW);
        } else {
            nameText.setFill(Color.BLACK);
        }

        updateStandIcon();
    }

    private void updateStandIcon() {
        // gameState == 1 -> standing
        if (player.getGameState() == 1) {
            standText.setVisible(true);
            standText.setManaged(true);
        } else {
            standText.setVisible(false);
            standText.setManaged(false);
        }
    }

    public void updateBustOverlay() {
        bustX.setVisible(player.getGameState() == 3);
        bustX.toFront();
    }

    private void addCardNodeFor(Card card) {
        Group cardNode;

        // For dealer: first card starts hidden (hole card)
        if (hideFirstCard && !firstCardRevealed && cardNodes.isEmpty()) {
            cardNode = createHiddenCardNode(scene);
        } else {
            cardNode = createCardNode(card, scene);
        }

        cardNodes.put(card, cardNode);
        handGroup.getChildren().add(cardNode);
        relayoutCards();
    }

    private void relayoutCards() {
        double overlap = 25;
        int index = 0;

        for (javafx.scene.Node node : handGroup.getChildren()) {
            if (node instanceof Group) { // card nodes only
                node.setTranslateX(index * overlap);
                node.setTranslateY(20);
                index++;
            }
        }

        if (index > 0) {
            bustX.toFront();
            bustX.setTranslateX((index - 1) * overlap / 2.0 - 20);
            bustX.setTranslateY(50);
        }
    }

    public void showInfo() {
        nameText.setVisible(true);
        nameText.setManaged(true);

        if (!isDealer) {
            moneyText.setVisible(true);
            moneyText.setManaged(true);
            updateStandIcon();
        } else {
            moneyText.setVisible(false);
            moneyText.setManaged(false);
            standText.setVisible(false);
            standText.setManaged(false);
        }
    }

    public void hideInfo() {
        nameText.setVisible(false);
        nameText.setManaged(false);
        moneyText.setVisible(false);
        moneyText.setManaged(false);
        standText.setVisible(false);
        standText.setManaged(false);
    }

    // Normal face-up card
    private Group createCardNode(Card card, Scene scene) {
        double cardWidthPercent = 0.08;
        double cardAspectRatio = 3.5 / 2.5;

        Rectangle rect = new Rectangle();
        rect.setFill(Color.WHITE);
        rect.setStroke(Color.BLACK);
        rect.setStrokeWidth(2);
        rect.setArcWidth(20);
        rect.setArcHeight(20);

        rect.widthProperty().bind(scene.widthProperty().multiply(cardWidthPercent));
        rect.heightProperty().bind(rect.widthProperty().multiply(cardAspectRatio));

        String rank = card.rankToString();
        String suitSymbol = getSuitSymbol(card);
        Color suitColor = getSuitColor(card);

        Text rankText = new Text(rank);
        rankText.setFill(suitColor);
        rankText.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Text suitText = new Text(suitSymbol);
        suitText.setFill(suitColor);
        suitText.setStyle("-fx-font-size: 20px;");

        rankText.xProperty().bind(rect.xProperty().add(10));
        rankText.yProperty().bind(rect.yProperty().add(25));

        suitText.xProperty().bind(rect.xProperty().add(10));
        suitText.yProperty().bind(rect.yProperty().add(45));

        return new Group(rect, rankText, suitText);
    }

    // Hidden "back-of-card" node for dealer's first card
    private Group createHiddenCardNode(Scene scene) {
        double cardWidthPercent = 0.08;
        double cardAspectRatio = 3.5 / 2.5;

        Rectangle rect = new Rectangle();
        rect.setFill(Color.DARKBLUE);
        rect.setStroke(Color.BLACK);
        rect.setStrokeWidth(2);
        rect.setArcWidth(20);
        rect.setArcHeight(20);

        rect.widthProperty().bind(scene.widthProperty().multiply(cardWidthPercent));
        rect.heightProperty().bind(rect.widthProperty().multiply(cardAspectRatio));

        Text q = new Text("?");
        q.setFill(Color.WHITE);
        q.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        q.xProperty().bind(rect.xProperty().add(rect.widthProperty().divide(2).subtract(6)));
        q.yProperty().bind(rect.yProperty().add(rect.heightProperty().divide(2)));

        return new Group(rect, q);
    }

    private String getSuitSymbol(Card card) {
        switch (card.suitToString()) {
            case "hearts":   return "\u2665";
            case "diamonds": return "\u2666";
            case "clubs":    return "\u2663";
            case "spades":   return "\u2660";
        }
        return "";
    }

    private Color getSuitColor(Card card) {
        if (card.suitToString().equals("hearts") || card.suitToString().equals("diamonds")) {
            return Color.RED;
        }
        return Color.BLACK;
    }

    // ==== PUBLIC API for dealer hole-card ====

    // Call this from your game logic when the round is over
    public void revealHoleCard() {
        if (!isDealer || firstCardRevealed) return;
        if (player.getHand().isEmpty()) return;

        Card first = player.getHand().get(0);
        Group oldNode = cardNodes.get(first);
        if (oldNode != null) {
            handGroup.getChildren().remove(oldNode);
        }

        Group realNode = createCardNode(first, scene);
        cardNodes.put(first, realNode);
        handGroup.getChildren().add(realNode);

        firstCardRevealed = true;
        hideFirstCard = false;

        relayoutCards();
    }

    public void resetForNewRound() {
        if (isDealer) {
            hideFirstCard = true;
            firstCardRevealed = false;
        }
    }

    public void updateStatus() {
        updateNameAndMoney();
        updateBustOverlay();
        updateStandIcon();
    }
}
