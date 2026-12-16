package es.prometeo.pmdm.ud3.p6;

/** Una foto de la galería: dirección web y descripción para el lector de pantalla. */
public class Foto {
    public final String url;
    public final String descripcion;

    public Foto(String url, String descripcion) {
        this.url = url;
        this.descripcion = descripcion;
    }
}
