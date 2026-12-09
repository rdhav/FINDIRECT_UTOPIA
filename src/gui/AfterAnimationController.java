package gui;

import model.Transaksi;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Pengontrol pemutaran animasi 3D step-by-step pada tabel AFTER.
 * Memisahkan state timer, frame, dan tombol kontrol animasi dari MainFrame.
 */
public class AfterAnimationController {

    private static final int ANIM_TICK_MS = 16; // ~60 FPS

    private final AnimatedTable tblAfter;
    private final DataTableModel modelAfter;
    private final JLabel lblRingkasAfter;
    private final JComboBox<String> cbKecepatan;
    private final JButton btnJeda;
    private final JButton btnStep;
    private final JButton btnSkip;

    private Timer animTimer;
    private List<SortAnimator.AnimFrame> animFrames;
    private int animIdx = 0;
    private boolean animPaused = false;
    private double animProgress = 0.0;
    private SortAnimator.AnimFrame frameAktif = null;

    private Object[] dataSnapshot;
    private Object[] terurutAkhir;
    private String kolomAktif;
    private boolean arahTurun;
    private boolean revNoAngka;

    public AfterAnimationController(AnimatedTable tblAfter, DataTableModel modelAfter,
            JLabel lblRingkasAfter, JComboBox<String> cbKecepatan,
            JButton btnJeda, JButton btnStep, JButton btnSkip) {
        this.tblAfter = tblAfter;
        this.modelAfter = modelAfter;
        this.lblRingkasAfter = lblRingkasAfter;
        this.cbKecepatan = cbKecepatan;
        this.btnJeda = btnJeda;
        this.btnStep = btnStep;
        this.btnSkip = btnSkip;
        perbaruiTombol(false);
    }

    public SortAnimator.AnimFrame getFrameAktif() {
        return frameAktif;
    }

    public boolean hasSnapshot() {
        return terurutAkhir != null && dataSnapshot != null;
    }

    public void setSnapshot(Object[] dataSnapshot, Object[] terurutAkhir,
            String kolom, boolean turun, boolean revNoAngka) {
        this.dataSnapshot = dataSnapshot;
        this.terurutAkhir = terurutAkhir;
        this.kolomAktif = kolom;
        this.arahTurun = turun;
        this.revNoAngka = revNoAngka;
    }

    public void clearSnapshot() {
        this.dataSnapshot = null;
        this.terurutAkhir = null;
    }

    public void mulai(String namaAlgoritma) {
        hentikan();
        if (dataSnapshot == null || dataSnapshot.length == 0) {
            return;
        }

        SortAnimator.RekamanAnimasi rekaman = rekamAnimasi(namaAlgoritma);
        if (rekaman.frames.isEmpty()) {
            return;
        }

        animFrames = rekaman.frames;
        animIdx = 0;
        animPaused = false;
        perbaruiTombol(true);

        Object[] initialData = animFrames.get(0).afterData != null
                ? animFrames.get(0).afterData
                : animFrames.get(0).beforeData;
        modelAfter.setData(initialData, false);
        mulaiFrame(0);

        animTimer = new Timer(ANIM_TICK_MS, e -> onTick());
        animTimer.start();
    }

    private SortAnimator.RekamanAnimasi rekamAnimasi(String namaAlgoritma) {
        if (dataSnapshot instanceof Integer[]) {
            Integer[] angkaAsli = (Integer[]) dataSnapshot;
            if ("No".equals(kolomAktif)) {
                Integer[] idx = new Integer[angkaAsli.length];
                for (int i = 0; i < idx.length; i++) {
                    idx[i] = i;
                }
                Comparator<Integer> cmp = arahTurun ? Comparator.reverseOrder() : Comparator.naturalOrder();
                SortAnimator.RekamanAnimasi raw = SortAnimator.rekam(namaAlgoritma, idx, cmp);
                List<SortAnimator.AnimFrame> mapped = new ArrayList<>(raw.frames.size());
                for (SortAnimator.AnimFrame f : raw.frames) {
                    mapped.add(new SortAnimator.AnimFrame(
                            f.type,
                            mapAngka(f.beforeData, angkaAsli),
                            mapAngka(f.afterData, angkaAsli),
                            f.idxA, f.idxB, f.pivot, f.sorted, f.keterangan));
                }
                return new SortAnimator.RekamanAnimasi(mapped, raw.sampled, raw.totalAsli);
            }
            return SortAnimator.rekam(namaAlgoritma, angkaAsli,
                    SortComparatorFactory.comparatorAngka(kolomAktif, arahTurun));
        }
        return SortAnimator.rekam(namaAlgoritma, (Transaksi[]) dataSnapshot,
                SortComparatorFactory.comparatorTransaksi(kolomAktif, arahTurun));
    }

    private Integer[] mapAngka(Object[] srcIdx, Integer[] angkaAsli) {
        if (srcIdx == null) {
            return null;
        }
        Integer[] res = new Integer[srcIdx.length];
        for (int k = 0; k < srcIdx.length; k++) {
            res[k] = angkaAsli[(Integer) srcIdx[k]];
        }
        return res;
    }

    private void onTick() {
        if (animPaused || animFrames == null || frameAktif == null) {
            return;
        }

        boolean isMoveOrSwap = frameAktif.type == SortAnimator.AnimType.SWAP
                || frameAktif.type == SortAnimator.AnimType.MOVE;

        if (!isMoveOrSwap) {
            animProgress += (double) ANIM_TICK_MS / delayLangkahMs();
            if (animProgress >= 1.0) {
                langkahBerikutnya(false);
            }
            return;
        }

        double stepDelta = (double) ANIM_TICK_MS / durasiTransisiMs();
        animProgress = Math.min(1.0, animProgress + stepDelta);
        tblAfter.setMoveAnimation(frameAktif, animProgress);

        if (animProgress >= 1.0) {
            if (frameAktif.afterData != null) {
                modelAfter.updateRows(frameAktif.afterData, false);
            }
            tblAfter.clearMoveAnimation();
            animIdx++;
            if (animIdx < animFrames.size()) {
                mulaiFrame(animIdx);
            } else {
                selesaikan();
            }
        }
    }

    private void mulaiFrame(int idx) {
        if (animFrames == null || idx < 0 || idx >= animFrames.size()) {
            return;
        }
        frameAktif = animFrames.get(idx);
        animProgress = 0.0;

        Object[] tampil = frameAktif.beforeData != null ? frameAktif.beforeData : frameAktif.afterData;
        if (tampil != null) {
            modelAfter.updateRows(tampil, false);
        }

        lblRingkasAfter.setText(String.format("Langkah %d/%d  •  %s",
                idx + 1, animFrames.size(), frameAktif.keterangan));

        int fokus = frameAktif.idxA >= 0 ? frameAktif.idxA
                : (frameAktif.idxB >= 0 ? frameAktif.idxB : frameAktif.pivot);
        if (fokus >= 0 && fokus < tblAfter.getRowCount()) {
            Rectangle rect = tblAfter.getCellRect(fokus, 0, true);
            tblAfter.scrollRectToVisible(rect);
        }

        if (frameAktif.type == SortAnimator.AnimType.SWAP || frameAktif.type == SortAnimator.AnimType.MOVE) {
            tblAfter.setMoveAnimation(frameAktif, 0.0);
        } else {
            tblAfter.clearMoveAnimation();
        }
        tblAfter.repaint();
    }

    public void selesaikan() {
        hentikan();
        if (terurutAkhir != null) {
            modelAfter.setData(terurutAkhir, revNoAngka);
            String ringkas = SortComparatorFactory.ringkasAfter(terurutAkhir);
            lblRingkasAfter.setText(ringkas.trim().isEmpty()
                    ? "✓ Animasi selesai"
                    : "✓ Animasi selesai  •  " + ringkas);
        }
    }

    public void hentikan() {
        if (animTimer != null) {
            animTimer.stop();
            animTimer = null;
        }
        frameAktif = null;
        animFrames = null;
        animPaused = false;
        animProgress = 0.0;
        perbaruiTombol(false);
        if (tblAfter != null) {
            tblAfter.clearMoveAnimation();
            tblAfter.repaint();
        }
    }

    public void toggleJeda() {
        if (animFrames == null) {
            return;
        }
        animPaused = !animPaused;
        perbaruiTombol(true);
    }

    public void langkahManual() {
        langkahBerikutnya(true);
    }

    private void langkahBerikutnya(boolean autoPause) {
        if (animFrames == null) {
            return;
        }
        if (autoPause && !animPaused) {
            animPaused = true;
            perbaruiTombol(true);
        }
        if (frameAktif != null && frameAktif.afterData != null) {
            modelAfter.updateRows(frameAktif.afterData, false);
        }
        tblAfter.clearMoveAnimation();
        animIdx++;
        if (animIdx < animFrames.size()) {
            mulaiFrame(animIdx);
        } else {
            selesaikan();
        }
    }

    private int delayLangkahMs() {
        switch (cbKecepatan.getSelectedIndex()) {
            case 0:
                return 850; // Lambat
            case 2:
                return 220; // Cepat
            default:
                return 480; // Sedang
        }
    }

    private int durasiTransisiMs() {
        switch (cbKecepatan.getSelectedIndex()) {
            case 0:
                return 900; // Lambat
            case 2:
                return 320; // Cepat
            default:
                return 550; // Sedang
        }
    }

    private void perbaruiTombol(boolean aktif) {
        btnJeda.setEnabled(aktif);
        btnStep.setEnabled(aktif);
        btnSkip.setEnabled(aktif);
        btnJeda.setText(animPaused ? "Lanjut" : "Jeda");
    }
}