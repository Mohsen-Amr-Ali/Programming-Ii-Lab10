package model.data;

public class Catalog {
    private boolean current;
    private boolean allModesExist;

    public Catalog(boolean current, boolean allModesExist) {
        this.current = current;
        this.allModesExist = allModesExist;
    }

    public boolean isCurrent() { return current; }
    public boolean isAllModesExist() { return allModesExist; }
}