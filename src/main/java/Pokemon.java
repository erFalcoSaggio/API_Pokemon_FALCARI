public record Pokemon(int id, String name, String type1, String type2) {
    @Override
    public String toString() {
        //evita di stampare null quando il pokemon ha un solo tipo
        if (type2 == null || type2.isBlank()) {
            return String.format("#%d %s (%s)", id, name, type1);
        }
        return String.format("#%d %s (%s / %s)", id, name, type1, type2);
    }
}
