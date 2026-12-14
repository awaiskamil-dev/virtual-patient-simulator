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
    if (sdwt < 0 || N <= 0 ||omegaCL < 0 || omegaV < 0||meanwt<=0) {
            throw new IllegalArgumentException("Invalid population parameters!");
    }
    this.meanwt=meanwt;
    this.sdwt=sdwt;
    this.N = N;
    this.seed = seed;
    this.omegacl = omegaCL;
    this.omegaV = omegaV;
    ArrayList<Patient> patient = new ArrayList<>();
  }
  public void generatePopulation(Drug d){
    patient.clear();
    r=new Random(seed);
    for(int i=0;i<N;i++){
        double Wt;
        double z1;
        do{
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
