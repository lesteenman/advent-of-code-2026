package me.steenman.aoc2026.algo.dijkstra;

import java.util.*;
import java.util.function.Function;

public class Dijkstra {

    private Dijkstra() {
        // Private constructor to prevent instantiation
    }

    public static <T> Map<T, Long> determineCosts(
            List<Candidate<T>> origins,
            Function<Candidate<T>, List<Candidate<T>>> nextCandidateFunction
    ) {
        final Map<T, Long> costs = new HashMap<>();
        final Queue<Candidate<T>> candidateQueue = new PriorityQueue<>(Comparator.comparingLong(Candidate::cost));
        candidateQueue.addAll(origins);

        while (!candidateQueue.isEmpty()) {
            Candidate<T> candidate = candidateQueue.poll();
            if (costs.containsKey(candidate.node())) {
                continue;
            }

            costs.put(candidate.node(), candidate.cost());
            candidateQueue.addAll(nextCandidateFunction.apply(candidate));
        }

        return costs;
    }
}
