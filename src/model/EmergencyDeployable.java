package model;

public interface EmergencyDeployable {
    boolean isReadyForDispatch();
    String getCallSignOrId();
}
