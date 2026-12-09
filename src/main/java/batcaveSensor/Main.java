package main.java.batcaveSensor;

import main.java.batcaveSensor.controller.MeasurementController;
import 
import main.java.batcaveSensor.models.adapters.CsvMeasurementAdapter;
import main.java.batcaveSensor.models.adapters.JsonMeasurementAdapter;
import main.java.batcaveSensor.models.adapters.ProprietaryMeasurementAdapter;
import main.java.batcaveSensor.models.adapters.MeasurementSource;

import main.java.batcaveSensor.models.repositorys.*;

import main.java.batcaveSensor.models.services.ErrorLogger;
import main.java.batcaveSensor.models.services.FileErrorLogger;
import main.java.batcaveSensor.models.services.ImportService;
import main.java.batcaveSensor.models.services.MeasurementService;

import main.java.batcaveSensor.models.sources.CsvDataSource;
import main.java.batcaveSensor.models.sources.JsonDataSource;
import main.java.batcaveSensor.models.sources.ProprietaryDataSource;

import main.java.batcaveSensor.models.sources.CsvMeasurementParser;
import main.java.batcaveSensor.models.sources.JsonMeasurementParser;
import main.java.batcaveSensor.models.sources.ProprietaryMeasurementParser;

import main.java.batcaveSensor.view.ConsoleView;

import java.util.Scanner;

public class Main
{
    public static void main(String[] args)
    {
        ErrorLogger logger =
                new FileErrorLogger("logs/import-errors.log");

        // CSV
        MeasurementSource csvSource =
                new CsvMeasurementAdapter(
                        new CsvDataSource("data/sensors.csv"),
                        new CsvMeasurementParser(logger)
                );

        // JSON
        MeasurementSource jsonSource =
                new JsonMeasurementAdapter(
                        new JsonDataSource("data/sensors.json"),
                        new JsonMeasurementParser(logger)
                );

        // Proprietary
        MeasurementSource proprietarySource =
                new ProprietaryMeasurementAdapter(
                        new ProprietaryDataSource("data/sensors.txt"),
                        new ProprietaryMeasurementParser(logger)
                );

        MeasurementService measurementService =
                new MeasurementService();

        ImportService importService =
                new ImportService();

        MeasurementRepository repository =
                new CsvMeasurementRepository("data/measurements.csv");

        ConsoleView view =
                new ConsoleView(new Scanner(System.in));

        MeasurementController controller =
                new MeasurementController(
                        view,
                        measurementService,
                        importService,
                        repository,
                        csvSource,
                        jsonSource,
                        proprietarySource
                );

        controller.run();
    }
}