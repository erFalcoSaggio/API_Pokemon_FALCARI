import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Optional;

public class PokemonDb {
    private static final String DEFAULT_URL = "jdbc:sqlite:pokemon.db";
    private final String url;

    public PokemonDb() throws SQLException {
        this(DEFAULT_URL);
    }

    public PokemonDb(String url) throws SQLException {
        this.url = url;
        initTable();
    }

    //crea la tabella pokemon se non esiste ancora
    private void initTable() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS pokemon (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL UNIQUE,
                    type1 TEXT NOT NULL,
                    type2 TEXT
                )
                """;
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    //cerca un pokemon nel database tramite id numerico oppure nome
    public Optional<Pokemon> find(String query) throws SQLException {
        if (query == null || query.isBlank()) {
            return Optional.empty();
        }

        String clean = query.trim().toLowerCase();
        Integer id = parseIdOrNull(clean);
        String sql = id != null
                ? "SELECT id, name, type1, type2 FROM pokemon WHERE id = ?"
                : "SELECT id, name, type1, type2 FROM pokemon WHERE LOWER(name) = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (id != null) {
                ps.setInt(1, id);
            } else {
                ps.setString(1, clean);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Pokemon(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("type1"),
                            rs.getString("type2")
                    ));
                }
            }
        }
        return Optional.empty();
    }

    //salva id, nome, tipo 1 ed eventuale tipo 2 nella tabella
    public void save(Pokemon pokemon) throws SQLException {
        String sql = "INSERT OR IGNORE INTO pokemon (id, name, type1, type2) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pokemon.id());
            ps.setString(2, pokemon.name().toLowerCase());
            ps.setString(3, pokemon.type1());
            if (pokemon.type2() != null && !pokemon.type2().isBlank()) {
                ps.setString(4, pokemon.type2());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.executeUpdate();
        }
    }

    private Integer parseIdOrNull(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
