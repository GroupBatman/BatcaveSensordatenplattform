package main.java.batcaveSensor.view;

import main.java.batcaveSensor.models.dtos.Measurement;
import main.java.batcaveSensor.models.dtos.MeasurementStatistics;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleView
{
    private final Scanner scanner;

    public ConsoleView(Scanner scanner)
    {
        this.scanner = scanner;
    }

    public int readMenuChoice()
    {
        System.out.println();
        System.out.println("===== Sensor Data Platform =====");
        System.out.println("1 - Import CSV");
        System.out.println("2 - Import JSON");
        System.out.println("3 - Import Proprietary");
        System.out.println("4 - Show current measurements");
        System.out.println("5 - Show statistics");
        System.out.println("6 - Save measurements");
        System.out.println("7 - Load measurements");
        System.out.println("0 - Exit");
        System.out.print("Your choice: ");

        if (!scanner.hasNextLine())
        {
            return 0;
        }

        try
        {
            return Integer.parseInt(scanner.nextLine().trim());
        }
        catch (NumberFormatException e)
        {
            return -1;
        }
    }

    public void showMeasurements(List<Measurement> measurements)
    {
        System.out.println();
        System.out.println("===== Current Measurements =====");

        if (measurements.isEmpty())
        {
            System.out.println("No measurements available.");
            return;
        }

        for (Measurement measurement : measurements)
        {
            System.out.println(measurement);
        }
    }

    public void showStatistics(
            String measurementType,
            MeasurementStatistics statistics)
    {
        System.out.println();
        System.out.println("===== Statistics: " + measurementType + " =====");

        System.out.println(
                String.format(
                        Locale.ROOT,
                        "Minimum: %.2f | Maximum: %.2f | Average: %.2f | Count: %d",
                        statistics.getMinimum(),
                        statistics.getMaximum(),
                        statistics.getAverage(),
                        statistics.getCount()
                )
        );
    }

    public void showMessage(String message)
    {
        System.out.println(message);
    }
}