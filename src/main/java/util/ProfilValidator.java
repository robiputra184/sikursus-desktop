package util;

import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * Validasi input fitur Profil Saya. Mengembalikan pesan error,
 * atau null jika input valid.
 */
public final class ProfilValidator {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NO_HP =
            Pattern.compile("^\\+?[0-9]{8,15}$");

    private ProfilValidator() {
    }

    public static String validasiProfil(String nama, String email, String noHp) {
        if (nama == null || nama.trim().isEmpty()) {
            return "Nama lengkap wajib diisi.";
        }
        if (nama.trim().length() > 100) {
            return "Nama lengkap maksimal 100 karakter.";
        }
        if (email != null && !email.trim().isEmpty()
                && !EMAIL.matcher(email.trim()).matches()) {
            return "Format email tidak valid. Contoh: operator@gmail.com";
        }
        if (noHp != null && !noHp.trim().isEmpty()
                && !NO_HP.matcher(noHp.trim()).matches()) {
            return "Nomor HP harus berupa angka 8-15 digit. Contoh: 08123456789";
        }
        return null;
    }

    /**
     * Dipanggil SETELAH password lama terbukti benar.
     * Menolak: password baru kosong, konfirmasi tidak sama,
     * dan password baru sama dengan password lama.
     */
    public static String validasiPasswordBaru(char[] lama, char[] baru,
            char[] konfirmasi) {
        if (kosong(baru)) {
            return "Password baru tidak boleh kosong.";
        }
        if (!Arrays.equals(baru, konfirmasi)) {
            return "Konfirmasi password baru tidak sama.";
        }
        if (Arrays.equals(baru, lama)) {
            return "Password baru tidak boleh sama dengan password lama.";
        }
        return null;
    }

    private static boolean kosong(char[] c) {
        if (c == null) {
            return true;
        }
        for (char ch : c) {
            if (!Character.isWhitespace(ch)) {
                return false;
            }
        }
        return true;
    }
}
