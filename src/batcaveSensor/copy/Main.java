package batcaveSensor.copy;

import batcaveSensor.controller.MeasurementController;

import batcaveSensor.models.adapters.CsvMeasurementAdapter;
import batcaveSensor.models.adapters.JsonMeasurementAdapter;
import batcaveSensor.models.adapters.ProprietaryMeasurementAdapter;
import batcaveSensor.models.adapters.MeasurementSource;

import batcaveSensor.models.repositorys.*;

import batcaveSensor.models.services.ErrorLogger;
import batcaveSensor.models.services.FileErrorLogger;
import batcaveSensor.models.services.ImportService;
import batcaveSensor.models.services.MeasurementService;

import batcaveSensor.models.sources.CsvDataSource;
import batcaveSensor.models.sources.JsonDataSource;
import batcaveSensor.models.sources.ProprietaryDataSource;

import batcaveSensor.models.sources.CsvMeasurementParser;
import batcaveSensor.models.sources.JsonMeasurementParser;
import batcaveSensor.models.sources.ProprietaryMeasurementParser;

import batcaveSensor.view.ConsoleView;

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