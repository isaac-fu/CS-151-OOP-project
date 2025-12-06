package menu;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HighScoreManager {
     private static final String highScores= System.getProperty("user.dir") + "/src/main/resources/high_scores.txt";

    public static void updateHighScores(String username, int newScore, GameType gameType) {
        File file = new File(highScores);
        try{
            List<String> lines = Files.readAllLines(file.toPath());
            List<String> updatedLines = new ArrayList<>();

            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    updatedLines.add(line);
                    continue;
                }

            String[] creds = line.split(",");
                if (!creds[0].trim().equals(username)) {
                    updatedLines.add(line);
                    continue;
                }

            List<Integer> scores = new ArrayList<>();

            if (gameType == GameType.SNAKE) {
                    // load existing snake scores
                    for (int i = 1; i <= 5; i++) {
                        scores.add(Integer.parseInt(creds[i].trim()));
                    }
                } else {
                    // load existing blackjack scores
                    for (int i = 6; i <= 10; i++) {
                        scores.add(Integer.parseInt(creds[i].trim()));
                    }
                }
            scores.add(newScore);
            scores.sort(Comparator.reverseOrder());
            scores = scores.subList(0, Math.min(5, scores.size()));

            if (gameType == GameType.SNAKE) {
                    for (int i = 0; i < 5; i++) {
                        creds[1 + i] = String.valueOf(scores.get(i));
                    }
                } else {
                    for (int i = 0; i < 5; i++) {
                        creds[6 + i] = String.valueOf(scores.get(i));
                    }
                }

                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < 11; i++) { // 0..10
                    sb.append(creds[i].trim());
                    sb.append(",");
                }
                updatedLines.add(sb.toString());
            }

            Files.write(file.toPath(), updatedLines);



            }
            catch(Exception ex){
                ex.printStackTrace();
            }
    }
}
