package structures;

public interface LogStackADT {
    public boolean isEmpty();
    public int getSize();
    public void push(String logEntry);
    public String pop();
    public String peek();
    public void printAllLogs();
}