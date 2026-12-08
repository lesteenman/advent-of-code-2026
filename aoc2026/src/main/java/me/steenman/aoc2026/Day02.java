package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class Day02 {

    private static final String ROUTE = "roygbv";
    private static final String OPTIMIZER = "rvbgyo";

    static void main() {
        log.info("result: {}", new Day02().performMaximizedProgram("ryoogvrrgrygvryorrvvyvrogrovvvvvooooggyoorvyrygvyyooggrroororyrorrryooyyvvrovgvyogyvvrvoyorvvrygoryorogoyoyvoogrrrrgyrrorogrovorvoorvoooyggoyrrorovgorgvyyrooyrovyvgggyyooggorrrooorryvyyororrryovrooyrorvooogvyvorygvryyyrrygyrvorogrogorooogvyvyoryvvvryyrvoovvoyrrgrryyyoorrooyoryovoogryvoyrrorgyvoyvoogovoyvroooyyrooyyrrooooryyyvoyryorrgrrrryrrroorgrorryyrovorvgroogogovvovoyogyoyvyvrovgyyovyoogorovovorrogyorrogrvryrvogvyyrgvgrrvgvggoyryrovyroovrroyorgooovroyvgggrrvvvrggorvygogovygrrgogroyygooooyvvggyovorgyovrryrgrrroooyrggovroroorrooyrororrvgogoogyrgoovyrorogroovovoogorgyyyrvooyrgrogooyrvgrvyvrvorogoroogyrroyvrovyoyvyoryorvooorgorvgroryoorvgogyvogrovvovoyovooyoovroyyorrorrrrororvrorrrvoooooyyrrrrvrvrrgrvroovgvrovgooyvoororoovgrvyrgrgryyyvvvrovyoooogroooyvoorrygryrvrrvgvvvryrgorgrooogoyoyoovvyrogygyrvrvrygorogroovovorvyoovgrvgogovryvoogoyogovvrogorroorvyrrvggggogyvvyvvoorrorrvooovyvogggggyyroorgoovrvrvorrryvoooyrrgorovyrvgyyooyrooyrvgvyyyrorvvoryroryrgooooororyyroooyoryryrroyoryyg"));
    }

    public int performMaximizedProgram(String originalProgram) {
        StringBuilder maximizedProgram = new StringBuilder();

        Map<Character, Integer> charCounts = new HashMap<>();
        originalProgram.chars().forEach(c -> charCounts.put((char) c, charCounts.getOrDefault((char) c, 0) + 1));

        for (int c = 0; c < OPTIMIZER.length(); c++) {
            char command = OPTIMIZER.charAt(c);
            int count = charCounts.getOrDefault(command, 0);
            for (int i = 0; i < count; i++) {
                maximizedProgram.append(command);
            }
        }

        return performUnmodifiedProgram(maximizedProgram.toString());
    }

    public int performUnmodifiedProgram(String program) {
        int distance = 0;

        for (int c = 0; c < program.length(); c++) {
            char command = program.charAt(c);
            do {
                distance += 1;
            } while (command != charAt(distance));
        }

        return distance;
    }

    private char charAt(int index) {
        return ROUTE.charAt(index % ROUTE.length());
    }
}
