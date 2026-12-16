package pharmacodynamics;

import models.Drug;

public class EffectModel {
  Drug drug;
  public EffectModel(Drug d){
    if(d==null){
        throw new IllegalArgumentException("Drug cannot be null");
    }
    drug=d;
  }
  public double calculateEmax(double C){
    if(C<0){
        throw new IllegalArgumentException("Cannot be negative");
    }
    double Emax=drug.getEmax();
    double E0=drug.getE0();
    double EC50=drug.getEC50();
    double y=drug.getGamma();
    double top=Emax*Math.pow(C, y);
    double bottom=Math.pow(EC50, y)+Math.pow(C,y);
    return E0+top/bottom;
  }
  public double calculatelinear(double C){
    if(C<0){
        throw new IllegalArgumentException("Cannot be negative");
    }
    return (drug.getE0()+drug.getSlope()*C);
  }
  public double effectsitederivative(double C,double Ce){
    if(C<0||Ce<0){
        throw new IllegalArgumentException("Cannot be negative");
    }
    return (drug.getKe0()*(C-Ce));
  }
  public double getinitialCe(){
    return 0.0;
  }
}
