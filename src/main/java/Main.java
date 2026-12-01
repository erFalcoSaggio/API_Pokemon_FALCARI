import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

import static java.lang.IO.println;
import static java.lang.IO.readln;

void main() {
    PokemonDb db;
    try {
        db = new PokemonDb();
    } catch (SQLException e) {
        System.err.println("Impossibile inizializzare il database: " + e.getMessage());
        return;
    }

    API api = new API();

    while (true) {
        String input = readln("Inserire nome o id del Pokemon (o 'esci'): ");
        if (input == null || input.trim().equalsIgnoreCase("esci")) {
            break;
        }
        if (input.isBlank()) {
            continue;
        }

        try {
            //controlla prima nel database locale per evitare chiamate di rete superflue
            Optional<Pokemon> cached = db.find(input);
            if (cached.isPresent()) {
                println("[DB] " + cached.get());
                continue;
            }

            //se assente interroga pokeapi e salva il risultato in sqlite
            Pokemon pokemon = api.getPokemon(input);
            db.save(pokemon);
            println("[API] " + pokemon);
        } catch (IllegalArgumentException | IOException | InterruptedException | SQLException e) {
            System.err.println("Errore: " + e.getMessage());
        }
    }
}
