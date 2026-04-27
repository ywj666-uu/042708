package com.logistics.warehouse.algorithm;

import com.logistics.warehouse.entity.Location;
import com.logistics.warehouse.entity.Product;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class GeneticAlgorithmOptimizer {

    private static final int POPULATION_SIZE = 50;
    private static final int MAX_GENERATIONS = 100;
    private static final double CROSSOVER_RATE = 0.8;
    private static final double MUTATION_RATE = 0.1;
    private static final int TOURNAMENT_SIZE = 5;

    public OptimizationResult optimize(List<Product> products, List<Location> availableLocations, OptimizationConstraints constraints) {
        if (products.isEmpty() || availableLocations.isEmpty()) {
            return new OptimizationResult(Collections.emptyList(), 0.0);
        }

        log.info("开始遗传算法货位优化，商品数量: {}, 可用货位数量: {}", products.size(), availableLocations.size());

        List<Chromosome> population = initializePopulation(products, availableLocations);
        Chromosome bestSolution = null;
        double bestFitness = 0.0;

        for (int generation = 0; generation < MAX_GENERATIONS; generation++) {
            evaluatePopulation(population, availableLocations, constraints);
            
            Chromosome currentBest = getBestChromosome(population);
            if (currentBest.fitness > bestFitness) {
                bestFitness = currentBest.fitness;
                bestSolution = currentBest;
                log.debug("第{}代找到更优解，适应度: {}", generation, bestFitness);
            }

            if (generation < MAX_GENERATIONS - 1) {
                population = evolve(population, availableLocations);
            }
        }

        List<Allocation> allocations = decodeChromosome(bestSolution, products, availableLocations);
        log.info("遗传算法优化完成，最优适应度: {}", bestFitness);

        return new OptimizationResult(allocations, bestFitness);
    }

    private List<Chromosome> initializePopulation(List<Product> products, List<Location> locations) {
        List<Chromosome> population = new ArrayList<>();
        for (int i = 0; i < POPULATION_SIZE; i++) {
            int[] genes = new int[products.size()];
            Set<Integer> usedLocations = new HashSet<>();
            
            for (int j = 0; j < products.size(); j++) {
                int locationIndex;
                do {
                    locationIndex = (int) (Math.random() * locations.size());
                } while (usedLocations.contains(locationIndex) && usedLocations.size() < locations.size());
                
                genes[j] = locationIndex;
                if (usedLocations.size() < locations.size()) {
                    usedLocations.add(locationIndex);
                }
            }
            
            population.add(new Chromosome(genes));
        }
        return population;
    }

    private void evaluatePopulation(List<Chromosome> population, List<Location> locations, OptimizationConstraints constraints) {
        for (Chromosome chromosome : population) {
            chromosome.fitness = calculateFitness(chromosome, locations, constraints);
        }
    }

    private double calculateFitness(Chromosome chromosome, List<Location> locations, OptimizationConstraints constraints) {
        double distanceScore = 0.0;
        double capacityScore = 0.0;
        double categoryScore = 0.0;
        double priorityScore = 0.0;

        Map<Integer, Integer> locationUsage = new HashMap<>();
        for (int gene : chromosome.genes) {
            locationUsage.put(gene, locationUsage.getOrDefault(gene, 0) + 1);
        }

        for (int i = 0; i < chromosome.genes.length; i++) {
            int locationIndex = chromosome.genes[i];
            if (locationIndex < locations.size()) {
                Location location = locations.get(locationIndex);
                
                distanceScore += 1.0 / (location.getAccessibility() + 1.0);
                
                if (locationUsage.get(locationIndex) <= 1) {
                    capacityScore += 1.0;
                }
                
                priorityScore += location.getPriority() != null ? location.getPriority() : 0.5;
            }
        }

        double totalFitness = (distanceScore * 0.4) + (capacityScore * 0.3) + (priorityScore * 0.3);
        
        return totalFitness;
    }

    private Chromosome getBestChromosome(List<Chromosome> population) {
        return population.stream()
                .max(Comparator.comparingDouble(c -> c.fitness))
                .orElse(population.get(0));
    }

    private List<Chromosome> evolve(List<Chromosome> population, List<Location> locations) {
        List<Chromosome> newPopulation = new ArrayList<>();
        
        while (newPopulation.size() < population.size()) {
            Chromosome parent1 = tournamentSelection(population);
            Chromosome parent2 = tournamentSelection(population);
            
            Chromosome offspring1, offspring2;
            if (Math.random() < CROSSOVER_RATE) {
                Chromosome[] offspring = crossover(parent1, parent2);
                offspring1 = offspring[0];
                offspring2 = offspring[1];
            } else {
                offspring1 = new Chromosome(parent1.genes.clone());
                offspring2 = new Chromosome(parent2.genes.clone());
            }
            
            if (Math.random() < MUTATION_RATE) {
                mutate(offspring1, locations.size());
            }
            if (Math.random() < MUTATION_RATE) {
                mutate(offspring2, locations.size());
            }
            
            newPopulation.add(offspring1);
            if (newPopulation.size() < population.size()) {
                newPopulation.add(offspring2);
            }
        }
        
        return newPopulation;
    }

    private Chromosome tournamentSelection(List<Chromosome> population) {
        List<Chromosome> tournament = new ArrayList<>();
        for (int i = 0; i < TOURNAMENT_SIZE; i++) {
            int index = (int) (Math.random() * population.size());
            tournament.add(population.get(index));
        }
        return getBestChromosome(tournament);
    }

    private Chromosome[] crossover(Chromosome parent1, Chromosome parent2) {
        int[] genes1 = parent1.genes.clone();
        int[] genes2 = parent2.genes.clone();
        
        if (genes1.length > 1) {
            int crossoverPoint = (int) (Math.random() * (genes1.length - 1)) + 1;
            for (int i = crossoverPoint; i < genes1.length; i++) {
                int temp = genes1[i];
                genes1[i] = genes2[i];
                genes2[i] = temp;
            }
        }
        
        return new Chromosome[]{new Chromosome(genes1), new Chromosome(genes2)};
    }

    private void mutate(Chromosome chromosome, int maxValue) {
        if (chromosome.genes.length > 0) {
            int mutationPoint = (int) (Math.random() * chromosome.genes.length);
            chromosome.genes[mutationPoint] = (int) (Math.random() * maxValue);
        }
    }

    private List<Allocation> decodeChromosome(Chromosome chromosome, List<Product> products, List<Location> locations) {
        List<Allocation> allocations = new ArrayList<>();
        for (int i = 0; i < products.size() && i < chromosome.genes.length; i++) {
            int locationIndex = chromosome.genes[i];
            if (locationIndex < locations.size()) {
                allocations.add(new Allocation(products.get(i), locations.get(locationIndex)));
            }
        }
        return allocations;
    }

    public static class Chromosome {
        int[] genes;
        double fitness;

        Chromosome(int[] genes) {
            this.genes = genes;
            this.fitness = 0.0;
        }
    }

    public static class Allocation {
        public final Product product;
        public final Location location;

        public Allocation(Product product, Location location) {
            this.product = product;
            this.location = location;
        }
    }

    public static class OptimizationResult {
        public final List<Allocation> allocations;
        public final double fitness;

        public OptimizationResult(List<Allocation> allocations, double fitness) {
            this.allocations = allocations;
            this.fitness = fitness;
        }
    }

    public static class OptimizationConstraints {
        public Integer maxWeightPerLocation;
        public Integer maxVolumePerLocation;
        public Boolean separateFragile;
    }
}
