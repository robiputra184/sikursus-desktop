package model;

/** Satu pilihan pada ComboBox Peserta/Pendaftaran. */
public class PilihanPendaftaran {

    private final int idPendaftaran;
    private final String label;

    public PilihanPendaftaran(int idPendaftaran, String label) {
        this.idPendaftaran = idPendaftaran;
        this.label = label;
    }

    public int getIdPendaftaran() {
        return idPendaftaran;
    }

    @Override
    public String toString() {
        return label;
    }
}
