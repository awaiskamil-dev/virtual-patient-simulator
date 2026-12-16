package population;
import java.util.ArrayList;

import analysis.PKAnalyzer;
public class PopulationAnalyzer {
  private ArrayList<PKAnalyzer> analyzers;
  public PopulationAnalyzer(ArrayList<PKAnalyzer> analyzers){
    if (analyzers == null || analyzers.isEmpty()) {
            throw new IllegalArgumentException("Population cannot be empty!");
    }
    for(PKAnalyzer a:analyzers){
        if(a==null){
            throw new IllegalArgumentException("Analyzer cannot be null!");
        }
    }
    this.analyzers=new ArrayList<>(analyzers);
  }
  public int getpatientcount(){
        return analyzers.size();
  }
  public double getavgCmax(){
    double sum=0;
    for(PKAnalyzer a:analyzers){
        sum+=a.getconcentrationmax();
    }
    return sum/analyzers.size();
  }
  public double getavgtmax(){
    double sum=0;
    for(PKAnalyzer a:analyzers){
        sum+=a.gettimemax();
    }
    return sum/analyzers.size();
  }
  public double getavgAUC(){
    double sum=0;
    for(PKAnalyzer a:analyzers){
        sum+=a.calculatedrugexposure();
    }
    return sum/analyzers.size();
  }
  public double getavghalflife(double lastdose){
    double sum=0;
    int count1=0;
    for(PKAnalyzer a:analyzers){
        double hf=a.calculatehalflife(lastdose);
        if(hf>0){
            sum+=hf;
            count1++;
        }
    }
    if(count1==0){
        return -1;
    }
    return sum/count1;
  }
  public double getavgaccumulationratio(double interval,double lastdose){
    double sum=0;
    int count1=0;
    for(PKAnalyzer a:analyzers){
        double ratio=a.calculateaccumulateratio(interval, lastdose);
        if(ratio>=0){
            sum+=ratio;
            count1++;
        }
    }
    if(count1==0){
        return -1;
    }
    return sum/count1;
  }
  public double[] getavgtherapeuticwindow(double Ch,double Cl,double totalsimulationtime){
    double sub = 0;
    double win = 0;
    double tox = 0;
    for(PKAnalyzer a:analyzers){
        double[] c=a.calculatetherapeuticwindow(Ch, Cl);
        sub+=c[0];
        win+=c[1];
        tox+=c[2];
    }
    double avgSub=sub/analyzers.size();
    double avgWin = win / analyzers.size();
    double avgTox = tox / analyzers.size();

    double subPercent = (avgSub / totalsimulationtime) * 100;
    double winPercent = (avgWin / totalsimulationtime) * 100;
    double toxPercent = (avgTox / totalsimulationtime) * 100;
    return new double[]{
        subPercent,
        winPercent,
        toxPercent
    };
  }
}
