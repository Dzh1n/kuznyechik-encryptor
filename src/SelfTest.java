import java.awt.GraphicsEnvironment;
import java.nio.file.*;
import java.util.*;

public class SelfTest {
    static int pass = 0, fail = 0;

    static byte[] h(String s) {
        byte[] b = new byte[s.length() / 2];
        for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16);
        return b;
    }

    static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x & 0xFF));
        return sb.toString();
    }

    static void check(String name, boolean ok) { check(name, ok, ""); }

    static void check(String name, boolean ok, String detail) {
        System.out.println((ok ? "PASS " : "FAIL ") + name + (detail.isEmpty() ? "" : "  [" + detail + "]"));
        if (ok) pass++; else fail++;
    }

    public static void main(String[] args) throws Exception {
        // --- Контрольный пример из ГОСТ 34.12-2018 ---
        byte[] key_1 = h("8899aabbccddeeff0011223344556677");
        byte[] key_2 = h("fedcba98765432100123456789abcdef");
        byte[] a = h("1122334455667700ffeeddccbbaa9988");
        byte[] e = h("7f679d90bebc24305a468d42b9d4edcd");
        String[] roundKeys = {
                "8899aabbccddeeff0011223344556677", "fedcba98765432100123456789abcdef",
                "db31485315694343228d6aef8cc78c44", "3d4553d8e9cfec6815ebadc40a9ffd04",
                "57646468c44a5e28d3e59246f429f1ac", "bd079435165c6432b532e82834da581b",
                "51e640757e8745de705727265a0098b1", "5a7925017b9fdd3ed72a91a22286f984",
                "bb44e25378c73123a5f32f73cdb6e517", "72e9dd7416bcf45b755dbaa88e4a4043"};
        KUZ_Algoritm.GOST_Kuz_Expand_Key(key_1, key_2);
        int keysOk = 0;
        for (int i = 0; i < roundKeys.length; i++) {
            if (roundKeys[i].equals(hex(KUZ_Algoritm.iter_key[i]))) keysOk++;
        }
        check("Раундовые ключи K1..K10", keysOk == roundKeys.length, keysOk + "/" + roundKeys.length);
        check("E(K, a) из контрольного примера", hex(e).equals(hex(KUZ_Algoritm.GOST_Kuz_Encript(a))));
        check("D(K, e) возвращает a", hex(a).equals(hex(KUZ_Algoritm.GOST_Kuz_Decript(e))));

        // --- Round-trip файлов ---
        Path dir = Files.createTempDirectory("kuz_selftest");
        Random rnd = new Random(42);
        byte[] key = new byte[32];
        rnd.nextBytes(key);
        Path keyFile = dir.resolve("key.bin");
        Files.write(keyFile, key);
        int[] sizes = {0, 1, 15, 16, 17, 31, 32, 33, 1000, 65537, 1 << 20};
        int filesOk = 0;
        for (int size : sizes) {
            byte[] data = new byte[size];
            rnd.nextBytes(data);
            Path in = dir.resolve("in_" + size + ".bin");
            Path enc = dir.resolve("enc_" + size + ".txt");
            Path dec = dir.resolve("dec_" + size + ".bin");
            Files.write(in, data);
            KUZ_Algoritm.readBytesForKey(keyFile.toString());
            KUZ_Algoritm.readBytesFromFile(in.toString(), enc.toString(), "E");
            KUZ_Algoritm.readBytesForKey(keyFile.toString());
            KUZ_Algoritm.readBytesFromFile(enc.toString(), dec.toString(), "D");
            if (Arrays.equals(data, Files.readAllBytes(dec))) filesOk++;
            Files.deleteIfExists(in);
            Files.deleteIfExists(enc);
            Files.deleteIfExists(dec);
        }
        check("Round-trip файлов (" + sizes.length + " размеров, до 1 МиБ)", filesOk == sizes.length, filesOk + "/" + sizes.length);

        // --- Короткий ключ ---
        if (GraphicsEnvironment.isHeadless()) {
            Path shortKey = dir.resolve("short.bin");
            Files.write(shortKey, new byte[16]);
            boolean rejected = false;
            try {
                rejected = !KUZ_Algoritm.readBytesForKey(shortKey.toString());
            } catch (java.awt.HeadlessException expected) {
                rejected = true;
            }
            check("Файл ключа короче 32 байт отклоняется", rejected);
        }

        Files.deleteIfExists(keyFile);
        Files.deleteIfExists(dir.resolve("short.bin"));
        Files.deleteIfExists(dir);
        System.out.println("RESULT pass=" + pass + " fail=" + fail);
        System.exit(fail == 0 ? 0 : 1);
    }
}
