import java.util.*;
import java.util.stream.Collectors;

// Interfaz funcional para las reglas de daño
@FunctionalInterface
interface DamageRule {
    int apply(int baseDamage);
}

// Excepciones personalizadas
class InvalidChoiceException extends RuntimeException {
    public InvalidChoiceException(String message) {
        super(message);
    }
}

class AttackMissedException extends Exception {
    public AttackMissedException(String message) {
        super(message);
    }
}

// Clase para los ataques
class Attack {
    private String name;
    private int baseDamage;
    private double accuracy;
    private DamageRule damageRule;

    public Attack(String name, int baseDamage, double accuracy, DamageRule damageRule) {
        this.name = name;
        this.baseDamage = baseDamage;
        this.accuracy = accuracy;
        this.damageRule = damageRule;
    }

    public int calculateDamage() {
        return damageRule.apply(baseDamage);
    }

    public String getName() { return name; }
    public int getBaseDamage() { return baseDamage; }
    public double getAccuracy() { return accuracy; }
}

// Clase abstracta Pokemon
abstract class Pokemon {
    protected String name;
    protected int maxHp;
    protected int currentHp;
    protected String type;
    protected List<Attack> attacks;

    public Pokemon(String name, int maxHp, String type) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.type = type;
        this.attacks = new ArrayList<>();
        initializeAttacks();
    }

    protected abstract void initializeAttacks();

    public void attack(Pokemon target, int attackIndex) throws AttackMissedException {
        if (attackIndex < 0 || attackIndex >= attacks.size()) {
            throw new InvalidChoiceException("Índice de ataque inválido: " + attackIndex);
        }

        Attack attack = attacks.get(attackIndex);
        if (Math.random() > attack.getAccuracy()) {
            throw new AttackMissedException(name + " falló el ataque " + attack.getName());
        }

        int damage = attack.calculateDamage();
        target.takeDamage(damage);
    }

    public void takeDamage(int damage) {
        currentHp = Math.max(0, currentHp - damage);
    }

    public boolean isFainted() {
        return currentHp <= 0;
    }

    public String getName() { return name; }
    public int getMaxHp() { return maxHp; }
    public int getCurrentHp() { return currentHp; }
    public String getType() { return type; }
    public List<Attack> getAttacks() { return attacks; }

    @Override
    public String toString() {
        return name + " (" + type + ") HP: " + currentHp + "/" + maxHp;
    }
}

// Pokemon concretos
class Charmander extends Pokemon {
    public Charmander() {
        super("Charmander", 100, "fuego");
    }

    @Override
    protected void initializeAttacks() {
        attacks.add(new Attack("Llamarada", 30, 0.8, base -> base + 10));
        attacks.add(new Attack("Arañazo", 20, 0.9, base -> base));
        attacks.add(new Attack("Giro Fuego", 25, 0.85, base -> base + 5));
        attacks.add(new Attack("Ascuas", 15, 0.95, base -> base - 5));
    }
}

class Squirtle extends Pokemon {
    public Squirtle() {
        super("Squirtle", 110, "agua");
    }

    @Override
    protected void initializeAttacks() {
        attacks.add(new Attack("Pistola Agua", 25, 0.85, base -> base + 8));
        attacks.add(new Attack("Burbuja", 20, 0.9, base -> base));
        attacks.add(new Attack("Hidro Bomb", 35, 0.7, base -> base + 15));
        attacks.add(new Attack("Placaje", 15, 0.95, base -> base - 3));
    }
}

class Bulbasaur extends Pokemon {
    public Bulbasaur() {
        super("Bulbasaur", 120, "planta");
    }

    @Override
    protected void initializeAttacks() {
        attacks.add(new Attack("Latigo Cepa", 22, 0.88, base -> base + 7));
        attacks.add(new Attack("Drenadoras", 18, 0.92, base -> base));
        attacks.add(new Attack("Rayo Solar", 40, 0.6, base -> base + 20));
        attacks.add(new Attack("Hoja Afilada", 28, 0.75, base -> base + 12));
    }
}

class Pikachu extends Pokemon {
    public Pikachu() {
        super("Pikachu", 90, "electrico");
    }

    @Override
    protected void initializeAttacks() {
        attacks.add(new Attack("Impactrueno", 28, 0.82, base -> base + 9));
        attacks.add(new Attack("Bola Voltio", 23, 0.87, base -> base + 4));
        attacks.add(new Attack("Rayo", 35, 0.7, base -> base + 18));
        attacks.add(new Attack("Ataque Rápido", 12, 0.98, base -> base - 2));
    }
}

// Clase para el registro de batalla
class BattleLog {
    private List<String> events;
    private List<Integer> damageDealt;

    public BattleLog() {
        this.events = new ArrayList<>();
        this.damageDealt = new ArrayList<>();
    }

    public void addEvent(String event) {
        events.add(event);
        System.out.println(event);
    }

    public void addDamage(int damage) {
        damageDealt.add(damage);
    }

    public List<String> getEvents() { return events; }
    public List<Integer> getDamageDealt() { return damageDealt; }
}

// Clase principal del juego
public class PokemonGame {
    private static Scanner scanner = new Scanner(System.in);
    private static BattleLog battleLog = new BattleLog();
    private static Map<String, Pokemon> pokedex = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("=== BATALLA POKÉMON ===");
        System.out.print("Ingresa tu nombre y apellido: ");
        String playerName = scanner.nextLine();

        initializePokedex();

        try {
            Pokemon playerPokemon = selectPokemon();
            Pokemon cpuPokemon = selectRandomPokemon(playerPokemon);

            battleLog.addEvent("\n¡Comienza la batalla!");
            battleLog.addEvent(playerName + " elige a " + playerPokemon.getName());
            battleLog.addEvent("La CPU elige a " + cpuPokemon.getName());

            battle(playerName, playerPokemon, cpuPokemon);

        } catch (InvalidChoiceException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    private static void initializePokedex() {
        pokedex.put("1", new Charmander());
        pokedex.put("2", new Squirtle());
        pokedex.put("3", new Bulbasaur());
        pokedex.put("4", new Pikachu());
    }

    private static Pokemon selectPokemon() {
        System.out.println("\nSelecciona tu Pokémon:");
        pokedex.forEach((key, pokemon) -> {
            System.out.println(key + ". " + pokemon.getName() + " - " + pokemon.getType());
        });

        while (true) {
            System.out.print("Elige (1-4): ");
            String choice = scanner.nextLine();

            if (!pokedex.containsKey(choice)) {
                throw new InvalidChoiceException("Opción inválida: " + choice);
            }

            return pokedex.get(choice);
        }
    }

    private static Pokemon selectRandomPokemon(Pokemon playerPokemon) {
        List<Pokemon> availablePokemon = pokedex.values().stream()
                .filter(p -> !p.getName().equals(playerPokemon.getName()))
                .collect(Collectors.toList());

        Random random = new Random();
        return availablePokemon.get(random.nextInt(availablePokemon.size()));
    }

    private static void battle(String playerName, Pokemon player, Pokemon cpu) {
        boolean playerTurn = true;
        int turn = 1;

        while (!player.isFainted() && !cpu.isFainted()) {
            battleLog.addEvent("\n--- Turno " + turn + " ---");

            if (playerTurn) {
                playerTurn(playerName, player, cpu);
            } else {
                cpuTurn(cpu, player);
            }

            playerTurn = !playerTurn;
            turn++;

            battleLog.addEvent("HP " + player.getName() + ": " + player.getCurrentHp());
            battleLog.addEvent("HP " + cpu.getName() + ": " + cpu.getCurrentHp());

            // Pequeña pausa para mejor legibilidad
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                // Continuar sin pausa si hay error
            }
        }

        showResults(playerName, player, cpu);
    }

    private static void playerTurn(String playerName, Pokemon player, Pokemon target) {
        battleLog.addEvent("\nTurno de " + playerName);
        showAttacks(player);

        int attackIndex = getPlayerAttackChoice(player);

        try {
            player.attack(target, attackIndex);
            Attack attack = player.getAttacks().get(attackIndex);
            int damage = attack.calculateDamage();
            battleLog.addEvent(player.getName() + " usa " + attack.getName() + " y hace " + damage + " de daño!");
            battleLog.addDamage(damage);

        } catch (AttackMissedException e) {
            battleLog.addEvent(e.getMessage());
        }
    }

    private static void showAttacks(Pokemon pokemon) {
        System.out.println("Ataques de " + pokemon.getName() + ":");

        List<Attack> sortedAttacks = pokemon.getAttacks().stream()
                .sorted((a1, a2) -> Double.compare(a2.getAccuracy(), a1.getAccuracy()))
                .collect(Collectors.toList());

        for (int i = 0; i < sortedAttacks.size(); i++) {
            Attack attack = sortedAttacks.get(i);
            System.out.println((i + 1) + ". " + attack.getName() +
                    " (Daño: " + attack.calculateDamage() +
                    ", Precisión: " + (int)(attack.getAccuracy() * 100) + "%)");
        }
    }

    private static int getPlayerAttackChoice(Pokemon player) {
        while (true) {
            System.out.print("Elige ataque (1-" + player.getAttacks().size() + "): ");
            try {
                int choice = Integer.parseInt(scanner.nextLine()) - 1;
                if (choice < 0 || choice >= player.getAttacks().size()) {
                    throw new InvalidChoiceException("Ataque inválido");
                }
                return choice;
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingresa un número válido");
            } catch (InvalidChoiceException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void cpuTurn(Pokemon cpu, Pokemon target) {
        battleLog.addEvent("\nTurno de la CPU");

        Attack bestAttack = cpu.getAttacks().stream()
                .max(Comparator.comparingDouble(Attack::getAccuracy))
                .orElse(cpu.getAttacks().get(0));

        int attackIndex = cpu.getAttacks().indexOf(bestAttack);

        try {
            cpu.attack(target, attackIndex);
            int damage = bestAttack.calculateDamage();
            battleLog.addEvent(cpu.getName() + " usa " + bestAttack.getName() + " y hace " + damage + " de daño!");
            battleLog.addDamage(damage);

        } catch (AttackMissedException e) {
            battleLog.addEvent(e.getMessage());
        }
    }

    private static void showResults(String playerName, Pokemon player, Pokemon cpu) {
        battleLog.addEvent("\n=== FIN DE LA BATALLA ===");

        if (player.isFainted() && cpu.isFainted()) {
            battleLog.addEvent("¡Empate!");
        } else if (player.isFainted()) {
            battleLog.addEvent("¡" + cpu.getName() + " de la CPU gana!");
        } else {
            battleLog.addEvent("¡" + playerName + " gana con " + player.getName() + "!");
        }

        showBattleStatistics();
    }

    private static void showBattleStatistics() {
        List<Integer> damageList = battleLog.getDamageDealt();

        if (damageList.isEmpty()) {
            System.out.println("No hay datos de daño para mostrar estadísticas");
            return;
        }

        System.out.println("\n=== ESTADÍSTICAS DE BATALLA ===");

        // Top 3 golpes más fuertes
        List<Integer> topHits = damageList.stream()
                .sorted(Comparator.reverseOrder())
                .limit(3)
                .collect(Collectors.toList());

        System.out.println("Top 3 golpes más fuertes: " + topHits);

        // Promedio de daño
        double averageDamage = damageList.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
        System.out.println("Promedio de daño: " + String.format("%.2f", averageDamage));

        // Total de golpes
        long totalHits = damageList.stream().count();
        System.out.println("Total de golpes conectados: " + totalHits);

        // Contar eventos por tipo
        Map<String, Long> eventCounts = battleLog.getEvents().stream()
                .filter(event -> event.contains("usa") || event.contains("falló"))
                .collect(Collectors.groupingBy(
                        event -> event.contains("falló") ? "Fallos" : "Aciertos",
                        Collectors.counting()
                ));

        System.out.println("Aciertos: " + eventCounts.getOrDefault("Aciertos", 0L));
        System.out.println("Fallos: " + eventCounts.getOrDefault("Fallos", 0L));

        // Pokémon más dañino
        Optional<Map.Entry<String, Long>> mostDamage = battleLog.getEvents().stream()
                .filter(event -> event.contains("usa") && event.contains("de daño"))
                .collect(Collectors.groupingBy(
                        event -> event.split(" ")[0], // Nombre del Pokémon
                        Collectors.counting()
                ))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue());

        if (mostDamage.isPresent()) {
            System.out.println("Pokémon más activo: " + mostDamage.get().getKey() +
                    " con " + mostDamage.get().getValue() + " ataques");
        }
    }
}