package Kontroler;

/** Zachowanie dawnej nazwy interfejsu dla zgodności z istniejącym kodem. */
public interface IZamowienie extends IZamowanie {
	default int wez() { return wezId(); }
	default void operation() { }
	default double wezLacznaKwote() { return wezLacznaKwotee(); }
}
