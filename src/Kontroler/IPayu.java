package Kontroler;

/** Port bramki płatniczej; implementacja PayU odpowiada, czy płatność się powiodła. */
public interface IPayu {
    boolean dokonajPlatnosci(String email);
}
