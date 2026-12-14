package api;

import java.util.Optional;

/** Порт к RAWG: поиск игры по названию. */
public interface RawgCatalog {
    Optional<RawgGameDetails> findByName(String title);
}
