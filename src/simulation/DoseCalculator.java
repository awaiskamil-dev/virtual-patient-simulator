package simulation;

import java.util.ArrayList;
import analysis.PKAnalyzer;
import models.AdministrationRoute;
import models.Drug;
import models.OneCompartmentModel;
import models.OralTwoCompartmentModel;
import models.Patient;
public class DoseCalculator {
    private Drug drug;
    private Patient patient;
    public DoseCalculator(Drug drug, Patient patient) {
        if(drug==null){
            throw new IllegalStateException("Drug can't be null");
        }
        if(patient==null){
            throw new IllegalStateException("Patient can't be null");
        }
        this.drug = drug;
        this.patient = patient;
    }
    public double calculatingDose(String route){
         if (route == null) {
            throw new IllegalArgumentException("Route can't be null");
        }
        double dose=0;
        if(route.equalsIgnoreCase("oral")){
            dose=(drug.getCtarget()*patient.getV())/drug.getF();
        }
        else if(route.equalsIgnoreCase("IV")){
            dose=(drug.getCtarget()*patient.getV());
        }
        else {
            System.out.println("Invalid");
        }
        return dose;
    }

public double calculateRegularDose(String route, double interval) {
    if (route == null) {
        throw new IllegalArgumentException("Route can't be null");
    }
    if (interval <= 0) {
        throw new IllegalArgumentException("Interval must be positive");
    }
    double Froute;
    if (route.equalsIgnoreCase("oral")) {
        Froute = drug.getF();

        if (Froute <= 0 || Froute > 1) {
            throw new IllegalArgumentException("Invalid bioavailability");
        }
    }
    else if (route.equalsIgnoreCase("IV")) {
        Froute = 1;
    }
    else {
        throw new IllegalArgumentException("Invalid route");
    }
    double dose = (drug.getCtarget() * patient.getCL() * interval) / Froute;
    return dose;
}
private void addSimulationPoints(
    SimulationResult result,
    ArrayList<Double> time,
    ArrayList<Double> concentration,
    OneCompartmentModel ivModel,
    OralTwoCompartmentModel oralModel
) {
    for (int i = 1; i < result.getNumberOfPoints(); i++) {

        TimePoint point = result.getTimePoints().get(i);

        time.add(point.getTime());

        if (oralModel != null) {
            concentration.add(
                oralModel.calculateConcentration(point.getState())
            );
        } else {
            concentration.add(
                ivModel.calculateConcentration(point.getState())
            );
        }
    }
}
public double findSuitableDose(double minDose,double maxDose,double doseStep,double interval,int numberOfDoses,double followup,
    double initialStepSize,NumericalSolver solver,AdministrationRoute route,OneCompartmentModel ivModel,
    OralTwoCompartmentModel oralModel,double infusionDuration) {
    // Basic validation
    if (minDose <= 0 || maxDose < minDose || doseStep <= 0) {
        throw new IllegalArgumentException("Invalid dose range.");
    }

    if (interval <= 0 || numberOfDoses <= 0 || followup <= 0) {
        throw new IllegalArgumentException("Invalid dosing schedule.");
    }

    if (initialStepSize <= 0 || solver == null || route == null) {
        throw new IllegalArgumentException("Invalid simulation settings.");
    }

    if (route == AdministrationRoute.ORAL && oralModel == null) {
        throw new IllegalArgumentException("Oral model is required.");
    }

    if (route != AdministrationRoute.ORAL && ivModel == null) {
        throw new IllegalArgumentException("IV model is required.");
    }

    if (route == AdministrationRoute.IV_INFUSION) {
        if (infusionDuration <= 0 || infusionDuration > interval) {
            throw new IllegalArgumentException(
                "Infusion duration must be positive and no greater than the interval."
            );
        }
    }

    double bestDose = -1;
    double bestTimeInside = -1;
    double bestToxicTime = Double.MAX_VALUE;

    // Try each possible dose
    for (double dose = minDose; dose <= maxDose; dose += doseStep) {

        ArrayList<Double> time = new ArrayList<>();
        ArrayList<Double> concentration = new ArrayList<>();
        double[] state;

        // Select the correct model and initial state
        if (route == AdministrationRoute.ORAL) {
            state = new double[oralModel.getStateSize()];
        } else {
            state = new double[ivModel.getStateSize()];
        }

        SimulationEngine engine = new SimulationEngine();

        double currentTime = 0;

        // Simulate repeated doses
        for (int i = 0; i < numberOfDoses; i++) {

            double doseTime = i * interval;
            // Administer the dose
            if (route == AdministrationRoute.IV_BOLUS) {
                state[0] += dose;
            }

            else if (route == AdministrationRoute.ORAL) {
                state[0] += dose;
            }
            // Record concentration immediately after administration
            time.add(doseTime);
            if (route == AdministrationRoute.ORAL) {
                concentration.add(
                    oralModel.calculateConcentration(state)
                );
            } else {
                concentration.add(
                    ivModel.calculateConcentration(state)
                );
            }

            // Determine when this dosing period ends
            double endTime;

            if (i == numberOfDoses - 1) {
                endTime = doseTime + followup;

                if (route == AdministrationRoute.IV_INFUSION) {
                    endTime += infusionDuration;
                }
            } else {
                endTime = (i + 1) * interval;
            }

            // IV infusion: simulate while drug is entering the body
            if (route == AdministrationRoute.IV_INFUSION) {

                double infusionEnd = doseTime + infusionDuration;
                double rate = dose / infusionDuration;

                DerivativeFunction infusionDerivative = (t, s) -> {
                    double[] result = ivModel.calculate(t, s);

                    // This integration segment ends exactly at infusionEnd.
                    // Include its endpoint in solver stages; the next segment has no input.
                    result[0] += rate;

                    return result;
                };
                SimulationResult infusionResult = engine.run(
                    currentTime,
                    state,
                    infusionEnd,
                    initialStepSize,
                    solver,
                    infusionDerivative
                );
                state = infusionResult.getLastPoint().getState();
                addSimulationPoints(
                    infusionResult, time, concentration, ivModel, null
                );
                currentTime = infusionEnd;
            }
            // Simulate after administration or after infusion finishes
            DerivativeFunction derivative;
            if (route == AdministrationRoute.ORAL) {
                derivative = oralModel::calculate;
            } else {
                derivative = ivModel::calculate;
            }
            if (endTime > currentTime) {
                SimulationResult result = engine.run(
                    currentTime,
                    state,
                    endTime,
                    initialStepSize,
                    solver,
                    derivative
                );
                state = result.getLastPoint().getState();
                addSimulationPoints(
                    result, time, concentration, ivModel, oralModel
                );
            }
            currentTime = endTime;
        }
        // Analyze the simulated concentrations
        PKAnalyzer analyzer = new PKAnalyzer(time, concentration);
        double[] window = analyzer.calculatetherapeuticwindow(
            drug.getChigh(),
            drug.getClow()
        );
        double timeInside = window[1];
        double toxicTime = window[2];
        if (timeInside > bestTimeInside ||
            (timeInside == bestTimeInside && toxicTime < bestToxicTime)) {
            bestDose = dose;
            bestTimeInside = timeInside;
            bestToxicTime = toxicTime;
        }
    }
    if (bestDose == -1 || bestTimeInside <= 0) {
        throw new IllegalStateException(
            "No suitable dose was found."
        );
    }
    return bestDose;
}
}
