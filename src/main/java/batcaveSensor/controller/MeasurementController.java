package main.java.batcaveSensor.controller;

import main.java.batcaveSensor.models.adapters.MeasurementSource;
import main.java.batcaveSensor.models.dtos.Measurement;
import main.java.batcaveSensor.models.dtos.MeasurementStatistics;
import main.java.batcaveSensor.models.repositorys.MeasurementRepository;
import main.java.batcaveSensor.models.services.ImportService;
import main.java.batcaveSensor.models.services.MeasurementService;
import main.java.batcaveSensor.view.ConsoleView;

import java.io.IOException;
import java.util.List;

public class MeasurementController
{
    private final ConsoleView view;
    private final MeasurementService measurementService;
    private final ImportService importService;
    private final MeasurementRepository repository;

    private final MeasurementSource csvSource;
    private final MeasurementSource jsonSource;
    private final MeasurementSource proprietarySource;

    public MeasurementController(
            ConsoleView view,
            MeasurementService measurementService,
            ImportService importService,
            MeasurementRepository repository,
            MeasurementSource csvSource,
            MeasurementSource jsonSource,
            MeasurementSource proprietarySource)
    {
        this.view = view;
        this.measurementService = measurementService;
        this.importService = importService;
        this.repository = repository;
        this.csvSource = csvSource;
        this.jsonSource = jsonSource;
        this.proprietarySource = proprietarySource;
    }

    public void run()
    {
        boolean running = true;

        while (running)
        {
            int choice = view.readMenuChoice();

            switch (choice)
            {
                case 1 -> importData(csvSource, "CSV");
                case 2 -> importData(jsonSource, "JSON");
                case 3 -> importData(proprietarySource, "Proprietary");
                case 4 -> showLatestMeasurements();
                case 5 -> showStatistics();
                case 6 -> saveMeasurements();
                case 7 -> loadMeasurements();
                case 0 -> running = false;
                default -> view.showMessage("Invalid menu choice.");
            }
        }

        view.showMessage("Application closed.");
    }

    private void importData(MeasurementSource source, String name)
    {
        try
        {
            List<Measurement> imported =
                    importService.importMeasurements(source);

            measurementService.addMeasurements(imported);

            view.showMessage(
                    imported.size() + " measurements imported from " + name
            );
        }
        catch (IOException e)
        {
            view.showMessage("Import failed: " + e.getMessage());
        }
    }

    private void showLatestMeasurements()
    {
        view.showMeasurements(
                measurementService.getLatestMeasurements()
        );
    }

    private void showStatistics()
    {
        List<String> types = measurementService.getMeasurementTypes();

        if (types.isEmpty())
        {
            view.showMessage("No measurements available.");
            return;
        }

        for (String type : types)
        {
            try
            {
                MeasurementStatistics statistics =
                        measurementService.getStatistics(type);

                view.showStatistics(type, statistics);
            }
            catch (IllegalStateException e)
            {
                view.showMessage(e.getMessage());
            }
        }
    }

    private void saveMeasurements()
    {
        try
        {
            repository.saveMeasurements(
                    measurementService.getAllMeasurements()
            );

            view.showMessage("Measurements saved successfully.");
        }
        catch (IOException e)
        {
            view.showMessage("Saving failed: " + e.getMessage());
        }
    }

    private void loadMeasurements()
    {
        try
        {
            List<Measurement> loaded = repository.loadMeasurements();

            measurementService.replaceMeasurements(loaded);

            view.showMessage(
                    loaded.size() + " measurements loaded."
            );
        }
        catch (IOException e)
        {
            view.showMessage("Loading failed: " + e.getMessage());
        }
    }
}