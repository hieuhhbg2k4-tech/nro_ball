package com.dang.dragonboy.xu_ly_map;

public class MapDaNang extends MapCoBan {
    public final String tenMap;
    public final int planetId;

    public MapDaNang(int mapId, String tenMap, int planetId) {
        this.mapId = mapId;
        this.tenMap = tenMap;
        this.planetId = planetId;
    }

    @Override
    public void taiDuLieuMap() {
        danhSachDat.add(new HitboxDat(-70, -38, 2540, 175 + 38));
    }

    @Override
    public float getChieuRongMap() {
        return 2400f;
    }

    @Override
    public float getChieuCaoMap() {
        return 1000f;
    }
}

