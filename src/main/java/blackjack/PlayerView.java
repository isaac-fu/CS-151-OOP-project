package blackjack;

import javafx.collections.ListChangeListener;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.util.HashMap;
import java.util.Map;

public class PlayerView { // conversion from backend logic onto frontend

    private final Player player;
    private final Group handGroup = new Group(); // represents player hand as ui
    private final Scene scene;

    private final double overlapVisible = 0.35; // how much of the card is showing from behind

    private final Map<Card, Rectangle> cardNodes = new HashMap<>();

    public PlayerView(Player player, Scene scene) {
        this.player = player;
        this.scene = scene;

        // updates when cards are removed/added to hand of Player
        player.getHand().addListener((ListChangeListener<Card>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Card c : change.getAddedSubList()) {
                        addCardNodeFor(c);
                    }
                }
                if (change.wasRemoved()) {
                    for (Card c : change.getRemoved()) {
                        Rectangle node = cardNodes.remove(c);
                        if (node != null) {
                            handGroup.getChildren().remove(node);
                        }
                    }
                }
            }
            relayoutCards();
        });
    }

    public Group getHandGroup() {
        return handGroup;
    }

    public Player getPlayer() {
        return player;
    }

    private void addCardNodeFor(Card card) {
        Group cardNode = createCardNode(card, scene);

        int index = handGroup.getChildren().size();
        cardNode.setTranslateX(index * 25);

        handGroup.getChildren().add(cardNode);
    }


    private void relayoutCards() {
        int count = handGroup.getChildren().size();
        for (int i = 0; i < count; i++) {
            Rectangle node = (Rectangle) handGroup.getChildren().get(i);
            node.translateXProperty().unbind();
            node.translateXProperty().bind(
                    node.widthProperty()
                            .multiply(overlapVisible)
                            .multiply(i)
            );
            node.setTranslateY(0);
        }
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

        // positioning text relative to card
        rankText.xProperty().bind(rect.xProperty().add(10));
        rankText.yProperty().bind(rect.yProperty().add(25));

        suitText.xProperty().bind(rect.xProperty().add(10));
        suitText.yProperty().bind(rect.yProperty().add(45));

        Group cardNode = new Group(rect, rankText, suitText);
        return cardNode;
    }

    private String getSuitSymbol(Card card) {
        switch (card.suitToString()) {
            case "hearts":
                return "\u2665";
            case "diamonds":
                return "\u2666";
            case "clubs":
                return "\u2663";
            case "spades":
                return "\u2660";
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
