package kustomenkumbrance;

import java.util.Objects;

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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof WeightEntry other)) return false;

        return Objects.equals(id, other.id)
                && Objects.equals(weight, other.weight);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, weight);
    }
}