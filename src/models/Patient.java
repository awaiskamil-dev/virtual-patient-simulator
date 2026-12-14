package models;

public class Patient {

  private double Wt;
    private double CL;
    private double V;
    private double kel;
    private double etacl;
    private double etav;
    public Patient(double W,double cl,double eV){
        if(W<=0){
            throw new IllegalArgumentException("Weight must be greater then zero");
        }
        Wt=W;
        etacl=cl;
        etav=eV;
    }
    public void calculateCL(Drug d){
        CL=d.getCLstd()*Math.pow(Wt/70,0.75)*Math.exp(etacl);
    }
    public void calculateV(Drug d){
        V=d.getVstd()*(Wt/70)*Math.exp(etav);
    }
    public void calculatekel(){
        kel=CL/V;
    }
     public double getWT() {
        return Wt;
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