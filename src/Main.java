import core.AirportCore;
import core.PostCore;
import generator.ExponentialGenerator;
import generator.TriangularGenerator;
import test.GeneratorTester;
import view.MainFrame;

import java.util.Random;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Random random = new Random();

        //S1
//        PostCore postCore = new PostCore(random, 1_000_000_000);
//        postCore.runSimulation(1);

        AirportCore airportCore = new AirportCore(random, 86_400);

        //AirportCore airportCore = new AirportCore(random, 1_000_000_000);

        javax.swing.SwingUtilities.invokeLater(() -> new MainFrame(airportCore));

        // TEST
//        ExponentialGenerator exponentialGenerator = new ExponentialGenerator(random, 600);
//        TriangularGenerator triangularGenerator = new TriangularGenerator(random, 10, 120, 35);
//
//        GeneratorTester generatorTester = new GeneratorTester(exponentialGenerator, triangularGenerator);
//
//        generatorTester.generateValues();
//        generatorTester.calculateChiSquare(20);
//        generatorTester.calculateChiSquareTriangular(20);
//        generatorTester.exportToCSV();
//        generatorTester.exportForAnalyzer();
    }
}