package org.centrale.objet.woe.ui;

import org.centrale.objet.woe.model.Direction;
import org.centrale.objet.woe.model.Personnage;
import org.centrale.objet.woe.model.World;
import org.centrale.objet.woe.repository.FileWorldRepository;
import org.centrale.objet.woe.repository.WorldRepository;
import org.centrale.objet.woe.service.GameService;

import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SwingMain {
    private final GameService gameService = new GameService();
    private final WorldRepository repository = new FileWorldRepository(Paths.get("data", "save.woe"));
    private final WorldPanel worldPanel = new WorldPanel(gameService.getWorld());
    private final List<AbstractButton> turnButtons = new ArrayList<AbstractButton>();

    private final JLabel titleLabel = new JLabel("World of Entities");
    private final JLabel subtitleLabel = new JLabel("Jeu de role tour par tour : avance, attaque, survis.");
    private final JLabel playerLabel = new JLabel();
    private final JLabel hpLabel = new JLabel();
    private final JLabel attackLabel = new JLabel();
    private final JLabel positionLabel = new JLabel();
    private final JLabel monstersLabel = new JLabel();
    private final JLabel stateLabel = new JLabel();
    private final JTextArea logArea = new JTextArea(8, 28);
    private final JComboBox<String> playerType = new JComboBox<String>(new String[] { "Archer", "Guerrier" });
    private final JSlider difficultySlider = new JSlider(2, 10, 6);
    private boolean finalDialogShown;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SwingMain().show();
            }
        });
    }

    private void show() {
        setLookAndFeel();

        JFrame frame = new JFrame("World of Entities - RPG tour par tour");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(14, 14));
        frame.getRootPane().setBorder(new EmptyBorder(14, 14, 14, 14));

        frame.add(createHeader(), BorderLayout.NORTH);
        frame.add(worldPanel, BorderLayout.CENTER);
        frame.add(createSidebar(), BorderLayout.EAST);
        frame.add(createFooter(), BorderLayout.SOUTH);

        bindKeyboard(frame.getRootPane());
        refresh("Bienvenue. Chaque action du joueur declenche un tour ennemi.");

        frame.pack();
        frame.setMinimumSize(new Dimension(1040, 780));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 26f));
        subtitleLabel.setForeground(new Color(95, 95, 95));
        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(titleLabel);
        text.add(subtitleLabel);
        header.add(text, BorderLayout.WEST);
        return header;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(0, 4, 0, 0));
        sidebar.setPreferredSize(new Dimension(315, 640));

        sidebar.add(card("Nouvelle partie", createNewGamePanel()));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(card("Statut joueur", createStatsPanel()));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(card("Deplacement", createMovementPanel()));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(card("Actions", createActionsPanel()));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(card("Legende", createLegendPanel()));
        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }

    private JPanel createNewGamePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = gbc();
        panel.add(new JLabel("Personnage"), c);
        c.gridx = 1;
        panel.add(playerType, c);
        c.gridx = 0;
        c.gridy = 1;
        panel.add(new JLabel("Difficulte"), c);
        difficultySlider.setMajorTickSpacing(2);
        difficultySlider.setPaintTicks(true);
        difficultySlider.setPaintLabels(true);
        c.gridx = 1;
        panel.add(difficultySlider, c);
        JButton newGame = primaryButton("Creer une partie");
        newGame.addActionListener(e -> createNewGame());
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(newGame, c);
        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(playerLabel);
        panel.add(hpLabel);
        panel.add(attackLabel);
        panel.add(positionLabel);
        panel.add(monstersLabel);
        panel.add(stateLabel);
        return panel;
    }

    private JPanel createMovementPanel() {
        JPanel movement = new JPanel(new GridLayout(3, 3, 6, 6));
        addMoveButton(movement, "NW", Direction.UP_LEFT, "A");
        addMoveButton(movement, "N", Direction.UP, "Z");
        addMoveButton(movement, "NE", Direction.UP_RIGHT, "E");
        addMoveButton(movement, "W", Direction.LEFT, "Q");
        JButton attack = secondaryButton("ATK");
        attack.setToolTipText("Attaquer le monstre le plus proche");
        attack.addActionListener(e -> playAttack());
        turnButtons.add(attack);
        movement.add(attack);
        addMoveButton(movement, "E", Direction.RIGHT, "D");
        addMoveButton(movement, "SW", Direction.DOWN_LEFT, "W");
        addMoveButton(movement, "S", Direction.DOWN, "S");
        addMoveButton(movement, "SE", Direction.DOWN_RIGHT, "C");
        return movement;
    }

    private JPanel createActionsPanel() {
        JPanel actions = new JPanel(new GridLayout(0, 1, 6, 6));
        JButton attack = primaryButton("Attaquer le plus proche");
        attack.addActionListener(e -> playAttack());
        turnButtons.add(attack);
        JButton save = secondaryButton("Sauvegarder");
        save.addActionListener(e -> saveGame());
        JButton load = secondaryButton("Charger");
        load.addActionListener(e -> loadGame());
        actions.add(attack);
        actions.add(save);
        actions.add(load);
        return actions;
    }

    private JPanel createLegendPanel() {
        JPanel legend = new JPanel(new GridLayout(0, 2, 8, 4));
        legend.add(new JLabel("A : Archer"));
        legend.add(new JLabel("G : Guerrier"));
        legend.add(new JLabel("P : Paysan"));
        legend.add(new JLabel("L : Loup"));
        legend.add(new JLabel("R : Lapin"));
        legend.add(new JLabel("+ : Potion"));
        legend.add(new JLabel("E : Epee"));
        legend.add(new JLabel("Jaune : Joueur"));
        return legend;
    }

    private JScrollPane createFooter() {
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Journal de jeu"));
        return scroll;
    }

    private JPanel card(String title, JComponent content) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224)),
                new EmptyBorder(10, 10, 10, 10)));
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));
        card.add(label, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void addMoveButton(JPanel panel, String text, Direction direction, String key) {
        JButton button = secondaryButton("<html><center>" + text + "<br><small>" + key + "</small></center></html>");
        button.addActionListener(e -> playMove(direction));
        turnButtons.add(button);
        panel.add(button);
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setFocusPainted(false);
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        return button;
    }

    private void createNewGame() {
        String selected = playerType.getSelectedItem().toString().toLowerCase();
        finalDialogShown = false;
        refresh(gameService.newGame(selected, difficultySlider.getValue()));
    }

    private void saveGame() {
        try {
            repository.save(gameService.getWorld());
            refresh("Partie sauvegardee dans data/save.woe.");
        } catch (IOException ex) {
            showError("Erreur de sauvegarde", ex);
        }
    }

    private void loadGame() {
        try {
            gameService.setWorld(repository.load());
            finalDialogShown = false;
            refresh("Partie chargee depuis data/save.woe.");
        } catch (IOException ex) {
            showError("Erreur de chargement", ex);
        }
    }

    private void playMove(Direction direction) {
        if (!gameService.isGameFinished()) {
            refresh(gameService.move(direction));
        }
    }

    private void playAttack() {
        if (!gameService.isGameFinished()) {
            refresh(gameService.attackNearest());
        }
    }

    private void refresh(String message) {
        List<String> messages = new ArrayList<String>();
        messages.add(message);
        refresh(messages);
    }

    private void refresh(List<String> messages) {
        World world = gameService.getWorld();
        Personnage player = world.getPlayer();
        worldPanel.setWorld(world);
        worldPanel.setSelectedCell(player.getPosition());

        playerLabel.setText("Type : " + player.getDisplayName());
        hpLabel.setText("PV : " + player.getHealthPoints());
        attackLabel.setText("Attaque : " + player.getAttackDamage() + " | Portee : " + player.getMaxAttackDistance());
        positionLabel.setText("Position : " + player.getPosition());
        monstersLabel.setText("Monstres vivants : " + world.getLivingMonsters().size());
        stateLabel.setText("Etat : " + currentStateText());

        for (String message : messages) {
            appendLog(message);
        }
        updateTurnButtons();
        showFinalDialogIfNeeded();
    }

    private String currentStateText() {
        if (gameService.isGameOver()) {
            return "GAME OVER";
        }
        if (gameService.isVictory()) {
            return "VICTOIRE";
        }
        return "En cours";
    }

    private void updateTurnButtons() {
        boolean enabled = !gameService.isGameFinished();
        for (AbstractButton button : turnButtons) {
            button.setEnabled(enabled);
        }
    }

    private void showFinalDialogIfNeeded() {
        if (finalDialogShown || !gameService.isGameFinished()) {
            return;
        }
        finalDialogShown = true;
        JOptionPane.showMessageDialog(worldPanel, currentStateText(), "Fin de partie", JOptionPane.INFORMATION_MESSAGE);
    }

    private void appendLog(String message) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        logArea.append("[" + time + "] " + message + System.lineSeparator());
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void bindKeyboard(JComponent root) {
        bind(root, KeyEvent.VK_Z, Direction.UP);
        bind(root, KeyEvent.VK_S, Direction.DOWN);
        bind(root, KeyEvent.VK_Q, Direction.LEFT);
        bind(root, KeyEvent.VK_D, Direction.RIGHT);
        bind(root, KeyEvent.VK_A, Direction.UP_LEFT);
        bind(root, KeyEvent.VK_E, Direction.UP_RIGHT);
        bind(root, KeyEvent.VK_W, Direction.DOWN_LEFT);
        bind(root, KeyEvent.VK_C, Direction.DOWN_RIGHT);
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "attack");
        root.getActionMap().put("attack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                playAttack();
            }
        });
    }

    private void bind(JComponent root, int keyCode, final Direction direction) {
        String name = "move-" + keyCode;
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0), name);
        root.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                playMove(direction);
            }
        });
    }

    private GridBagConstraints gbc() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        return c;
    }

    private void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Default Swing look and feel is acceptable.
        }
    }

    private void showError(String title, Exception ex) {
        JOptionPane.showMessageDialog(worldPanel, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
        appendLog(title + " : " + ex.getMessage());
    }
}
