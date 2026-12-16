package models;

public class Drug{
  private final double F;
  private final double ka;
  private final double CLstd;
  private final double Vstd;
  private final double k12;
  private final double k21;
  private final double Clow;
  private final double Chigh;
  private final double Ctarget;
  //Pharmacodynamic constant
  private final double E0;
  private final double Emax;
  private final double EC50;
  private final double y;
  private final double ke0;
  private final double slope;
    public Drug(double F,double ka, double CL,double Vstd, double k12, double k21,
        double Clow, double Chigh, double Ctarget,double E0, double Emax, double EC50,
        double y, double ke0, double slope){
                this.F=F;
                this.ka=ka;
                this.CLstd=CL;
                this.Vstd=Vstd;
                this.k12 = k12;
                this.k21 = k21;
                this.Clow = Clow;
                this.Chigh = Chigh;
                this.Ctarget = Ctarget;
                this.E0 = E0;
                this.Emax = Emax;
                this.EC50 = EC50;
                this.y = y;
                this.ke0 = ke0;
                this.slope = slope;
                validate();
    }
    public double getF() { return F; }
    public double getKa() { return ka; }
    public double getCLstd() { return CLstd; }
    public double getVstd() { return Vstd; }
    public double getK12() { return k12; }
    public double getK21() { return k21; }
    public double getClow() { return Clow; }
    public double getChigh() { return Chigh; }
    public double getCtarget() { return Ctarget; }
    public double getE0() { return E0; }
    public double getEmax() { return Emax; }
    public double getEC50() { return EC50; }
    public double getGamma() { return y; }
    public double getKe0() { return ke0; }
    public double getSlope() { return slope; }
    private void validate() {
        if (F < 0 || F > 1) {
        throw new IllegalArgumentException("F must be between 0 and 1");
        }

        if (ka <= 0) {
        throw new IllegalArgumentException("ka must be positive");
        }

        if (CLstd <= 0) {
        throw new IllegalArgumentException("CL must be positive");
        }
        if (Vstd <= 0) {
        throw new IllegalArgumentException("Vstd must be positive");
        }
        if(k12 < 0 || k21 < 0) {
            throw new IllegalArgumentException("k12 and k21 cannot be negative");
        }
        if(Clow < 0 || Chigh <= Clow) {
            throw new IllegalArgumentException("Invalid therapeutic window");
        }
        if(Ctarget < Clow || Ctarget > Chigh) {
            throw new IllegalArgumentException("Ctarget must be inside the therapeutic window");
        }
        if(Emax < 0||EC50 <= 0 || y <= 0 || ke0 <= 0) {
            throw new IllegalArgumentException("Cannot be negative");
        }
        if(slope < 0){
        throw new IllegalArgumentException("Slope cannot be negative");
        }
}
}