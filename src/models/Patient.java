package models;

public class Patient {

  private final double Wt;
    private  double CL;
    private double V;
    private double kel;
    private final double etacl;
    private final double etav;
    public Patient(double W,double cl,double eV){
        if(W<=0){
            throw new IllegalArgumentException("Weight must be greater then zero");
        }
        Wt=W;
        etacl=cl;
        etav=eV;
    }
    public void calculateCL(Drug d){
        if(d == null){
            throw new IllegalArgumentException("Drug cannot be null");
        }
        CL=d.getCLstd()*Math.pow(Wt/70,0.75)*Math.exp(etacl);
    }
    public void calculateV(Drug d){
        if(d == null){
            throw new IllegalArgumentException("Drug cannot be null");
        }
        V=d.getVstd()*(Wt/70)*Math.exp(etav);
    }
    public void calculatekel(){
        if(V <= 0 || CL <= 0){
            throw new IllegalStateException("Calculate CL and V first");
        }
        kel=CL/V;
    }
     public double getWT() {
        return Wt;
    }
    public double getEtaCL() {
        return etacl;
    }
    public double getEtaV() {
        return etav;
    }
    public double getCL() {
        return CL;
    }
    public double getV() {
        return V;
    }
    public double getKel() {
        return kel;
    }
}