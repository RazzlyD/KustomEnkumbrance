
package kustomenkumbrance;

import me.shedaniel.clothconfig2.gui.entries.AbstractListListEntry;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class WeightListEntry extends AbstractListListEntry<
        WeightEntry,
        WeightListCell,
        WeightListEntry
        > {

    public WeightListEntry(
            Text fieldName,
            List<WeightEntry> value,
            Consumer<List<WeightEntry>> saveConsumer,
            Supplier<List<WeightEntry>> defaultValue
    ) {
        super(
                fieldName,
                value,
                true,
                () -> Optional.of(new Text[]{
                        Text.literal("Add item IDs or tag IDs prefixed with #, then enter a weight.")
                }),
                saveConsumer,
                defaultValue,
                Text.literal("Reset"),
                false,
                true,
                false,
                WeightListCell::new
        );
    }

    @Override
    public WeightListEntry self() {
        return this;
    }

}
