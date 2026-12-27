package net.tiffit.tconplanner.util;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import com.google.common.collect.Lists;

import modernmods.modernfoundry.library.materials.IMaterialRegistry;
import modernmods.modernfoundry.library.materials.MaterialRegistry;
import modernmods.modernfoundry.library.materials.definition.IMaterial;
import modernmods.modernfoundry.library.materials.stats.IMaterialStats;
import modernmods.modernfoundry.library.materials.stats.MaterialStatsId;
import modernmods.modernfoundry.tools.stats.HandleMaterialStats;
import modernmods.modernfoundry.tools.stats.HeadMaterialStats;

public class MaterialSort<T extends IMaterialStats> {

    public static final HashMap<Class<? extends IMaterialStats>, List<MaterialSort<?>>> MAP = new HashMap<>();

    public final Comparator<T> comparator;
    public final String text;
    public final Icon icon;

    public MaterialSort(Comparator<T> comparator, String text, Icon icon) {
        this.comparator = comparator;
        this.text = text;
        this.icon = icon;
    }

    @SuppressWarnings("unchecked")
    public int compare(IMaterialStats stats1, IMaterialStats stats2){
        return comparator.compare((T) stats1, (T) stats2);
    }

    public int compare(IMaterial mat1, IMaterial mat2, MaterialStatsId statsId){
        IMaterialRegistry registry = MaterialRegistry.getInstance();
        Optional<IMaterialStats> ostats1 = registry.getMaterialStats(mat1.getIdentifier(), statsId);
        Optional<IMaterialStats> ostats2 = registry.getMaterialStats(mat2.getIdentifier(), statsId);
        if(ostats1.isPresent() && ostats2.isEmpty())return -1;
        if(ostats1.isEmpty() && ostats2.isPresent())return 1;
        if(ostats1.isEmpty())return 0;
        IMaterialStats stats1 = ostats1.get();
        IMaterialStats stats2 = ostats2.get();
        return compare(stats1, stats2);
    }

    private static <T extends IMaterialStats> void add(Class<T> type, MaterialSort<T> sort){
        List<MaterialSort<?>> list;
        if((list = MAP.putIfAbsent(type, Lists.newArrayList(sort))) != null)list.add(sort);
    }

    static {
        add(HandleMaterialStats.class, new MaterialSort<>(Comparator.comparingDouble(HandleMaterialStats::durability), "Durability Multiplier", new Icon(0, 1)));
        add(HandleMaterialStats.class, new MaterialSort<>(Comparator.comparingDouble(HandleMaterialStats::miningSpeed), "Mining Speed", new Icon(2, 1)));
        add(HandleMaterialStats.class, new MaterialSort<>(Comparator.comparingDouble(HandleMaterialStats::meleeSpeed), "Attack Speed", new Icon(3, 1)));
        add(HandleMaterialStats.class, new MaterialSort<>(Comparator.comparingDouble(HandleMaterialStats::attackDamage), "Attack Damage", new Icon(4, 1)));


        add(HeadMaterialStats.class, new MaterialSort<>(Comparator.comparingInt(HeadMaterialStats::durability), "Durability", new Icon(1, 1)));
        add(HeadMaterialStats.class, new MaterialSort<>((a, b) -> a.tier() == b.tier() ? 0 : modernmods.modernfoundry.library.utils.HarvestTiers.max(a.tier(), b.tier()) == a.tier() ? 1 : -1, "Harvest Level", new Icon(5, 1)));
        add(HeadMaterialStats.class, new MaterialSort<>(Comparator.comparingDouble(HeadMaterialStats::miningSpeed), "Mining Speed", new Icon(2, 1)));
        add(HeadMaterialStats.class, new MaterialSort<>(Comparator.comparingDouble(HeadMaterialStats::attack), "Attack Damage", new Icon(4, 1)));
    }
}
