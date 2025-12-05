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
    private BlackJack game;

    private final Map<Card, Group> cardNodes = new HashMap<>();

    private final Text nameText = new Text();
    private final Text moneyText = new Text();
    private final Text bustX = new Text("X");

    public PlayerView(Player player, Scene scene, BlackJack game) {
        this.game = game;
        this.player = player;
        this.scene = scene;

        nameText.setText(player.getName());
        nameText.setFill(Color.BLACK);
        nameText.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        moneyText.setText("$" + player.getMoney());
        moneyText.setFill(Color.BLACK);
        moneyText.setStyle("-fx-font-size: 14px;");

        nameText.setTranslateY(-10);
        moneyText.setTranslateY(10);

        hideInfo();

        bustX.setFill(Color.RED);
        bustX.setStyle("-fx-font-size: 80px; -fx-font-weight: bold;");
        bustX.setVisible(false);

        handGroup.getChildren().addAll(nameText, moneyText, bustX);

        // Listener for future changes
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

    public void updateNameAndMoney() {
        nameText.setText(player.getName());
        moneyText.setText("$" + player.getMoney());
        if (game.getTurn() == player.getTurnID()) {
            // highlight nameText
            nameText.setFill(Color.YELLOW);
        } else {
            nameText.setFill(Color.BLACK);
        }
    }

    public void updateBustOverlay() {
        bustX.setVisible(player.getGameState() == 3);
        bustX.toFront();
    }

    private void addCardNodeFor(Card card) {
        Group cardNode = createCardNode(card, scene);
        cardNodes.put(card, cardNode);
        handGroup.getChildren().add(cardNode);
        relayoutCards();
    }

    private void relayoutCards() {
        double overlap = 25;
        int index = 0;

        for (javafx.scene.Node node : handGroup.getChildren()) {
            if (node instanceof Group) { // only card nodes (name/money/bustX are Text)
                node.setTranslateX(index * overlap);
                node.setTranslateY(20); // a bit below the name/money texts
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
        if (player instanceof PlayerAI) {
            if (((PlayerAI)player).isDealer()) {
                return;
            }
        }
        moneyText.setVisible(true);
        moneyText.setManaged(true);
    }

    public void hideInfo() {
        nameText.setVisible(false);
        nameText.setManaged(false);
        moneyText.setVisible(false);
        moneyText.setManaged(false);
    }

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
}
