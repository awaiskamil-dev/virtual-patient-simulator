package simulation;

public class StepResult {
  private double[] nextState;
  private double stepSizeUsed;
  private double nextStepSize;

  public StepResult(double[] nextState, double stepSizeUsed, double nextStepSize){
    this.nextState = nextState.clone();
    this.stepSizeUsed = stepSizeUsed;
    this.nextStepSize = nextStepSize;
  }

  public double[] getNextState(){
    return nextState.clone();
  }

  public double getStepSizeUsed(){
    return stepSizeUsed;
  }

  public double getNextStepSize(){
    return nextStepSize;
  }
}
