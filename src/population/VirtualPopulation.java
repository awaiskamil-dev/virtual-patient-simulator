package population;
import java.util.ArrayList;
import java.util.Random;

import models.Drug;
import models.Patient;
public class VirtualPopulation {
  private double meanwt;
  private double sdwt;
  private int N;
  private long seed;
  private double omegacl;
  private double omegaV;
  private ArrayList<Patient> patient;
  private Drug d;
  private Random r;
  public VirtualPopulation(double meanwt,double sdwt,int N,long seed,double omegaCL,double omegaV){
    this.meanwt=meanwt;
    this.sdwt=sdwt;
    this.N = N;
    this.seed = seed;
    this.omegacl = omegaCL;
    this.omegaV = omegaV;
    patient = new ArrayList<>();
    validate();
  }
  private void validate() {
    if (!Double.isFinite(meanwt) || !Double.isFinite(sdwt)
        || !Double.isFinite(omegacl) || !Double.isFinite(omegaV)
        || sdwt < 0 || N <= 0 || omegacl < 0 || omegaV < 0 || meanwt <= 0) {
        throw new IllegalArgumentException("Invalid population parameters!");
    }
    if (sdwt == 0 && (meanwt < 40 || meanwt > 150)) {
        throw new IllegalArgumentException("Mean weight must be 40-150 kg when SD is 0");
    }
    }
  public void generatePopulation(Drug d){
    if (d == null) {
        throw new IllegalArgumentException("Drug cannot be null!");
    }
    patient.clear();
    r=new Random(seed);
    for(int i=0;i<N;i++){
        double Wt;
        double z1;
        int attempts = 0;
        do{
            if (Thread.currentThread().isInterrupted()) {
                throw new java.util.concurrent.CancellationException("Population generation cancelled.");
            }
            if (++attempts > 100000) {
                throw new IllegalArgumentException(
                    "Unable to sample weights between 40 and 150 kg. Adjust the mean or SD.");
            }
            z1=r.nextGaussian();
            Wt=meanwt+sdwt*z1;
        }while(Wt<40||Wt>150);
        double z2,z3;
        z2=r.nextGaussian();
        double etacl=omegacl*z2;
        z3=r.nextGaussian();
        double etav=omegaV*z3;
        Patient p=new Patient(Wt,etacl,etav);
        p.calculateCL(d);
        p.calculateV(d);
        p.calculatekel();
        if (!Double.isFinite(p.getCL()) || p.getCL() <= 0
            || !Double.isFinite(p.getV()) || p.getV() <= 0
            || !Double.isFinite(p.getKel()) || p.getKel() <= 0) {
            throw new IllegalArgumentException(
                "Population variability produced invalid patient parameters. Reduce variability.");
        }
        patient.add(p);
    }
  }
  public ArrayList<Patient> getPatients() {
        return patient;
    }
    public int getN(){
        return N;
    }
    public double getmeanwt(){
        return meanwt;
    }
}
