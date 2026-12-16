package simulation;

import models.Drug;
import models.Patient;

public class DoseCalculator {
    private Drug drug;
    private Patient patient;
    DoseCalculator(Drug drug, Patient patient) {
        if(drug==null){
            throw new IllegalStateException("Drug can't be null");
        }
        if(patient==null){
            throw new IllegalStateException("Patient can't be null");
        }
        this.drug = drug;
        this.patient = patient;
    }
    public double calculatingdose(String route){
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
}
