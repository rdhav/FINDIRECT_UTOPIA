package gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Perekam langkah animasi step-by-step untuk 6 algoritma sorting.
 * Setiap frame merepresentasikan satu aksi terpisah agar mudah dipahami.
 */
public class SortAnimator {

    public static final int MAX_FULL_ANIMATE = 25;
    public static final int SAMPLE_SIZE = 16;

    public enum AnimType {
        INFO,    // sorotan status / pivot / selesai putaran
        COMPARE, // membandingkan 2 baris (idxA & idxB)
        SWAP,    // mengangkat & menukar posisi idxA <-> idxB
        MOVE     // mengangkat baris idxA, menggeser baris antaranya, mendarat di idxB
    }

    public static class AnimFrame {
        public final AnimType type;
        public final Object[] beforeData;
        public final Object[] afterData;
        public final int idxA;
        public final int idxB;
        public final int pivot;
        public final boolean[] sorted;
        public final String keterangan;

        public AnimFrame(AnimType type, Object[] beforeData, Object[] afterData,
                int idxA, int idxB, int pivot, boolean[] sorted, String keterangan) {
            this.type = type;
            this.beforeData = beforeData;
            this.afterData = afterData;
            this.idxA = idxA;
            this.idxB = idxB;
            this.pivot = pivot;
            this.sorted = sorted;
            this.keterangan = keterangan;
        }
    }

    public static class RekamanAnimasi {
        public final List<AnimFrame> frames;
        public final boolean sampled;
        public final int totalAsli;

        public RekamanAnimasi(List<AnimFrame> frames, boolean sampled, int totalAsli) {
            this.frames = frames;
            this.sampled = sampled;
            this.totalAsli = totalAsli;
        }
    }

    public static <T> RekamanAnimasi rekam(String namaAlgoritma, T[] original, Comparator<? super T> cmp) {
        boolean sampled = original.length > MAX_FULL_ANIMATE;
        int len = sampled ? SAMPLE_SIZE : original.length;
        T[] a = Arrays.copyOf(original, len);

        List<AnimFrame> frames = new ArrayList<>();
        boolean[] sorted = new boolean[len];

        frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), -1, -1, -1, sorted.clone(),
                "Mulai " + namaAlgoritma + " Sort (" + len + " baris"
                        + (sampled ? " sampel dari " + original.length + " data" : "") + ")."));

        switch (namaAlgoritma) {
            case "Bubble":
                rekamBubble(a, cmp, frames, sorted);
                break;
            case "Selection":
                rekamSelection(a, cmp, frames, sorted);
                break;
            case "Insertion":
                rekamInsertion(a, cmp, frames, sorted);
                break;
            case "Shell":
                rekamShell(a, cmp, frames, sorted);
                break;
            case "Merge":
                rekamMerge(a, cmp, frames, sorted);
                break;
            case "Quick":
                rekamQuick(a, cmp, frames, sorted);
                break;
            default:
                break;
        }

        Arrays.fill(sorted, true);
        frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), -1, -1, -1, sorted.clone(),
                namaAlgoritma + " Sort selesai! Seluruh baris sudah terurut."));

        return new RekamanAnimasi(frames, sampled, original.length);
    }

    // 1. BUBBLE SORT (bandingkan bersebelahan -> angkat & pindah satu per satu)
    private static <T> void rekamBubble(T[] a, Comparator<? super T> cmp,
            List<AnimFrame> frames, boolean[] sorted) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 1; j < n - i; j++) {
                frames.add(new AnimFrame(AnimType.COMPARE, a.clone(), a.clone(), j - 1, j, -1, sorted.clone(),
                        String.format("[Putaran %d] Bandingkan baris %d dengan baris %d",
                                i + 1, j, j + 1)));
                if (cmp.compare(a[j - 1], a[j]) > 0) {
                    Object[] before = a.clone();
                    swap(a, j - 1, j);
                    swapped = true;
                    frames.add(new AnimFrame(AnimType.SWAP, before, a.clone(), j, j - 1, -1, sorted.clone(),
                            String.format("[Putaran %d] Angkat baris %d -> pindah ke posisi baris %d",
                                    i + 1, j + 1, j)));
                }
            }
            sorted[n - 1 - i] = true;
            frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), -1, -1, -1, sorted.clone(),
                    String.format("[Putaran %d selesai] Baris %d sudah di posisi akhirnya",
                            i + 1, n - i)));
            if (!swapped) {
                Arrays.fill(sorted, true);
                frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), -1, -1, -1, sorted.clone(),
                        "Tidak ada perpindahan lagi -> data sudah terurut!"));
                return;
            }
        }
        if (n > 0)
            sorted[0] = true;
    }

    // 2. SELECTION SORT (cari terkecil -> angkat & pindahkan ke posisi sorted)
    private static <T> void rekamSelection(T[] a, Comparator<? super T> cmp,
            List<AnimFrame> frames, boolean[] sorted) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            int min = i;
            frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), -1, -1, min, sorted.clone(),
                    String.format("[Langkah %d] Anggap baris %d sebagai kandidat terkecil",
                            i + 1, min + 1)));
            for (int j = i + 1; j < n; j++) {
                frames.add(new AnimFrame(AnimType.COMPARE, a.clone(), a.clone(), min, j, min, sorted.clone(),
                        String.format("[Cek] Bandingkan kandidat baris %d dengan baris %d",
                                min + 1, j + 1)));
                if (cmp.compare(a[j], a[min]) < 0) {
                    min = j;
                    frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), -1, -1, min, sorted.clone(),
                            String.format("[Kandidat Baru] Baris %d lebih kecil", min + 1)));
                }
            }
            if (min != i) {
                Object[] before = a.clone();
                swap(a, i, min);
                sorted[i] = true;
                frames.add(new AnimFrame(AnimType.SWAP, before, a.clone(), min, i, -1, sorted.clone(),
                        String.format("[Pindah] Angkat baris %d -> pindahkan ke baris %d",
                                min + 1, i + 1)));
            } else {
                sorted[i] = true;
                frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), -1, -1, -1, sorted.clone(),
                        String.format("Baris %d sudah terkecil -> tetap di baris %d", i + 1, i + 1)));
            }
        }
        if (n > 0)
            sorted[n - 1] = true;
    }

    // 3. INSERTION SORT (angkat 1 baris -> geser baris antaranya -> sisipkan ke posisi target)
    private static <T> void rekamInsertion(T[] a, Comparator<? super T> cmp,
            List<AnimFrame> frames, boolean[] sorted) {
        int n = a.length;
        if (n > 0)
            sorted[0] = true;
        for (int i = 1; i < n; i++) {
            T temp = a[i];
            int target = i;
            while (target > 0) {
                frames.add(new AnimFrame(AnimType.COMPARE, a.clone(), a.clone(), target - 1, i, i, sorted.clone(),
                        String.format("[Bandingkan] Cek baris %d (yang akan disisipkan) dengan baris %d",
                                i + 1, target)));
                if (cmp.compare(temp, a[target - 1]) < 0) {
                    target--;
                } else {
                    break;
                }
            }

            if (target != i) {
                Object[] before = a.clone();
                for (int k = i; k > target; k--) {
                    a[k] = a[k - 1];
                }
                a[target] = temp;
                sorted[i] = true;
                frames.add(new AnimFrame(AnimType.MOVE, before, a.clone(), i, target, -1, sorted.clone(),
                        String.format("[Angkat & Pindah] Angkat baris %d, geser baris %d..%d ke bawah, lalu taruh di baris %d",
                                i + 1, target + 1, i, target + 1)));
            } else {
                sorted[i] = true;
                frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), -1, -1, -1, sorted.clone(),
                        String.format("Baris %d sudah pada urutan yang sesuai", i + 1)));
            }
        }
    }

    // 4. SHELL SORT
    private static <T> void rekamShell(T[] a, Comparator<? super T> cmp,
            List<AnimFrame> frames, boolean[] sorted) {
        int n = a.length;
        int h = 1;
        while (h <= n / 3)
            h = h * 3 + 1;

        while (h > 0) {
            frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), -1, -1, -1, sorted.clone(),
                    String.format("[Gap h=%d] Mulai sort dengan jarak antarbaris %d", h, h)));
            for (int outer = h; outer < n; outer++) {
                T temp = a[outer];
                int inner = outer;
                while (inner >= h) {
                    frames.add(new AnimFrame(AnimType.COMPARE, a.clone(), a.clone(), inner - h, inner, outer, sorted.clone(),
                            String.format("[Gap h=%d] Bandingkan baris %d dengan baris %d",
                                    h, inner - h + 1, inner + 1)));
                    if (cmp.compare(a[inner - h], temp) > 0) {
                        Object[] before = a.clone();
                        swap(a, inner - h, inner);
                        frames.add(new AnimFrame(AnimType.SWAP, before, a.clone(), inner, inner - h, -1, sorted.clone(),
                                String.format("[Gap h=%d] Angkat baris %d -> pindah ke baris %d",
                                        h, inner + 1, inner - h + 1)));
                        inner -= h;
                    } else {
                        break;
                    }
                }
            }
            if (h == 1)
                Arrays.fill(sorted, true);
            h = (h - 1) / 3;
        }
    }

    // 5. MERGE SORT
    private static <T> void rekamMerge(T[] a, Comparator<? super T> cmp,
            List<AnimFrame> frames, boolean[] sorted) {
        if (a.length < 2)
            return;
        rekamMergeRec(a, 0, a.length - 1, cmp, frames, sorted);
    }

    private static <T> void rekamMergeRec(T[] a, int low, int high,
            Comparator<? super T> cmp, List<AnimFrame> frames, boolean[] sorted) {
        if (low >= high)
            return;
        int mid = (low + high) >>> 1;
        rekamMergeRec(a, low, mid, cmp, frames, sorted);
        rekamMergeRec(a, mid + 1, high, cmp, frames, sorted);

        int l = low;
        int r = mid + 1;
        int curMid = mid;
        boolean fullMerge = (low == 0 && high == a.length - 1);

        while (l <= curMid && r <= high) {
            frames.add(new AnimFrame(AnimType.COMPARE, a.clone(), a.clone(), l, r, -1, sorted.clone(),
                    String.format("[Merge %d..%d] Bandingkan baris %d (kiri) & baris %d (kanan)",
                            low + 1, high + 1, l + 1, r + 1)));
            if (cmp.compare(a[l], a[r]) <= 0) {
                if (fullMerge)
                    sorted[l] = true;
                l++;
            } else {
                Object[] before = a.clone();
                T val = a[r];
                for (int k = r; k > l; k--) {
                    a[k] = a[k - 1];
                }
                a[l] = val;
                if (fullMerge)
                    sorted[l] = true;
                frames.add(new AnimFrame(AnimType.MOVE, before, a.clone(), r, l, -1, sorted.clone(),
                        String.format("[Merge] Angkat baris %d -> pindahkan ke baris %d",
                                r + 1, l + 1)));
                l++;
                curMid++;
                r++;
            }
        }
        if (fullMerge) {
            for (int k = low; k <= high; k++)
                sorted[k] = true;
        }
    }

    // 6. QUICK SORT
    private static <T> void rekamQuick(T[] a, Comparator<? super T> cmp,
            List<AnimFrame> frames, boolean[] sorted) {
        rekamQuickRec(a, 0, a.length - 1, cmp, frames, sorted);
    }

    private static <T> void rekamQuickRec(T[] a, int low, int high,
            Comparator<? super T> cmp, List<AnimFrame> frames, boolean[] sorted) {
        if (high < low)
            return;
        if (high == low) {
            sorted[low] = true;
            return;
        }
        if (high - low == 1) {
            frames.add(new AnimFrame(AnimType.COMPARE, a.clone(), a.clone(), low, high, -1, sorted.clone(),
                    String.format("[2 Baris] Bandingkan baris %d & baris %d", low + 1, high + 1)));
            if (cmp.compare(a[low], a[high]) > 0) {
                Object[] before = a.clone();
                swap(a, low, high);
                sorted[low] = true;
                sorted[high] = true;
                frames.add(new AnimFrame(AnimType.SWAP, before, a.clone(), high, low, -1, sorted.clone(),
                        String.format("[Pindah] Angkat baris %d -> pindah ke baris %d",
                                high + 1, low + 1)));
            } else {
                sorted[low] = true;
                sorted[high] = true;
            }
            return;
        }

        int mid = (low + high) >>> 1;
        if (cmp.compare(a[mid], a[low]) < 0)
            swap(a, low, mid);
        if (cmp.compare(a[high], a[low]) < 0)
            swap(a, low, high);
        if (cmp.compare(a[high], a[mid]) < 0)
            swap(a, mid, high);

        Object[] beforeHidePivot = a.clone();
        swap(a, mid, high - 1);
        if (mid != high - 1) {
            frames.add(new AnimFrame(AnimType.SWAP, beforeHidePivot, a.clone(), mid, high - 1, high - 1, sorted.clone(),
                    String.format("[Pivot] Angkat pivot dari baris %d -> geser ke baris %d",
                            mid + 1, high)));
        }

        T pivot = a[high - 1];
        int i = low;
        int j = high - 1;
        while (true) {
            while (cmp.compare(a[++i], pivot) < 0) {
            }
            while (cmp.compare(a[--j], pivot) > 0) {
            }
            if (i >= j) {
                frames.add(new AnimFrame(AnimType.INFO, a.clone(), a.clone(), j, i, high - 1, sorted.clone(),
                        String.format("[Partisi Selesai] Penunjuk bersilangan di sekitar baris %d & %d",
                                i + 1, j + 1)));
                break;
            }
            frames.add(new AnimFrame(AnimType.COMPARE, a.clone(), a.clone(), i, j, high - 1, sorted.clone(),
                    String.format("[Partisi] Bandingkan baris %d & baris %d terhadap pivot",
                            i + 1, j + 1)));
            Object[] before = a.clone();
            swap(a, i, j);
            frames.add(new AnimFrame(AnimType.SWAP, before, a.clone(), j, i, high - 1, sorted.clone(),
                    String.format("[Partisi] Angkat baris %d -> pindah ke baris %d",
                            j + 1, i + 1)));
        }

        Object[] beforeRestore = a.clone();
        swap(a, i, high - 1);
        sorted[i] = true;
        if (i != high - 1) {
            frames.add(new AnimFrame(AnimType.SWAP, beforeRestore, a.clone(), high - 1, i, -1, sorted.clone(),
                    String.format("[Pivot Final] Angkat pivot dari baris %d -> mendarat di baris %d",
                            high, i + 1)));
        }

        rekamQuickRec(a, low, i - 1, cmp, frames, sorted);
        rekamQuickRec(a, i + 1, high, cmp, frames, sorted);
    }

    private static <T> void swap(T[] a, int i, int j) {
        T tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }
}