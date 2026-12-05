package model;

public interface EmergencyDeployable {
   public boolean isReadyForDispatch();
   public String getCallSignOrId();
   public String getOperationalStatusSummary();
   public void performPreDispatchCheck() throws Exception;
}