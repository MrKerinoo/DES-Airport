package test;

import generator.ExponentialGenerator;
import generator.TriangularGenerator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class GeneratorTester {
    private static final int N = 10_000;
    private static final double TARGET_MEAN = 600.0;
    public static final int MIN = 10;
    public static final int MAX = 120;
    public static final int MODUS = 35;
    private List<Double> exponentialValues;
    private List<Double> triangularValues;
    private ExponentialGenerator exponentialGenerator;
    private TriangularGenerator triangularGenerator;

    public GeneratorTester(ExponentialGenerator exponentialGenerator, TriangularGenerator triangularGenerator) {
        this.exponentialGenerator = exponentialGenerator;
        this.triangularGenerator = triangularGenerator;
        this.exponentialValues = new ArrayList<>();
        this.triangularValues = new ArrayList<>();
    }

    public void generateValues() {
        this.exponentialValues.clear();
        this.triangularValues.clear();
        for (int i = 0; i < N; i++) {
            this.exponentialValues.add(this.exponentialGenerator.randDouble());
            this.triangularValues.add(this.triangularGenerator.randDouble());
        }
    }

    /**
     * Kód vytvorený s pomocou AI, zdokumentované v kapitole 1.1
     */
    public void calculateChiSquare(int numBins) {
        if (this.exponentialValues.isEmpty()) return;

        int n = this.exponentialValues.size();
        double lambda = 1.0 / TARGET_MEAN;

        Double[] sortedData = this.exponentialValues.toArray(new Double[0]);
        Arrays.sort(sortedData);

        double[] boundaries = new double[numBins - 1];
        for (int i = 0; i < numBins - 1; i++) {
            double p = (double) (i + 1) / numBins;
            boundaries[i] = -Math.log(1.0 - p) / lambda;
        }

        int[] observed = new int[numBins];
        for (double d : sortedData) {
            int bin = 0;
            while (bin < numBins - 1 && d > boundaries[bin]) {
                bin++;
            }
            observed[bin]++;
        }

        double expected = (double) n / numBins;
        double chiSquare = 0;

        System.out.println("\n--- Chi-kvadrát test pre EXPO(" + TARGET_MEAN + ") ---");
        System.out.printf("Počet vzoriek: %d, Intervalov: %d%n", n, numBins);
        System.out.println("Interval | Pozorované (O) | Očakávané (E) | (O-E)^2 / E");
        System.out.println("-------------------------------------------------------");

        for (int i = 0; i < numBins; i++) {
            double diff = observed[i] - expected;
            double cellChi = (diff * diff) / expected;
            chiSquare += cellChi;
            System.out.printf("%8d | %14d | %14.2f | %12.4f%n", i, observed[i], expected, cellChi);
        }

        System.out.println("-------------------------------------------------------");
        System.out.printf("Celková Chi-kvadrát štatistika: %.4f%n", chiSquare);
        System.out.println("Kritická hodnota (alfa=0.05): 30.144");

        if (chiSquare < 30.144) {
            System.out.println("ZÁVER: Test potvrdil zhodu s rozdelením EXPO(600).");
        } else {
            System.out.println("ZÁVER: Test zamietol zhodu.");
        }
    }

    /**
     * Kód vytvorený s pomocou AI, zdokumentované v kapitole 1.1
     */
    public void calculateChiSquareTriangular(int numBins) {
        if (this.triangularValues.isEmpty()) return;

        int n = this.triangularValues.size();
        Double[] sortedData = this.triangularValues.toArray(new Double[0]);
        Arrays.sort(sortedData);

        double[] boundaries = new double[numBins - 1];
        double splitPointP = (double) (GeneratorTester.MODUS - GeneratorTester.MIN) / (GeneratorTester.MAX - GeneratorTester.MIN);

        for (int i = 0; i < numBins - 1; i++) {
            double p = (double) (i + 1) / numBins;
            if (p < splitPointP) {
                boundaries[i] = (double) GeneratorTester.MIN + Math.sqrt(p * (GeneratorTester.MAX - GeneratorTester.MIN) * (GeneratorTester.MODUS - GeneratorTester.MIN));
            } else {
                boundaries[i] = (double) GeneratorTester.MAX - Math.sqrt((1.0 - p) * (GeneratorTester.MAX - GeneratorTester.MIN) * (GeneratorTester.MAX - GeneratorTester.MODUS));
            }
        }

        int[] observed = new int[numBins];
        for (double d : sortedData) {
            int bin = 0;
            while (bin < numBins - 1 && d > boundaries[bin]) {
                bin++;
            }
            observed[bin]++;
        }

        double expected = (double) n / numBins;
        double chiSquare = 0;

        System.out.println("\n--- Chi-kvadrát test pre TRIANGULAR(" + GeneratorTester.MIN + "," + GeneratorTester.MAX + "," + GeneratorTester.MODUS + ") ---");
        System.out.printf("Počet vzoriek: %d, Intervalov: %d%n", n, numBins);
        System.out.println("Interval | Pozorované (O) | Očakávané (E) | (O-E)^2 / E");
        System.out.println("-------------------------------------------------------");

        for (int i = 0; i < numBins; i++) {
            double diff = (double) observed[i] - expected;
            double cellChi = (diff * diff) / expected;
            chiSquare += cellChi;
            System.out.printf("%8d | %14d | %14.2f | %12.4f%n", i, observed[i], expected, cellChi);
        }

        System.out.println("-------------------------------------------------------");
        System.out.printf("Celková Chi-kvadrát štatistika: %.4f%n", chiSquare);
        System.out.println("Kritická hodnota (alfa=0.05): 30.144");

        if (chiSquare < 30.144) {
            System.out.println("ZÁVER: Test potvrdil zhodu s trojuholníkovým rozdelením.");
        } else {
            System.out.println("ZÁVER: Test zamietol zhodu.");
        }
    }

    public void exportToCSV() {
        File folder = new File("data/tests");
        if (!folder.exists()) folder.mkdirs();

        this.writeCsvFile("data/tests/exponential.csv", this.exponentialValues);
        this.writeCsvFile("data/tests/triangular.csv", this.triangularValues);
    }

    public void exportForAnalyzer() {
        File folder = new File("data/tests");
        if (!folder.exists()) folder.mkdirs();

        this.writeTxtFile("data/tests/exponential.txt", this.exponentialValues);
        this.writeTxtFile("data/tests/triangular.txt", this.triangularValues);
    }

    private void writeCsvFile(String path, List<Double> data) {
        try (FileWriter writer = new FileWriter(path)) {
            for (Double val : data) {
                writer.write(String.valueOf(val).replace('.', ',') + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeTxtFile(String path, List<Double> data) {
        try (FileWriter writer = new FileWriter(path)) {
            for (Double val : data) {
                writer.write(val.toString() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}