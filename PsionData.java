package com.arcanescience;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;

/** Per-player magic state. Saved with the player and copied to the client. */
public class PsionData {
    public static final Codec<PsionData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("psions").forGetter(d -> d.psions),
            Codec.BOOL.fieldOf("dreamed").forGetter(d -> d.dreamed),
            Codec.STRING.listOf().fieldOf("known").forGetter(d -> d.known),
            Codec.STRING.fieldOf("selected").forGetter(d -> d.selected)
    ).apply(i, PsionData::new));

    private int psions;
    private boolean dreamed;
    private final List<String> known;
    private String selected;

    public PsionData() {
        this(100, false, List.of(), "");
    }

    private PsionData(int psions, boolean dreamed, List<String> known, String selected) {
        this.psions = psions;
        this.dreamed = dreamed;
        this.known = new ArrayList<>(known);
        this.selected = selected;
    }

    public PsionData copy() {
        return new PsionData(psions, dreamed, known, selected);
    }

    public int psions() { return psions; }
    public int maxPsions() { return 100 + 20 * known.size(); }
    public boolean dreamed() { return dreamed; }
    public void setDreamed() { dreamed = true; }
    public boolean knows(Discipline d) { return known.contains(d.id()); }

    public void learn(Discipline d) {
        if (!knows(d)) known.add(d.id());
        if (selected.isEmpty()) selected = availableSpells().get(0).name();
    }

    public void spend(int amount) { psions = Math.max(0, psions - amount); }
    public void regenerate(int amount) { psions = Math.min(maxPsions(), psions + amount); }

    public List<Spell> availableSpells() {
        List<Spell> spells = new ArrayList<>();
        for (Spell s : Spell.values()) {
            if (knows(s.discipline)) spells.add(s);
        }
        return spells;
    }

    /** The selected spell's name, or an empty string if none is selected. */
    public String selected() { return selected; }

    public Spell selectedSpell() {
        for (Spell s : availableSpells()) {
            if (s.name().equals(selected)) return s;
        }
        return null;
    }

    public void selectNext() {
        List<Spell> spells = availableSpells();
        if (spells.isEmpty()) return;
        int next = (spells.indexOf(selectedSpell()) + 1) % spells.size();
        selected = spells.get(next).name();
    }
}
