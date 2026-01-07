package com.services;

// ПРАВИЛЬНЫЕ ИМПОРТЫ:
import com.models.Patient;
import com.models.Doctor;
import com.models.MedicalRecord;
import com.models.Department;

import com.repositories.DataRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ
 * Класс для математического анализа данных.
 * ПРИНЦИП SOLID: SINGLE RESPONSIBILITY - отвечает только за математические расчеты.
 */
public class MathematicalAnalysis {

    /**
     * Анализ эффективности отделений с использованием взвешенных показателей.
     * @param departments список отделений для анализа
     * @return карта с названиями отделений и их оценками эффективности
     */
    public static Map<String, Double> analyzeDepartmentEfficiency(List<Department> departments) {
        Map<String, Double> efficiencyScores = new HashMap<>();

        for (Department dept : departments) {
            double score = calculateEfficiencyScore(dept);
            efficiencyScores.put(dept.getName(), score);
        }

        return efficiencyScores;
    }

    /**
     * Расчет оценки эффективности отделения по формуле:
     * score = (bedUtilization * bedWeight) + (doctorScore * doctorWeight) + (locationScore * locationWeight)
     */
    private static double calculateEfficiencyScore(Department department) {
        double bedUtilizationWeight = 0.3;
        double doctorCountWeight = 0.4;
        double locationWeight = 0.3;

        int occupiedBeds = (int) (department.getBedCount() * 0.7);
        double bedUtilization = (double) occupiedBeds / department.getBedCount() * 100;

        double doctorScore = Math.min(department.getDoctorIds().size() / 10.0, 1.0);

        double locationScore = department.getLocation().contains("А") ? 0.8 : 0.5;

        double score = (bedUtilization / 100 * bedUtilizationWeight) +
                (doctorScore * doctorCountWeight) +
                (locationScore * locationWeight);

        return score * 100;
    }

    /**
     * Анализ нагрузки врачей с использованием линейной регрессии.
     * @param doctors список врачей для анализа
     * @return результат регрессионного анализа
     */
    public static RegressionResult analyzeDoctorWorkload(List<Doctor> doctors) {
        if (doctors.size() < 2) {
            throw new IllegalArgumentException("Недостаточно данных для анализа");
        }

        /**
         * ИСПОЛЬЗОВАНИЕ Stream API:
         * Преобразование списка врачей в массивы для регрессионного анализа
         */
        double[] x = doctors.stream().mapToDouble(Doctor::getYearsOfExperience).toArray();
        double[] y = doctors.stream().mapToDouble(d -> d.getYearsOfExperience() * 0.5 + 0.5).toArray();

        int n = x.length;
        double sumX = Arrays.stream(x).sum();
        double sumY = Arrays.stream(y).sum();
        double sumXY = 0;
        double sumX2 = 0;

        for (int i = 0; i < n; i++) {
            sumXY += x[i] * y[i];
            sumX2 += x[i] * x[i];
        }

        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double intercept = (sumY - slope * sumX) / n;

        double yMean = sumY / n;
        double ssTot = 0;
        double ssRes = 0;

        for (int i = 0; i < n; i++) {
            double prediction = intercept + slope * x[i];
            ssTot += Math.pow(y[i] - yMean, 2);
            ssRes += Math.pow(y[i] - prediction, 2);
        }

        double rSquared = 1 - (ssRes / ssTot);

        return new RegressionResult(intercept, slope, rSquared);
    }

    /**
     * Внутренний класс для хранения результатов регрессионного анализа.
     * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ
     */
    public static class RegressionResult {
        private final double intercept;
        private final double slope;
        private final double rSquared;

        public RegressionResult(double intercept, double slope, double rSquared) {
            this.intercept = intercept;
            this.slope = slope;
            this.rSquared = rSquared;
        }

        public double predict(double x) {
            return intercept + slope * x;
        }

        public double getIntercept() { return intercept; }
        public double getSlope() { return slope; }
        public double getRSquared() { return rSquared; }
    }

    /**
     * Кластеризация пациентов методом K-means.
     * @param patients список пациентов
     * @param k количество кластеров
     * @return карта кластеров с пациентами
     */
    public static Map<Integer, List<Patient>> clusterPatients(List<Patient> patients, int k) {
        if (patients.size() < k) {
            throw new IllegalArgumentException("Недостаточно пациентов для кластеризации");
        }

        /**
         * ИСПОЛЬЗОВАНИЕ Stream API:
         * Преобразование пациентов в точки (возраст, количество хронических заболеваний)
         */
        List<double[]> points = patients.stream()
                .map(p -> new double[]{p.getAge(), p.getChronicConditions().size()})
                .collect(Collectors.toList());

        Random random = new Random();
        List<double[]> centroids = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            int idx = random.nextInt(points.size());
            centroids.add(Arrays.copyOf(points.get(idx), 2));
        }

        Map<Integer, List<Patient>> clusters = new HashMap<>();
        boolean changed;
        int maxIterations = 100;

        do {
            clusters.clear();
            for (int i = 0; i < patients.size(); i++) {
                double[] point = points.get(i);
                int closestCentroid = findClosestCentroid(point, centroids);
                clusters.computeIfAbsent(closestCentroid, key -> new ArrayList<>())
                        .add(patients.get(i));
            }

            changed = recalculateCentroids(points, centroids, clusters);
            maxIterations--;
        } while (changed && maxIterations > 0);

        return clusters;
    }

    private static int findClosestCentroid(double[] point, List<double[]> centroids) {
        int closest = 0;
        double minDistance = Double.MAX_VALUE;

        for (int i = 0; i < centroids.size(); i++) {
            double distance = euclideanDistance(point, centroids.get(i));
            if (distance < minDistance) {
                minDistance = distance;
                closest = i;
            }
        }

        return closest;
    }

    private static double euclideanDistance(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            sum += Math.pow(a[i] - b[i], 2);
        }
        return Math.sqrt(sum);
    }

    private static boolean recalculateCentroids(List<double[]> points,
                                                List<double[]> centroids,
                                                Map<Integer, List<Patient>> clusters) {
        boolean changed = false;

        for (int i = 0; i < centroids.size(); i++) {
            List<Patient> clusterPatients = clusters.get(i);
            if (clusterPatients == null || clusterPatients.isEmpty()) {
                continue;
            }

            double[] newCentroid = new double[2];
            for (Patient patient : clusterPatients) {
                newCentroid[0] += patient.getAge();
                newCentroid[1] += patient.getChronicConditions().size();
            }

            newCentroid[0] /= clusterPatients.size();
            newCentroid[1] /= clusterPatients.size();

            if (!Arrays.equals(centroids.get(i), newCentroid)) {
                centroids.set(i, newCentroid);
                changed = true;
            }
        }

        return changed;
    }

    /**
     * Имитационное моделирование работы больницы за день.
     * @param patientCount количество пациентов
     * @param doctorCount количество врачей
     * @return результаты симуляции
     */
    public static SimulationResult simulateHospitalDay(int patientCount, int doctorCount) {
        Random random = new Random();

        List<Double> waitingTimes = new ArrayList<>();
        List<Double> doctorBusyTimes = new ArrayList<>(Collections.nCopies(doctorCount, 0.0));
        List<Double> satisfactionScores = new ArrayList<>();

        for (int i = 0; i < patientCount; i++) {
            double arrivalTime = 8 + random.nextDouble() * 10;

            int doctorIdx = random.nextInt(doctorCount);
            double consultationTime = 0.33 + random.nextDouble() * 0.67;

            double startTime = Math.max(arrivalTime, doctorBusyTimes.get(doctorIdx));
            double waitingTime = startTime - arrivalTime;

            waitingTimes.add(waitingTime * 60);

            doctorBusyTimes.set(doctorIdx, startTime + consultationTime);

            double satisfaction = Math.max(0, 100 - waitingTime * 60 * 0.5);
            satisfactionScores.add(satisfaction);
        }

        /**
         * ИСПОЛЬЗОВАНИЕ Stream API:
         * Расчет средних значений времени ожидания, загрузки врачей и удовлетворенности
         */
        double avgWaitingTime = waitingTimes.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double doctorUtilization = doctorBusyTimes.stream().mapToDouble(t -> t / 10.0).average().orElse(0) * 100;
        double avgSatisfaction = satisfactionScores.stream().mapToDouble(Double::doubleValue).average().orElse(100);

        return new SimulationResult(avgWaitingTime, doctorUtilization, avgSatisfaction);
    }

    /**
     * Внутренний класс для хранения результатов симуляции.
     * ПРИНЦИП ООП: ИНКАПСУЛЯЦИЯ
     */
    public static class SimulationResult {
        private final double averageWaitingTime;
        private final double doctorUtilization;
        private final double patientSatisfaction;

        public SimulationResult(double avgWaitingTime, double doctorUtilization, double patientSatisfaction) {
            this.averageWaitingTime = avgWaitingTime;
            this.doctorUtilization = doctorUtilization;
            this.patientSatisfaction = patientSatisfaction;
        }

        public double getAverageWaitingTime() { return averageWaitingTime; }
        public double getDoctorUtilization() { return doctorUtilization; }
        public double getPatientSatisfaction() { return patientSatisfaction; }
    }
}