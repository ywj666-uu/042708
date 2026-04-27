package com.logistics.delivery.algorithm;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class VehicleRoutingProblem {

    private static final int POPULATION_SIZE = 100;
    private static final int MAX_GENERATIONS = 500;
    private static final double CROSSOVER_RATE = 0.85;
    private static final double MUTATION_RATE = 0.1;
    private static final int TOURNAMENT_SIZE = 5;
    private static final double DISTANCE_PENALTY = 1000.0;

    public VRPSolution solve(VRPProblem problem) {
        log.info("开始求解VRP问题，配送点数量: {}, 车辆数量: {}", 
                problem.getDeliveryPoints().size(), problem.getVehicles().size());

        if (problem.getDeliveryPoints().isEmpty()) {
            return new VRPSolution(Collections.emptyList(), 0.0, 0.0);
        }

        List<Chromosome> population = initializePopulation(problem);
        Chromosome bestSolution = null;
        double bestFitness = Double.MAX_VALUE;

        for (int generation = 0; generation < MAX_GENERATIONS; generation++) {
            evaluatePopulation(population, problem);

            Chromosome currentBest = getBestChromosome(population);
            if (currentBest.fitness < bestFitness) {
                bestFitness = currentBest.fitness;
                bestSolution = currentBest;
                log.debug("第{}代找到更优解，适应度: {}", generation, bestFitness);
            }

            if (generation < MAX_GENERATIONS - 1) {
                population = evolve(population, problem);
            }
        }

        VRPSolution solution = decodeSolution(bestSolution, problem);
        log.info("VRP求解完成，最优适应度: {}, 总距离: {}, 车辆数: {}", 
                bestFitness, solution.totalDistance, solution.routes.size());

        return solution;
    }

    private List<Chromosome> initializePopulation(VRPProblem problem) {
        List<Chromosome> population = new ArrayList<>();
        int numPoints = problem.getDeliveryPoints().size();

        for (int i = 0; i < POPULATION_SIZE; i++) {
            int[] genes = new int[numPoints];
            List<Integer> remaining = new ArrayList<>();
            for (int j = 0; j < numPoints; j++) {
                remaining.add(j);
            }
            Collections.shuffle(remaining);
            for (int j = 0; j < numPoints; j++) {
                genes[j] = remaining.get(j);
            }
            population.add(new Chromosome(genes));
        }
        return population;
    }

    private void evaluatePopulation(List<Chromosome> population, VRPProblem problem) {
        for (Chromosome chromosome : population) {
            chromosome.fitness = calculateFitness(chromosome, problem);
        }
    }

    private double calculateFitness(Chromosome chromosome, VRPProblem problem) {
        double totalDistance = 0.0;
        double penalty = 0.0;
        List<VRPRoute> routes = decodeToRoutes(chromosome, problem);

        for (VRPRoute route : routes) {
            totalDistance += route.distance;

            if (route.loadWeight > route.vehicle.getMaxWeight()) {
                penalty += DISTANCE_PENALTY * (route.loadWeight - route.vehicle.getMaxWeight());
            }
            if (route.loadVolume > route.vehicle.getMaxVolume()) {
                penalty += DISTANCE_PENALTY * (route.loadVolume - route.vehicle.getMaxVolume());
            }
        }

        return totalDistance + penalty;
    }

    private Chromosome getBestChromosome(List<Chromosome> population) {
        return population.stream()
                .min(Comparator.comparingDouble(c -> c.fitness))
                .orElse(population.get(0));
    }

    private List<Chromosome> evolve(List<Chromosome> population, VRPProblem problem) {
        List<Chromosome> newPopulation = new ArrayList<>();

        while (newPopulation.size() < population.size()) {
            Chromosome parent1 = tournamentSelection(population);
            Chromosome parent2 = tournamentSelection(population);

            Chromosome offspring1, offspring2;
            if (Math.random() < CROSSOVER_RATE) {
                Chromosome[] offspring = orderedCrossover(parent1, parent2);
                offspring1 = offspring[0];
                offspring2 = offspring[1];
            } else {
                offspring1 = new Chromosome(parent1.genes.clone());
                offspring2 = new Chromosome(parent2.genes.clone());
            }

            if (Math.random() < MUTATION_RATE) {
                swapMutation(offspring1);
            }
            if (Math.random() < MUTATION_RATE) {
                swapMutation(offspring2);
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

    private Chromosome[] orderedCrossover(Chromosome parent1, Chromosome parent2) {
        int length = parent1.genes.length;
        int[] child1 = new int[length];
        int[] child2 = new int[length];
        Arrays.fill(child1, -1);
        Arrays.fill(child2, -1);

        int start = (int) (Math.random() * length);
        int end = (int) (Math.random() * length);
        if (start > end) {
            int temp = start;
            start = end;
            end = temp;
        }

        Set<Integer> used1 = new HashSet<>();
        Set<Integer> used2 = new HashSet<>();
        for (int i = start; i <= end; i++) {
            child1[i] = parent1.genes[i];
            child2[i] = parent2.genes[i];
            used1.add(parent1.genes[i]);
            used2.add(parent2.genes[i]);
        }

        int pos1 = 0, pos2 = 0;
        for (int i = 0; i < length; i++) {
            if (pos1 == start) pos1 = end + 1;
            if (pos2 == start) pos2 = end + 1;
            if (pos1 >= length) break;
            if (pos2 >= length) break;

            if (!used1.contains(parent2.genes[i])) {
                child1[pos1++] = parent2.genes[i];
            }
            if (!used2.contains(parent1.genes[i])) {
                child2[pos2++] = parent1.genes[i];
            }
        }

        return new Chromosome[]{new Chromosome(child1), new Chromosome(child2)};
    }

    private void swapMutation(Chromosome chromosome) {
        if (chromosome.genes.length < 2) return;
        int i = (int) (Math.random() * chromosome.genes.length);
        int j = (int) (Math.random() * chromosome.genes.length);
        while (i == j) {
            j = (int) (Math.random() * chromosome.genes.length);
        }
        int temp = chromosome.genes[i];
        chromosome.genes[i] = chromosome.genes[j];
        chromosome.genes[j] = temp;
    }

    private List<VRPRoute> decodeToRoutes(Chromosome chromosome, VRPProblem problem) {
        List<VRPRoute> routes = new ArrayList<>();
        List<VehicleInfo> availableVehicles = new ArrayList<>(problem.getVehicles());

        if (availableVehicles.isEmpty()) {
            return routes;
        }

        VRPRoute currentRoute = createNewRoute(availableVehicles.remove(0), problem.getDepot());
        routes.add(currentRoute);

        for (int gene : chromosome.genes) {
            DeliveryPoint point = problem.getDeliveryPoints().get(gene);

            double newWeight = currentRoute.loadWeight + point.getWeight();
            double newVolume = currentRoute.loadVolume + point.getVolume();

            if (newWeight > currentRoute.vehicle.getMaxWeight() || 
                newVolume > currentRoute.vehicle.getMaxVolume()) {
                
                if (!availableVehicles.isEmpty()) {
                    currentRoute.distance += calculateDistance(
                            currentRoute.lastPoint.getLongitude(), currentRoute.lastPoint.getLatitude(),
                            problem.getDepot().getLongitude(), problem.getDepot().getLatitude());

                    currentRoute = createNewRoute(availableVehicles.remove(0), problem.getDepot());
                    routes.add(currentRoute);
                }
            }

            if (!currentRoute.points.isEmpty()) {
                currentRoute.distance += calculateDistance(
                        currentRoute.lastPoint.getLongitude(), currentRoute.lastPoint.getLatitude(),
                        point.getLongitude(), point.getLatitude());
            }

            currentRoute.points.add(point);
            currentRoute.loadWeight += point.getWeight();
            currentRoute.loadVolume += point.getVolume();
            currentRoute.lastPoint = point;
        }

        for (VRPRoute route : routes) {
            if (!route.points.isEmpty()) {
                route.distance += calculateDistance(
                        route.lastPoint.getLongitude(), route.lastPoint.getLatitude(),
                        problem.getDepot().getLongitude(), problem.getDepot().getLatitude());
            }
        }

        return routes;
    }

    private VRPRoute createNewRoute(VehicleInfo vehicle, DeliveryPoint depot) {
        VRPRoute route = new VRPRoute();
        route.vehicle = vehicle;
        route.points = new ArrayList<>();
        route.loadWeight = 0.0;
        route.loadVolume = 0.0;
        route.distance = 0.0;
        route.lastPoint = depot;
        return route;
    }

    private VRPSolution decodeSolution(Chromosome chromosome, VRPProblem problem) {
        List<VRPRoute> routes = decodeToRoutes(chromosome, problem);
        double totalDistance = routes.stream().mapToDouble(r -> r.distance).sum();
        return new VRPSolution(routes, totalDistance, chromosome.fitness);
    }

    private double calculateDistance(BigDecimal lon1, BigDecimal lat1, BigDecimal lon2, BigDecimal lat2) {
        if (lon1 == null || lat1 == null || lon2 == null || lat2 == null) {
            return 10.0;
        }

        double dLon = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());
        double dLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1.doubleValue())) * Math.cos(Math.toRadians(lat2.doubleValue())) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return 6371.0 * c;
    }

    public static class Chromosome {
        int[] genes;
        double fitness;

        Chromosome(int[] genes) {
            this.genes = genes;
            this.fitness = 0.0;
        }
    }

    @Data
    public static class VRPProblem {
        private DeliveryPoint depot;
        private List<DeliveryPoint> deliveryPoints;
        private List<VehicleInfo> vehicles;
    }

    @Data
    public static class DeliveryPoint {
        private Long id;
        private String name;
        private String address;
        private BigDecimal longitude;
        private BigDecimal latitude;
        private Double weight;
        private Double volume;
        private Integer priority;
        private Long orderId;
        private String orderNo;
    }

    @Data
    public static class VehicleInfo {
        private Long id;
        private String vehicleNo;
        private String vehicleName;
        private Long driverId;
        private String driverName;
        private String driverPhone;
        private BigDecimal maxWeight;
        private BigDecimal maxVolume;
        private Integer maxOrderCount;
    }

    @Data
    public static class VRPRoute {
        private VehicleInfo vehicle;
        private List<DeliveryPoint> points;
        private Double loadWeight;
        private Double loadVolume;
        private Double distance;
        private DeliveryPoint lastPoint;
    }

    @Data
    public static class VRPSolution {
        private List<VRPRoute> routes;
        private Double totalDistance;
        private Double fitness;

        public VRPSolution(List<VRPRoute> routes, Double totalDistance, Double fitness) {
            this.routes = routes;
            this.totalDistance = totalDistance;
            this.fitness = fitness;
        }
    }
}
