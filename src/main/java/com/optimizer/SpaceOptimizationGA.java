package com.optimizer;

// All necessary imports are included
import io.jenetics.*;
import io.jenetics.engine.Engine;
import io.jenetics.engine.EvolutionResult;
import io.jenetics.util.Factory;

import javax.swing.*;
import java.awt.geom.Area;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

public class SpaceOptimizationGA {

    // =========================================================================
    // MODIFIED GA PARAMETERS FOR BETTER PERFORMANCE
    // =========================================================================
    private static final int POPULATION_SIZE = 1000;
    // Generations can be high, but let's keep it reasonable for timely results.
    private static final int GENERATIONS = 10000;
    private static final double CROSSOVER_RATE = 0.8;
    // Increased mutation rate to prevent getting stuck (premature convergence).
    private static final double MUTATION_RATE = 0.001;
    // Reduced tournament size to preserve genetic diversity.
    private static final int TOURNAMENT_SIZE = 25;
    // =========================================================================

    // Chromosome length is set to the total number of items available (10+20+5+10 = 45)
    private static final int MAX_ITEMS_PER_CHROMOSOME = 45;
    private static final int GENES_PER_ITEM = 4; // type, x, y, enabled
    // IMPORTANT: Replace this with your actual OpenAI API key to get live responses
    private static final String OPENAI_API_KEY = "";

    // --- PROBLEM DEFINITION CONSTANTS ---
    private static final double TOTAL_WIDTH = 70;
    private static final double TOTAL_HEIGHT = 50;

    private static final List<Bin> BINS = List.of(
            new Bin("Left Bin", 0, 0, 20, 50),
            new Bin("Top-Right Bin", 20, 0, 30, 30),
            new Bin("Bottom-Right Bin", 20, 30, 30, 20),
            new Bin("Right Bin", 50, 0, 20, 50)
    );
    private static final double TOTAL_BIN_AREA = BINS.stream().mapToDouble(Bin::getArea).sum();

    private static final List<Item> INVENTORY = List.of(
            new Item("A", Item.ShapeType.RECTANGLE, 100, 5, 10),
            new Item("B", Item.ShapeType.SQUARE, 150, 10, 10),
            new Item("C", Item.ShapeType.CIRCLE, 70, 10, 10),
            new Item("D", Item.ShapeType.TRIANGLE, 300, 10, 10)
    );

    // Finite quantity constraints for each item type
    private static final Map<String, Integer> ITEM_QUANTITIES = Map.of(
            "A", 10, "B", 20, "C", 5, "D", 10
    );

    private static final Random random = new Random();

    /**
     * DECODING FUNCTION: Converts a chromosome of doubles into a list of PlacedItem objects.
     */
    private static List<PlacedItem> decodeChromosome(final Genotype<DoubleGene> gt) {
        List<PlacedItem> solution = new ArrayList<>();
        DoubleChromosome chromosome = gt.chromosome().as(DoubleChromosome.class);

        for (int i = 0; i < chromosome.length(); i += GENES_PER_ITEM) {
            if (chromosome.get(i + 3).doubleValue() >= 0.5) {
                double typeGene = chromosome.get(i).doubleValue();
                int itemIndex = Math.min((int) (typeGene * INVENTORY.size()), INVENTORY.size() - 1);
                Item item = INVENTORY.get(itemIndex);

                double xGene = chromosome.get(i + 1).doubleValue();
                double yGene = chromosome.get(i + 2).doubleValue();
                double x = xGene * (TOTAL_WIDTH - item.width());
                double y = yGene * (TOTAL_HEIGHT - item.height());

                solution.add(new PlacedItem(item, x, y, true));
            }
        }
        return solution;
    }

    /**
     * FITNESS FUNCTION: Calculates the score of a given solution (chromosome).
     */
    private static double calculateFitness(final Genotype<DoubleGene> gt) {
        List<PlacedItem> enabledItems = decodeChromosome(gt);

        double totalValue = 0;
        double totalUsedArea = 0;
        double overlapPenalty = 0;
        double boundaryPenalty = 0;
        double quantityPenalty = 0;

        Map<String, Long> itemCounts = enabledItems.stream()
                .collect(Collectors.groupingBy(pItem -> pItem.getItem().name(), Collectors.counting()));
        for (Map.Entry<String, Long> entry : itemCounts.entrySet()) {
            if (entry.getValue() > ITEM_QUANTITIES.getOrDefault(entry.getKey(), 0)) {
                quantityPenalty += (entry.getValue() - ITEM_QUANTITIES.get(entry.getKey())) * 5000;
            }
        }

        List<Area> itemAreas = new ArrayList<>();
        for (PlacedItem pItem : enabledItems) {
            totalValue += pItem.getItem().price();
            totalUsedArea += pItem.getItem().getArea();

            if (BINS.stream().noneMatch(bin -> bin.contains(pItem))) {
                boundaryPenalty += 10000;
            }
            itemAreas.add(pItem.getItem().getGeometricArea(pItem.getX(), pItem.getY()));
        }

        for (int i = 0; i < itemAreas.size(); i++) {
            for (int j = i + 1; j < itemAreas.size(); j++) {
                Area area1 = (Area) itemAreas.get(i).clone();
                area1.intersect(itemAreas.get(j));
                if (!area1.isEmpty()) {
                    // Re-instated stronger penalty for overlaps
                    overlapPenalty += 20000;
                }
            }
        }

        double wastedSpace = TOTAL_BIN_AREA - totalUsedArea;
        double wastedSpacePenalty = Math.max(0, wastedSpace * 0.5);

        return totalValue - overlapPenalty - boundaryPenalty - wastedSpacePenalty - quantityPenalty;
    }

    public static void main(String[] args) {
        Factory<Genotype<DoubleGene>> gtf = Genotype.of(
                DoubleChromosome.of(0.0, 1.0, MAX_ITEMS_PER_CHROMOSOME * GENES_PER_ITEM)
        );

        Engine<DoubleGene, Double> engine = Engine
                .builder(SpaceOptimizationGA::calculateFitness, gtf)
                .populationSize(POPULATION_SIZE)
                .selector(new TournamentSelector<>(TOURNAMENT_SIZE))
                .alterers(new UniformCrossover<>(CROSSOVER_RATE), new SwapMutator<>(MUTATION_RATE))
                .build();

        final List<Double> bestFitnessHistory = new ArrayList<>();
        final List<Double> avgFitnessHistory = new ArrayList<>();

        final Phenotype<DoubleGene, Double> bestResult = engine.stream()
                .limit(GENERATIONS)
                .peek(result -> {
                    bestFitnessHistory.add(result.bestFitness());
                    double avgFitness = result.population().stream()
                            .mapToDouble(Phenotype::fitness).average().orElse(0.0);
                    avgFitnessHistory.add(avgFitness);

                    if (result.generation() % 100 == 0) { // Print every 100 generations
                        List<PlacedItem> bestSolutionItems = decodeChromosome(result.bestPhenotype().genotype());
                        double bestValue = bestSolutionItems.stream().mapToDouble(p -> p.getItem().price()).sum();
                        double usedSpace = bestSolutionItems.stream().mapToDouble(p -> p.getItem().getArea()).sum();
                        System.out.printf(
                                "Gen: %d | Best Fitness: %.2f | Avg Fitness: %.2f | Total Value: %.2f | Used Space: %.2f%n",
                                result.generation(), result.bestFitness(), avgFitness, bestValue, usedSpace
                        );
                    }
                })
                .collect(EvolutionResult.toBestPhenotype());

        // --- FINAL OUTPUT ---
        System.out.println("\n--- Genetic Algorithm Finished ---");
        List<PlacedItem> bestArrangement = decodeChromosome(bestResult.genotype());
        double finalValue = bestArrangement.stream().mapToDouble(p -> p.getItem().price()).sum();
        double finalUsedSpace = bestArrangement.stream().mapToDouble(p -> p.getItem().getArea()).sum();
        Map<String, Long> finalCounts = bestArrangement.stream()
                .collect(Collectors.groupingBy(p -> p.getItem().name(), Collectors.counting()));

        System.out.println("Final Item Counts: " + finalCounts);
        System.out.printf("Total Space Used: %.2f / %.2f%n", finalUsedSpace, TOTAL_BIN_AREA);
        System.out.printf("Total Value: %.2f%n", finalValue);
        System.out.printf("Final Fitness Score: %.2f%n", bestResult.fitness());

        // --- AI AGENT ANALYSIS (RE-INTEGRATED) ---
        System.out.println("\n\n+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+");
        System.out.println("🤖 AI AGENT ANALYSIS OF THE FINAL PLAN 🤖");
        System.out.println("+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+");

        PlanExecutionAgent agent = new PlanExecutionAgent(OPENAI_API_KEY);
        String executionPlan = agent.generateExecutionPlan(bestArrangement, BINS);
        System.out.println(executionPlan);
        System.out.println("\n--- Contacting AI Agent for Confirmation... ---");
        String agentResponse = agent.getAgentExecutionResponse(executionPlan);
        System.out.println(agentResponse);

        // --- VISUALIZATION ---
        SwingUtilities.invokeLater(() -> {
            JFrame arrangementFrame = new JFrame("2D Space Optimization - Final Arrangement");
            arrangementFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            arrangementFrame.add(new VisualizationPanel(bestArrangement, BINS, (int)TOTAL_WIDTH, (int)TOTAL_HEIGHT));
            arrangementFrame.setSize(800, 640);
            arrangementFrame.setLocationRelativeTo(null);
            arrangementFrame.setVisible(true);

            JFrame chartFrame = new JFrame("Fitness Over Generations");
            chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            chartFrame.add(new FitnessChartPanel(bestFitnessHistory, avgFitnessHistory));
            chartFrame.setSize(800, 600);
            chartFrame.setLocation(arrangementFrame.getX() + arrangementFrame.getWidth() + 10, arrangementFrame.getY());
            chartFrame.setVisible(true);
        });
    }
}