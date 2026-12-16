package smarthotel2.model;

import java.io.Serializable;

/**
 * Entitas tamu hotel.
 */
public class Tamu implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idTamu;
    private String nama;
    private String email;

    /** Konstruktor 2 parameter (untuk data sederhana / console). */
    public Tamu(String idTamu, String nama) {
        this(idTamu, nama, "-");
    }

    /** Konstruktor 3 parameter (untuk form FXML yang ada email). */
    public Tamu(String idTamu, String nama, String email) {
        if (idTamu == null || idTamu.trim().isEmpty()) {
            throw new IllegalArgumentException("ID tamu tidak boleh kosong.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tamu tidak boleh kosong.");
        }
        this.idTamu = idTamu.trim();
        this.nama = nama.trim();
        this.email = (email == null || email.trim().isEmpty()) ? "-" : email.trim();
    }

    public String getIdTamu() { return idTamu; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
}