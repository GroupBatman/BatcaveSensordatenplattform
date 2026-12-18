package batcaveSensor;

import batcaveSensor.controller.*;

import batcaveSensor.models.adapters.*;

import batcaveSensor.models.repositorys.*;

import batcaveSensor.models.services.*;

import batcaveSensor.models.sources.*;

import batcaveSensor.view.ConsoleView;

import java.util.Scanner;

public class Main
{
    public static void main(String[] args)
    {
        ErrorLogger logger =
                new FileErrorLogger(Constants.LOGPATH);

        // CSV
        MeasurementSource csvSource =
                new CsvMeasurementAdapter(
                        new CsvDataSource(Constants.CSVPATH),
                        new CsvMeasurementParser(logger)
                );

        // JSON
        MeasurementSource jsonSource =
                new JsonMeasurementAdapter(
                        new JsonDataSource(Constants.JSONPATH),
                        new JsonMeasurementParser(logger)
                );

        // Proprietary
        MeasurementSource proprietarySource =
                new ProprietaryMeasurementAdapter(
                        new ProprietaryDataSource(Constants.PROPRIATERYPATH),
                        new ProprietaryMeasurementParser(logger)
                );

        MeasurementService measurementService =
                new MeasurementService();

        ImportService importService =
                new ImportService();

        MeasurementRepository repository =
                new CsvMeasurementRepository(Constants.REPOSAVEPATH);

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