import java.io.FileOutputStream;
import java.io.IOException;

public class TestFileGenerator {
    public static void main(String[] args) {
        // КОНТРОЛЬНЫЙ ПРИМЕР ГОСТ 34.12-2018 (Кузнечик)

        // 1. Ключ (Master Key)
        // 8899aabbccddeeff0011223344556677fedcba98765432100123456789abcdef
        byte[] key = {
                (byte)0x88, (byte)0x99, (byte)0xaa, (byte)0xbb, (byte)0xcc, (byte)0xdd, (byte)0xee, (byte)0xff,
                (byte)0x00, (byte)0x11, (byte)0x22, (byte)0x33, (byte)0x44, (byte)0x55, (byte)0x66, (byte)0x77,
                (byte)0xfe, (byte)0xdc, (byte)0xba, (byte)0x98, (byte)0x76, (byte)0x54, (byte)0x32, (byte)0x10,
                (byte)0x01, (byte)0x23, (byte)0x45, (byte)0x67, (byte)0x89, (byte)0xab, (byte)0xcd, (byte)0xef
        };

        // 2. Открытый текст (Plaintext)
        // 1122334455667700ffeeddccbbaa9988
        byte[] plaintext = {
                (byte)0x11, (byte)0x22, (byte)0x33, (byte)0x44, (byte)0x55, (byte)0x66, (byte)0x77, (byte)0x00,
                (byte)0xff, (byte)0xee, (byte)0xdd, (byte)0xcc, (byte)0xbb, (byte)0xaa, (byte)0x99, (byte)0x88
        };

        try {
            // Записываем файл ключа
            try (FileOutputStream fosKey = new FileOutputStream("test_key.txt")) {
                fosKey.write(key);
            }

            // Записываем файл с данными
            try (FileOutputStream fosInput = new FileOutputStream("test_input.txt")) {
                fosInput.write(plaintext);
            }

            System.out.println("Файлы успешно созданы в папке проекта!");
            System.out.println("1. test_key.txt (32 байта)");
            System.out.println("2. test_input.txt (16 байт)");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}