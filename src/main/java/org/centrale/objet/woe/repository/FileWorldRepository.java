package org.centrale.objet.woe.repository;

import org.centrale.objet.woe.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileWorldRepository implements WorldRepository {
    private final Path savePath;

    public FileWorldRepository(Path savePath) {
        this.savePath = savePath;
    }

    @Override
    public void save(World world) throws IOException {
        Files.createDirectories(savePath.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(savePath, StandardCharsets.UTF_8)) {
            writer.write("WORLD;" + world.getWidth() + ";" + world.getHeight());
            writer.newLine();
            writeEntity(writer, "PLAYER", world.getPlayer());
            for (Personnage npc : world.getNpcs()) {
                writeEntity(writer, "NPC", npc);
            }
            for (Monstre monster : world.getMonsters()) {
                writeEntity(writer, "MONSTER", monster);
            }
            for (Objet object : world.getObjects()) {
                writeObject(writer, object);
            }
        }
    }

    @Override
    public World load() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(savePath, StandardCharsets.UTF_8)) {
            String worldLine = requireLine(reader, "WORLD");
            String[] worldParts = worldLine.split(";");
            int width = Integer.parseInt(worldParts[1]);
            int height = Integer.parseInt(worldParts[2]);

            String playerLine = requireLine(reader, "PLAYER");
            Personnage player = readPersonnage(playerLine);
            World world = new World(width, height, player);

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                switch (parts[0]) {
                    case "NPC":
                        world.addNpc(readPersonnage(line));
                        break;
                    case "MONSTER":
                        world.addMonster(readMonster(line));
                        break;
                    case "OBJECT":
                        world.addObject(readObject(line));
                        break;
                    default:
                        throw new IOException("Ligne inconnue : " + line);
                }
            }
            return world;
        }
    }

    private static String requireLine(BufferedReader reader, String expectedPrefix) throws IOException {
        String line = reader.readLine();
        if (line == null || !line.startsWith(expectedPrefix + ";")) {
            throw new IOException("Fichier invalide : ligne " + expectedPrefix + " attendue.");
        }
        return line;
    }

    private static void writeEntity(BufferedWriter writer, String category, Creature creature) throws IOException {
        String extraName = creature.getDisplayName();
        int maxDistance = 1;
        int arrows = 0;
        if (creature instanceof Personnage) {
            Personnage p = (Personnage) creature;
            extraName = escape(p.getName());
            maxDistance = p.getMaxAttackDistance();
        }
        if (creature instanceof Archer) {
            Archer a = (Archer) creature;
            arrows = a.getArrows();
        }
        writer.write(String.join(";",
                category,
                creature.getType(),
                extraName,
                String.valueOf(creature.getHealthPoints()),
                String.valueOf(creature.getAttackDamage()),
                String.valueOf(creature.getParryPoints()),
                String.valueOf(creature.getAttackProbability()),
                String.valueOf(creature.getParryProbability()),
                String.valueOf(maxDistance),
                String.valueOf(creature.getPosition().getX()),
                String.valueOf(creature.getPosition().getY()),
                String.valueOf(arrows)
        ));
        writer.newLine();
    }

    private static void writeObject(BufferedWriter writer, Objet object) throws IOException {
        String value = "0";
        String available = "true";
        if (object instanceof PotionSoin) {
            PotionSoin potion = (PotionSoin) object;
            value = String.valueOf(potion.getHealingPoints());
            available = String.valueOf(potion.isAvailable());
        } else if (object instanceof Epee) {
            Epee epee = (Epee) object;
            value = String.valueOf(epee.getDamageBonus());
        }
        writer.write(String.join(";",
                "OBJECT",
                object.getType(),
                String.valueOf(object.getPosition().getX()),
                String.valueOf(object.getPosition().getY()),
                value,
                available
        ));
        writer.newLine();
    }

    private static Personnage readPersonnage(String line) throws IOException {
        String[] p = line.split(";");
        String type = p[1];
        String name = unescape(p[2]);
        int health = Integer.parseInt(p[3]);
        int attack = Integer.parseInt(p[4]);
        int parry = Integer.parseInt(p[5]);
        int attackProbability = Integer.parseInt(p[6]);
        int parryProbability = Integer.parseInt(p[7]);
        int maxDistance = Integer.parseInt(p[8]);
        Point2D position = new Point2D(Integer.parseInt(p[9]), Integer.parseInt(p[10]));
        int arrows = Integer.parseInt(p[11]);

        switch (type) {
            case "archer":
                return new Archer(name, health, attack, parry, attackProbability, parryProbability, maxDistance, position, arrows);
            case "guerrier":
                return new Guerrier(name, health, attack, parry, attackProbability, parryProbability, maxDistance, position);
            case "paysan":
                return new Paysan(name, health, attack, parry, attackProbability, parryProbability, maxDistance, position);
            default:
                throw new IOException("Type de personnage inconnu : " + type);
        }
    }

    private static Monstre readMonster(String line) throws IOException {
        String[] p = line.split(";");
        String type = p[1];
        int health = Integer.parseInt(p[3]);
        int attack = Integer.parseInt(p[4]);
        int parry = Integer.parseInt(p[5]);
        int attackProbability = Integer.parseInt(p[6]);
        int parryProbability = Integer.parseInt(p[7]);
        Point2D position = new Point2D(Integer.parseInt(p[9]), Integer.parseInt(p[10]));

        switch (type) {
            case "loup":
                return new Loup(health, attack, parry, attackProbability, parryProbability, position);
            case "lapin":
                return new Lapin(health, attack, parry, attackProbability, parryProbability, position);
            default:
                throw new IOException("Type de monstre inconnu : " + type);
        }
    }

    private static Objet readObject(String line) throws IOException {
        String[] p = line.split(";");
        String type = p[1];
        Point2D position = new Point2D(Integer.parseInt(p[2]), Integer.parseInt(p[3]));
        int value = Integer.parseInt(p[4]);
        boolean available = Boolean.parseBoolean(p[5]);

        switch (type) {
            case "potion":
                return new PotionSoin(position, value, available);
            case "epee":
                return new Epee(position, value);
            default:
                throw new IOException("Type d'objet inconnu : " + type);
        }
    }

    private static String escape(String text) {
        return text.replace(";", ",");
    }

    private static String unescape(String text) {
        return text;
    }
}
