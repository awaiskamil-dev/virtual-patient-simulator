package analysis;

import java.util.ArrayList;

public class PKAnalyzer {
  private ArrayList<Double>time;
  private ArrayList<Double>concentration;
  public PKAnalyzer(ArrayList<Double>t,ArrayList<Double>c){
    if(c.isEmpty()){
    throw new IllegalStateException("No concentration data");
    }
    if(t.isEmpty()){
    throw new IllegalStateException("No concentration data");
    }
    time=t;
    concentration=c;
  }
  public double getconcentrationmax(){
    double max=concentration.get(0);
    for(int i=1;i<concentration.size();i++){
        if(concentration.get(i)>max){
            max=concentration.get(i);
        }
    }
    return max;
  }
  public double gettimemax(){
    double max=concentration.get(0);
    int j=0;
    for(int i=1;i<concentration.size();i++){
        if(concentration.get(i)>max){
            max=concentration.get(i);
            j=i;
        }
    }
    return time.get(j);
  }
  public double calculatedrugexposure(){
    double auc=0;
    for(int i=0;i<concentration.size()-1;i++){
        double c1=concentration.get(i);
        double c2=concentration.get(i+1);
        double t1 = time.get(i);
        double t2 = time.get(i + 1);
        auc+=((c1+c2)/2.0)*(t2-t1);
    }
    return auc;
  }
  public double calculatehalflife(double lastdose){
    ArrayList<Double> terminaltime = new ArrayList<Double>();
    ArrayList<Double> terminallog = new ArrayList<Double>();
    for(int i=0;i<concentration.size();i++){
        double t=time.get(i);
        double c=concentration.get(i);
        if(t>=lastdose && c>0){
            terminaltime.add(t);
            terminallog.add(Math.log(c));
        }
        if(terminaltime.size()>5){
            terminaltime.remove(0);
            terminallog.remove(0);
        }
    }
    if(terminaltime.size()<5){
        return -1;
    }
    double avgtime=0;
    double avgconc=0;
    for(int i=0;i<5;i++){
        avgtime+=terminaltime.get(i);
        avgconc+=terminallog.get(i);
    }
    avgtime=avgtime/5;
    avgconc=avgconc/5;
    double n=0;
    double d=0;
    for(int i=0;i<5;i++){
        double x=terminaltime.get(i)-avgtime;
        double y=terminallog.get(i)-avgconc;
        n+=x*y;
        d+=x*x;
    }
    if(d<=0){
        return -1;
    }
    double slope=n/d;
    double lemda=-slope;
    if(lemda<=0){
        return -1;
    }
    double halflife=Math.log(2)/lemda;
    return halflife;
  }
  public double calculateaccumulateratio(double interval,double lastdose){
    double first=0;
    double last=0;
    for(int i=0;i<concentration.size();i++){
        double t=time.get(i);
        double c=concentration.get(i);
        if(t>=0 &&t<interval){
            if(c>first){
                first=c;
            }
        }
    }
    for(int i=0;i<concentration.size();i++){
        double t=time.get(i);
        double c=concentration.get(i);
        if(t>=lastdose && t<interval+lastdose){
            if(c>last){
                last=c;
            }
        }
  }
  if (first <= 0 || last <= 0) {
        return -1;
    }
    return last/first;
}
public double [] calculatetherapeuticwindow(double Ch,double Cl){
    if(Cl<0||Ch<=Cl){
        throw new IllegalArgumentException("Invalid therapeutic limits");
    }
    if (time.size() != concentration.size() || time.size() < 2) {
        throw new IllegalArgumentException("Invalid simulation data");
    }
    double Tsub=0;
    double Twin = 0;
    double Ttox = 0;
    for(int i=0;i<time.size()-1;i++){
        double t1=time.get(i);
        double t2 = time.get(i + 1);
        double c1 = concentration.get(i);
        double c2 = concentration.get(i + 1);
        double[] collection=new double[4];
        int count1=0;
        collection[count1++]=t1;
        collection[count1++]=t2;
        if(Math.min(c1,c2)<Cl && Math.max(c1,c2)>Cl){
            double crossing=t1+((Cl-c1)/(c2-c1))*(t2-t1);
            collection[count1++]=crossing;
        }
        if(Math.min(c1,c2)<Ch && Math.max(c1,c2)>Ch){
            double crossing=t1+((Ch-c1)/(c2-c1))*(t2-t1);
            collection[count1++]=crossing;
        }
        for(int j=0;j<count1;j++){
            for(int k=j+1;k<count1;k++){
                if(collection[j]>collection[k]){
                    double temp=collection[j];
                    collection[j]=collection[k];
                    collection[k]=temp;
                }
            }
        }
        for(int z=0;z<count1-1;z++){
            double start=collection[z];
            double end=collection[z+1];
            double middle=(start+end)/2;
            double Cm=c1+((c2-c1)/(t2-t1))*(middle-t1);
            double duration=end-start;
            if(Cm<Cl){
                Tsub += duration;
            }
            else if(Cm<=Ch){
                Twin += duration;
            }
             else {
                Ttox += duration;
            }
        }

    }
    return new double[]{Tsub,Twin,Ttox};
}
public static double calculatesteadystate(double Froute, double D, double Cli, double tau){
    return ((Froute*D)/(Cli*tau));
}
}