package com.dang.dragonboy.giao_dien_trong;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.dang.dragonboy.giao_dien_ngoai.ManHinhSplash;
import com.dang.dragonboy.he_thong.Main;
import com.dang.dragonboy.he_thong.ThongTinChuyenMap;
import com.dang.dragonboy.hien_thi.QuanLyCamera;
import com.dang.dragonboy.hien_thi.VeHUD;
import com.dang.dragonboy.nhan_vat.MultiplayerRenderer;
import com.dang.dragonboy.nhan_vat.NhanVat;
import com.dang.dragonboy.xu_ly_map.MapDaNang;
import com.dang.dragonboy.xu_ly_map.npc.Npc;
import com.dang.dragonboy.xu_ly_map.npc.NpcOffset;
import com.dang.dragonboy.xu_ly_map.npc.NpcTaiAnh;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ManHinhMapDaNang implements Screen {
    public static class MapEntry {
        public int id;
        public String name;
        public int planetId;
        public boolean safeZone;
    }

    private static List<MapEntry> ALL_MAPS = null;

    public static List<MapEntry> getAllMaps() {
        if (ALL_MAPS != null) return ALL_MAPS;
        ALL_MAPS = new ArrayList<>();
        try {
            JsonValue root = new JsonReader().parse(Gdx.files.internal("all_maps.json"));
            for (JsonValue item : root) {
                MapEntry e = new MapEntry();
                e.id = item.getInt("id", 0);
                e.name = item.getString("name", "Map " + e.id);
                e.planetId = item.getInt("planetId", 0);
                e.safeZone = item.getBoolean("safeZone", false);
                ALL_MAPS.add(e);
            }
        } catch (Exception ignored) {}
        return ALL_MAPS;
    }

    private final Main game;
    private final int mapIndex;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final GlyphLayout layout;
    private final BitmapFont font;
    private final NhanVat nhanVat;
    private final VeHUD hud;
    private final QuanLyCamera camManager;
    private final MapDaNang map;
    private Texture bgGround, bgSky;
    private List<Npc> danhSachNpc;
    private Map<String, NpcTaiAnh> npcTaiAnhMap;
    private float thoiGianTichLuy = 0;
    private boolean showMapMenu = false;
    private int menuScroll = 0;

    public ManHinhMapDaNang(Main game, ThongTinChuyenMap thongtin, int mapIndex) {
        this.game = game;
        List<MapEntry> list = getAllMaps();
        if (list.isEmpty()) {
            this.mapIndex = 0;
            this.map = new MapDaNang(0, "Làng Aru", 0);
        } else {
            this.mapIndex = Math.max(0, Math.min(list.size() - 1, mapIndex));
            MapEntry e = list.get(this.mapIndex);
            this.map = new MapDaNang(e.id, e.name, e.planetId);
        }
        this.batch = new SpriteBatch();
        this.shapeRenderer = new ShapeRenderer();
        this.layout = new GlyphLayout();
        this.font = new BitmapFont();
        this.nhanVat = thongtin.nhanVat;
        this.hud = thongtin.hud;
        this.camManager = thongtin.camManager;
        this.hud.mapHienTai = this.map;
        this.nhanVat.datToaDo(120, 180);
        this.nhanVat.setDanhSachDat(this.map.LayDanhSachDat());
        this.nhanVat.setGioiHanToaDo(this.map.getChieuRongMap(), this.map.getChieuCaoMap(), -200, 0);
        this.map.khoiTao(() -> {
            this.danhSachNpc = map.LayDanhSachNpc();
            this.npcTaiAnhMap = map.getNpcTaiAnhMap();
            for (Npc npc : danhSachNpc) {
                NpcTaiAnh taiAnhNpc = npcTaiAnhMap.get(npc.getTen());
                NpcOffset offsetNpc = map.getNpcOffset(npc.getTen());
                npc.setNpcTaiAnh(taiAnhNpc);
                npc.setNpcOffset(offsetNpc);
                npc.setNhanVat(nhanVat);
            }
        });
    }

    @Override
    public void show() {
        bgGround = new Texture("map/traidat/lang_aru/maparu.png");
        bgSky = new Texture("map/traidat/lang_aru/maparusau.png");
    }

    @Override
    public void render(float delta) {
        thoiGianTichLuy += delta;
        Gdx.gl.glClearColor(0.08f, 0.14f, 0.28f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            showMapMenu = !showMapMenu;
        }
        if (showMapMenu) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) menuScroll = Math.min(getAllMaps().size() - 1, menuScroll + 1);
            if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) menuScroll = Math.max(0, menuScroll - 1);
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                ThongTinChuyenMap info = new ThongTinChuyenMap(hud.getDuLieuNguoiChoi(), nhanVat, "danang", hud, camManager, map, null);
                game.setScreen(new ManHinhSplash(game, new ManHinhMapDaNang(game, info, menuScroll)));
                return;
            }
        }

        nhanVat.capNhat();
        camManager.updateMainCamera(nhanVat.getX(), nhanVat.getY(), map.getChieuRongMap(), map.getChieuCaoMap(), 0, 38 + 96);
        camManager.viewport.apply();
        batch.setProjectionMatrix(camManager.camera.combined);

        batch.begin();
        batch.draw(bgSky, -96f, -38f, bgSky.getWidth() / 2f, bgSky.getHeight() / 2f);
        batch.draw(bgGround, -96f, -38f, bgGround.getWidth() / 2f, bgGround.getHeight() / 2f);
        if (danhSachNpc != null) {
            for (Npc npc : danhSachNpc) {
                npc.ve(batch, thoiGianTichLuy);
            }
            map.capNhatNpc();
        }
        MultiplayerRenderer.render(batch, thoiGianTichLuy, hud);
        nhanVat.ve(batch, thoiGianTichLuy);
        batch.end();

        // Edge portals to prev/next map across all 161 maps
        nhanVat.setGioiHanToaDo(map.getChieuRongMap(), map.getChieuCaoMap(), -200, 0);
        if (nhanVat.getX() < -40 && mapIndex > 0) {
            ThongTinChuyenMap info = new ThongTinChuyenMap(hud.getDuLieuNguoiChoi(), nhanVat, "danang", hud, camManager, map, null);
            game.setScreen(new ManHinhSplash(game, new ManHinhMapDaNang(game, info, mapIndex - 1)));
            return;
        }
        if (nhanVat.getX() > map.getChieuRongMap() - 40 && mapIndex < getAllMaps().size() - 1) {
            ThongTinChuyenMap info = new ThongTinChuyenMap(hud.getDuLieuNguoiChoi(), nhanVat, "danang", hud, camManager, map, null);
            game.setScreen(new ManHinhSplash(game, new ManHinhMapDaNang(game, info, mapIndex + 1)));
            return;
        }

        camManager.uiViewport.apply();
        batch.setProjectionMatrix(camManager.uiCamera.combined);
        batch.begin();
        hud.update(delta);
        hud.render(batch);
        font.draw(batch, "[M] All Maps (" + (mapIndex + 1) + "/" + getAllMaps().size() + "): " + map.tenMap, 18, 28);
        batch.end();

        if (showMapMenu) {
            shapeRenderer.setProjectionMatrix(camManager.uiCamera.combined);
            Gdx.gl.glEnable(GL20.GL_BLEND);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0f, 0f, 0f, 0.8f);
            shapeRenderer.rect(60, 60, 420, 360);
            shapeRenderer.end();
            batch.begin();
            List<MapEntry> list = getAllMaps();
            int start = Math.max(0, menuScroll - 5);
            for (int i = 0; i < 12 && start + i < list.size(); i++) {
                int idx = start + i;
                MapEntry e = list.get(idx);
                String line = (idx == menuScroll ? "> " : "  ") + e.id + ": " + e.name;
                font.draw(batch, line, 80, 395 - i * 26);
            }
            font.draw(batch, "Len/Xuong: Chon | Enter: Vao Map | M: Dong", 80, 82);
            batch.end();
        }
    }

    @Override public void resize(int w, int h) {
        camManager.viewport.update(w, h);
        camManager.uiViewport.update(w, h, true);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        if (bgGround != null) bgGround.dispose();
        if (bgSky != null) bgSky.dispose();
    }
}

