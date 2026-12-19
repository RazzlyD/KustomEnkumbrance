
package kustomenkumbrance;

public class WeightEntry {
    private String id;
    private String weight;

    public WeightEntry(String id, String weight) {
        this.id = id;
        this.weight = weight;
    }

    public String getId() {
        return id;
    }

    public String getWeight() {
        return weight;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }
}
