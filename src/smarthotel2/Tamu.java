package smarthotel2;

import java.io.Serializable;

public class Tamu implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idTamu;
    private String nama;
    private String email;

    public Tamu(String idTamu, String nama) {
        this(idTamu, nama, "");
    }

    public Tamu(String idTamu, String nama, String email) {
        this.idTamu = idTamu;
        this.nama = nama;
        this.email = email;
    }

    public String getIdTamu() {
        return idTamu;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return email == null ? "" : email;
    }
}
