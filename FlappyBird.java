import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.io.*;
import java.util.ArrayList;
import java.util.Random;

public class FlappyBird extends JPanel
        implements ActionListener, KeyListener, MouseListener {

    // =========================================================
    // WINDOW
    // =========================================================

    private static final int WIDTH = 360;
    private static final int HEIGHT = 640;
    private static final int GROUND_HEIGHT = 85;

    // =========================================================
    // BIRD
    // =========================================================

    private static final int BIRD_X = 70;
    private static final int BIRD_WIDTH = 46;
    private static final int BIRD_HEIGHT = 34;

    private double birdY = 280;
    private double velocityY = 0;

    private static final double GRAVITY = 0.55;
    private static final double FLAP_POWER = -8.5;

    private double birdRotation = 0;

    private int wingFrame = 0;
    private int wingTimer = 0;

    // =========================================================
    // PIPES
    // =========================================================

    private static final int PIPE_WIDTH = 68;

    private int pipeGap = 175;
    private double pipeSpeed = 3.0;

    private final ArrayList<PipePair> pipes =
            new ArrayList<>();

    private final Random random =
            new Random();

    private int pipeTimer = 0;

    private static final int PIPE_INTERVAL = 95;

    // =========================================================
    // GAME STATE
    // =========================================================

    private boolean started = false;
    private boolean gameOver = false;
    private boolean paused = false;
    private boolean newHighScore = false;

    private int score = 0;
    private int highScore = 0;

    // =========================================================
    // BACKGROUND ANIMATION
    // =========================================================

    private double cloudOffset = 0;
    private double hillOffset = 0;
    private double groundOffset = 0;

    // =========================================================
    // HIGH SCORE
    // =========================================================

    private static final String HIGH_SCORE_FILE =
            "highscore.txt";

    // =========================================================
    // LOOP
    // =========================================================

    private final Timer timer;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public FlappyBird() {

        setPreferredSize(
                new Dimension(
                        WIDTH,
                        HEIGHT
                )
        );

        setFocusable(true);

        addKeyListener(this);
        addMouseListener(this);

        loadHighScore();

        timer =
                new Timer(
                        1000 / 60,
                        this
                );

        timer.start();
    }

    // =========================================================
    // DRAWING
    // =========================================================

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g =
                (Graphics2D) graphics.create();

        applyQuality(g);

        drawSky(g);
        drawSun(g);
        drawClouds(g);
        drawDistantHills(g);
        drawNearHills(g);

        drawPipes(g);

        drawGround(g);

        drawBird(g);

        if (started && !gameOver) {
            drawScore(g);
        }

        if (!started) {
            drawStartScreen(g);
        }

        if (paused && !gameOver) {
            drawPauseScreen(g);
        }

        if (gameOver) {
            drawGameOver(g);
        }

        g.dispose();
    }

    private void applyQuality(Graphics2D g) {

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        g.setRenderingHint(
                RenderingHints.KEY_ALPHA_INTERPOLATION,
                RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY
        );

        g.setRenderingHint(
                RenderingHints.KEY_COLOR_RENDERING,
                RenderingHints.VALUE_COLOR_RENDER_QUALITY
        );
    }

    // =========================================================
    // SKY
    // =========================================================

    private void drawSky(Graphics2D g) {

        GradientPaint sky =
                new GradientPaint(
                        0,
                        0,
                        new Color(65, 175, 235),
                        0,
                        HEIGHT,
                        new Color(205, 240, 250)
                );

        g.setPaint(sky);

        g.fillRect(
                0,
                0,
                WIDTH,
                HEIGHT
        );
    }

    // =========================================================
    // SUN
    // =========================================================

    private void drawSun(Graphics2D g) {

        g.setColor(
                new Color(
                        255,
                        236,
                        125,
                        70
                )
        );

        g.fillOval(
                266,
                46,
                72,
                72
        );

        g.setColor(
                new Color(
                        255,
                        230,
                        90
                )
        );

        g.fillOval(
                274,
                54,
                56,
                56
        );
    }

    // =========================================================
    // CLOUDS
    // =========================================================

    private void drawClouds(Graphics2D g) {

        int offset =
                (int) cloudOffset;

        drawCloud(
                g,
                20 - offset,
                115,
                1.0
        );

        drawCloud(
                g,
                205 - offset,
                185,
                0.75
        );

        drawCloud(
                g,
                405 - offset,
                95,
                1.1
        );

        drawCloud(
                g,
                610 - offset,
                155,
                0.85
        );
    }

    private void drawCloud(
            Graphics2D g,
            int x,
            int y,
            double scale
    ) {

        Graphics2D cloud =
                (Graphics2D) g.create();

        cloud.translate(x, y);
        cloud.scale(scale, scale);

        // shadow

        cloud.setColor(
                new Color(
                        120,
                        175,
                        200,
                        50
                )
        );

        cloud.fillOval(
                4,
                14,
                70,
                27
        );

        // cloud

        cloud.setColor(
                new Color(
                        255,
                        255,
                        255,
                        225
                )
        );

        cloud.fillOval(
                0,
                10,
                40,
                28
        );

        cloud.fillOval(
                20,
                0,
                43,
                38
        );

        cloud.fillOval(
                43,
                12,
                39,
                26
        );

        cloud.fillRoundRect(
                14,
                17,
                53,
                22,
                18,
                18
        );

        cloud.dispose();
    }

    // =========================================================
    // HILLS
    // =========================================================

    private void drawDistantHills(Graphics2D g) {

        int groundY =
                HEIGHT - GROUND_HEIGHT;

        int offset =
                (int) hillOffset;

        g.setColor(
                new Color(
                        115,
                        200,
                        155
                )
        );

        for (
                int x = -300 - offset;
                x < WIDTH + 300;
                x += 220
        ) {

            g.fillOval(
                    x,
                    groundY - 125,
                    280,
                    170
            );
        }
    }

    private void drawNearHills(Graphics2D g) {

        int groundY =
                HEIGHT - GROUND_HEIGHT;

        int offset =
                (int) (hillOffset * 1.5);

        g.setColor(
                new Color(
                        65,
                        165,
                        105
                )
        );

        for (
                int x = -260 - offset;
                x < WIDTH + 300;
                x += 190
        ) {

            g.fillOval(
                    x,
                    groundY - 80,
                    260,
                    125
            );
        }

        // tiny distant trees

        g.setColor(
                new Color(
                        45,
                        135,
                        80
                )
        );

        for (
                int x = -20 - offset;
                x < WIDTH + 60;
                x += 55
        ) {

            int treeY =
                    groundY - 32;

            g.fillRect(
                    x + 8,
                    treeY,
                    5,
                    32
            );

            g.fillOval(
                    x,
                    treeY - 15,
                    22,
                    28
            );
        }
    }

    // =========================================================
    // BIRD
    // =========================================================

    private void drawBird(Graphics2D g) {

        Graphics2D bird =
                (Graphics2D) g.create();

        applyQuality(bird);

        int y =
                (int) birdY;

        double centerX =
                BIRD_X
                        + BIRD_WIDTH / 2.0;

        double centerY =
                y
                        + BIRD_HEIGHT / 2.0;

        AffineTransform original =
                bird.getTransform();

        bird.rotate(
                Math.toRadians(
                        birdRotation
                ),
                centerX,
                centerY
        );

        // shadow underneath bird body

        bird.setColor(
                new Color(
                        0,
                        0,
                        0,
                        45
                )
        );

        bird.fillOval(
                BIRD_X + 2,
                y + 5,
                BIRD_WIDTH,
                BIRD_HEIGHT
        );

        // tail

        bird.setColor(
                new Color(
                        225,
                        72,
                        45
                )
        );

        int[] tailX = {
                BIRD_X + 7,
                BIRD_X - 9,
                BIRD_X + 5
        };

        int[] tailY = {
                y + 8,
                y + 15,
                y + 24
        };

        bird.fillPolygon(
                tailX,
                tailY,
                3
        );

        bird.setColor(
                new Color(
                        145,
                        50,
                        35
                )
        );

        bird.setStroke(
                new BasicStroke(2)
        );

        bird.drawPolygon(
                tailX,
                tailY,
                3
        );

        // body

        GradientPaint bodyGradient =
                new GradientPaint(
                        BIRD_X,
                        y,
                        new Color(
                                255,
                                240,
                                70
                        ),
                        BIRD_X,
                        y + BIRD_HEIGHT,
                        new Color(
                                240,
                                165,
                                25
                        )
                );

        bird.setPaint(bodyGradient);

        bird.fillOval(
                BIRD_X,
                y,
                BIRD_WIDTH,
                BIRD_HEIGHT
        );

        // body outline

        bird.setColor(
                new Color(
                        100,
                        75,
                        20
                )
        );

        bird.setStroke(
                new BasicStroke(2)
        );

        bird.drawOval(
                BIRD_X,
                y,
                BIRD_WIDTH,
                BIRD_HEIGHT
        );

        // wing

        int wingY;

        if (wingFrame == 0) {

            wingY =
                    y + 3;

        } else if (wingFrame == 1) {

            wingY =
                    y + 11;

        } else {

            wingY =
                    y + 18;
        }

        GradientPaint wingGradient =
                new GradientPaint(
                        BIRD_X,
                        wingY,
                        new Color(
                                255,
                                195,
                                45
                        ),
                        BIRD_X,
                        wingY + 15,
                        new Color(
                                215,
                                115,
                                20
                        )
                );

        bird.setPaint(
                wingGradient
        );

        bird.fillOval(
                BIRD_X + 3,
                wingY,
                24,
                14
        );

        bird.setColor(
                new Color(
                        125,
                        70,
                        15
                )
        );

        bird.drawOval(
                BIRD_X + 3,
                wingY,
                24,
                14
        );

        // eye

        bird.setColor(
                Color.WHITE
        );

        bird.fillOval(
                BIRD_X + 29,
                y + 4,
                13,
                13
        );

        bird.setColor(
                new Color(
                        55,
                        55,
                        55
                )
        );

        bird.drawOval(
                BIRD_X + 29,
                y + 4,
                13,
                13
        );

        // pupil

        bird.setColor(
                Color.BLACK
        );

        bird.fillOval(
                BIRD_X + 34,
                y + 7,
                6,
                7
        );

        // eye highlight

        bird.setColor(
                Color.WHITE
        );

        bird.fillOval(
                BIRD_X + 35,
                y + 8,
                2,
                2
        );

        // beak

        int[] beakX = {
                BIRD_X + 40,
                BIRD_X + 57,
                BIRD_X + 40
        };

        int[] beakY = {
                y + 13,
                y + 18,
                y + 23
        };

        bird.setColor(
                new Color(
                        245,
                        105,
                        35
                )
        );

        bird.fillPolygon(
                beakX,
                beakY,
                3
        );

        bird.setColor(
                new Color(
                        140,
                        55,
                        25
                )
        );

        bird.drawPolygon(
                beakX,
                beakY,
                3
        );

        bird.setTransform(
                original
        );

        bird.dispose();
    }

    // =========================================================
    // PIPES
    // =========================================================

    private void drawPipes(Graphics2D g) {

        for (PipePair pipe : pipes) {

            drawPipePair(
                    g,
                    pipe
            );
        }
    }

    private void drawPipePair(
            Graphics2D g,
            PipePair pipe
    ) {

        int x =
                (int) pipe.x;

        int topHeight =
                pipe.topHeight;

        int bottomY =
                topHeight
                        + pipeGap;

        int groundY =
                HEIGHT
                        - GROUND_HEIGHT;

        int bottomHeight =
                groundY
                        - bottomY;

        drawPipeBody(
                g,
                x,
                0,
                PIPE_WIDTH,
                topHeight
        );

        drawPipeCap(
                g,
                x - 5,
                topHeight - 30,
                PIPE_WIDTH + 10,
                30
        );

        drawPipeBody(
                g,
                x,
                bottomY,
                PIPE_WIDTH,
                bottomHeight
        );

        drawPipeCap(
                g,
                x - 5,
                bottomY,
                PIPE_WIDTH + 10,
                30
        );
    }

    private void drawPipeBody(
            Graphics2D g,
            int x,
            int y,
            int width,
            int height
    ) {

        if (height <= 0) {
            return;
        }

        GradientPaint gradient =
                new GradientPaint(
                        x,
                        0,
                        new Color(
                                125,
                                225,
                                60
                        ),
                        x + width,
                        0,
                        new Color(
                                30,
                                125,
                                35
                        )
                );

        g.setPaint(gradient);

        g.fillRect(
                x,
                y,
                width,
                height
        );

        // highlight

        g.setColor(
                new Color(
                        220,
                        255,
                        145,
                        130
                )
        );

        g.fillRect(
                x + 8,
                y,
                8,
                height
        );

        // darker side

        g.setColor(
                new Color(
                        20,
                        95,
                        30,
                        120
                )
        );

        g.fillRect(
                x + width - 9,
                y,
                9,
                height
        );

        // outline

        g.setColor(
                new Color(
                        30,
                        80,
                        30
                )
        );

        g.setStroke(
                new BasicStroke(2)
        );

        g.drawRect(
                x,
                y,
                width,
                height
        );
    }

    private void drawPipeCap(
            Graphics2D g,
            int x,
            int y,
            int width,
            int height
    ) {

        GradientPaint gradient =
                new GradientPaint(
                        x,
                        0,
                        new Color(
                                150,
                                240,
                                70
                        ),
                        x + width,
                        0,
                        new Color(
                                25,
                                120,
                                35
                        )
                );

        g.setPaint(gradient);

        g.fillRoundRect(
                x,
                y,
                width,
                height,
                4,
                4
        );

        // cap highlight

        g.setColor(
                new Color(
                        230,
                        255,
                        160,
                        125
                )
        );

        g.fillRect(
                x + 9,
                y + 2,
                8,
                height - 4
        );

        g.setColor(
                new Color(
                        25,
                        75,
                        25
                )
        );

        g.setStroke(
                new BasicStroke(2)
        );

        g.drawRoundRect(
                x,
                y,
                width,
                height,
                4,
                4
        );
    }

    // =========================================================
    // GROUND
    // =========================================================

    private void drawGround(Graphics2D g) {

        int y =
                HEIGHT
                        - GROUND_HEIGHT;

        // grass

        g.setColor(
                new Color(
                        110,
                        210,
                        65
                )
        );

        g.fillRect(
                0,
                y,
                WIDTH,
                14
        );

        // grass highlight

        g.setColor(
                new Color(
                        185,
                        235,
                        80
                )
        );

        g.fillRect(
                0,
                y,
                WIDTH,
                4
        );

        // dark grass edge

        g.setColor(
                new Color(
                        50,
                        135,
                        40
                )
        );

        g.fillRect(
                0,
                y + 11,
                WIDTH,
                5
        );

        // soil

        GradientPaint soil =
                new GradientPaint(
                        0,
                        y + 16,
                        new Color(
                                238,
                                205,
                                140
                        ),
                        0,
                        HEIGHT,
                        new Color(
                                205,
                                165,
                                100
                        )
                );

        g.setPaint(soil);

        g.fillRect(
                0,
                y + 16,
                WIDTH,
                GROUND_HEIGHT - 16
        );

        // moving soil pattern

        int offset =
                (int) groundOffset;

        g.setColor(
                new Color(
                        175,
                        135,
                        80,
                        120
                )
        );

        for (
                int x = -40 - offset;
                x < WIDTH + 40;
                x += 34
        ) {

            g.drawLine(
                    x,
                    y + 30,
                    x + 17,
                    y + 47
            );

            g.drawLine(
                    x + 17,
                    y + 47,
                    x + 34,
                    y + 30
            );
        }
    }

    // =========================================================
    // SCORE
    // =========================================================

    private void drawScore(Graphics2D g) {

        String text =
                String.valueOf(score);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        46
                )
        );

        FontMetrics fm =
                g.getFontMetrics();

        int x =
                (
                        WIDTH
                                - fm.stringWidth(text)
                ) / 2;

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        110
                )
        );

        g.drawString(
                text,
                x + 3,
                67
        );

        g.setColor(
                Color.WHITE
        );

        g.drawString(
                text,
                x,
                64
        );
    }

    // =========================================================
    // START SCREEN
    // =========================================================

    private void drawStartScreen(Graphics2D g) {

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        37
                )
        );

        drawShadowText(
                g,
                "FLAPPY BIRD",
                185,
                Color.WHITE
        );

        // instruction panel

        g.setColor(
                new Color(
                        25,
                        55,
                        70,
                        175
                )
        );

        g.fillRoundRect(
                42,
                340,
                276,
                160,
                22,
                22
        );

        g.setColor(
                new Color(
                        255,
                        255,
                        255,
                        60
                )
        );

        g.setStroke(
                new BasicStroke(2)
        );

        g.drawRoundRect(
                42,
                340,
                276,
                160,
                22,
                22
        );

        g.setColor(
                Color.WHITE
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        17
                )
        );

        drawCentered(
                g,
                "SPACE or CLICK to Start",
                382
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        15
                )
        );

        drawCentered(
                g,
                "SPACE / Click = Flap",
                423
        );

        drawCentered(
                g,
                "P = Pause",
                451
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        14
                )
        );

        drawCentered(
                g,
                "Best: " + highScore,
                480
        );
    }

    // =========================================================
    // PAUSE
    // =========================================================

    private void drawPauseScreen(Graphics2D g) {

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        145
                )
        );

        g.fillRect(
                0,
                0,
                WIDTH,
                HEIGHT
        );

        g.setColor(
                Color.WHITE
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        40
                )
        );

        drawCentered(
                g,
                "PAUSED",
                285
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        17
                )
        );

        drawCentered(
                g,
                "Press P to Continue",
                325
        );
    }

    // =========================================================
    // GAME OVER
    // =========================================================

    private void drawGameOver(Graphics2D g) {

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        115
                )
        );

        g.fillRect(
                0,
                0,
                WIDTH,
                HEIGHT
        );

        // panel shadow

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        70
                )
        );

        g.fillRoundRect(
                43,
                157,
                280,
                337,
                25,
                25
        );

        // panel

        GradientPaint panel =
                new GradientPaint(
                        0,
                        150,
                        new Color(
                                255,
                                235,
                                185
                        ),
                        0,
                        490,
                        new Color(
                                245,
                                205,
                                135
                        )
                );

        g.setPaint(panel);

        g.fillRoundRect(
                40,
                150,
                280,
                337,
                25,
                25
        );

        g.setColor(
                new Color(
                        115,
                        75,
                        35
                )
        );

        g.setStroke(
                new BasicStroke(3)
        );

        g.drawRoundRect(
                40,
                150,
                280,
                337,
                25,
                25
        );

        g.setColor(
                new Color(
                        205,
                        55,
                        40
                )
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        31
                )
        );

        drawCentered(
                g,
                "GAME OVER",
                200
        );

        if (newHighScore) {

            g.setColor(
                    new Color(
                            190,
                            125,
                            15
                    )
            );

            g.setFont(
                    new Font(
                            "Arial",
                            Font.BOLD,
                            13
                    )
            );

            drawCentered(
                    g,
                    "NEW HIGH SCORE!",
                    230
            );
        }

        drawMedal(
                g,
                68,
                275
        );

        g.setColor(
                new Color(
                        65,
                        65,
                        65
                )
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        14
                )
        );

        g.drawString(
                "SCORE",
                185,
                270
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        28
                )
        );

        g.drawString(
                String.valueOf(score),
                185,
                303
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        14
                )
        );

        g.drawString(
                "BEST",
                185,
                338
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        28
                )
        );

        g.drawString(
                String.valueOf(highScore),
                185,
                370
        );

        g.setColor(
                new Color(
                        45,
                        125,
                        45
                )
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        15
                )
        );

        drawCentered(
                g,
                "SPACE / CLICK = Restart",
                430
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        13
                )
        );

        drawCentered(
                g,
                "R = Restart",
                458
        );
    }

    // =========================================================
    // MEDAL
    // =========================================================

    private void drawMedal(
            Graphics2D g,
            int x,
            int y
    ) {

        Color medalColor;
        String medalText;

        if (score >= 30) {

            medalColor =
                    new Color(
                            255,
                            210,
                            45
                    );

            medalText = "GOLD";

        } else if (score >= 20) {

            medalColor =
                    new Color(
                            210,
                            215,
                            225
                    );

            medalText = "SILVER";

        } else if (score >= 10) {

            medalColor =
                    new Color(
                            205,
                            125,
                            55
                    );

            medalText = "BRONZE";

        } else {

            medalColor =
                    new Color(
                            175,
                            175,
                            175
                    );

            medalText = "TRY";
        }

        // ribbons

        g.setColor(
                new Color(
                        200,
                        60,
                        55
                )
        );

        int[] ribbon1X = {
                x + 15,
                x + 29,
                x + 23
        };

        int[] ribbon1Y = {
                y - 19,
                y + 8,
                y + 8
        };

        g.fillPolygon(
                ribbon1X,
                ribbon1Y,
                3
        );

        g.setColor(
                new Color(
                        65,
                        100,
                        195
                )
        );

        int[] ribbon2X = {
                x + 45,
                x + 31,
                x + 37
        };

        int[] ribbon2Y = {
                y - 19,
                y + 8,
                y + 8
        };

        g.fillPolygon(
                ribbon2X,
                ribbon2Y,
                3
        );

        // medal shadow

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        55
                )
        );

        g.fillOval(
                x + 3,
                y + 4,
                60,
                60
        );

        // medal

        g.setColor(
                medalColor
        );

        g.fillOval(
                x,
                y,
                60,
                60
        );

        g.setColor(
                new Color(
                        105,
                        75,
                        35
                )
        );

        g.setStroke(
                new BasicStroke(3)
        );

        g.drawOval(
                x,
                y,
                60,
                60
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        9
                )
        );

        FontMetrics fm =
                g.getFontMetrics();

        int textX =
                x
                        + 30
                        - fm.stringWidth(
                        medalText
                ) / 2;

        g.drawString(
                medalText,
                textX,
                y + 34
        );
    }

    // =========================================================
    // TEXT HELPERS
    // =========================================================

    private void drawCentered(
            Graphics2D g,
            String text,
            int y
    ) {

        FontMetrics fm =
                g.getFontMetrics();

        int x =
                (
                        WIDTH
                                - fm.stringWidth(text)
                ) / 2;

        g.drawString(
                text,
                x,
                y
        );
    }

    private void drawShadowText(
            Graphics2D g,
            String text,
            int y,
            Color color
    ) {

        FontMetrics fm =
                g.getFontMetrics();

        int x =
                (
                        WIDTH
                                - fm.stringWidth(text)
                ) / 2;

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        130
                )
        );

        g.drawString(
                text,
                x + 3,
                y + 3
        );

        g.setColor(color);

        g.drawString(
                text,
                x,
                y
        );
    }

    // =========================================================
    // UPDATE
    // =========================================================

    private void updateGame() {

        if (!started || gameOver) {

            updateIdle();

            return;
        }

        if (paused) {
            return;
        }

        velocityY += GRAVITY;

        birdY += velocityY;

        if (velocityY < 0) {

            birdRotation = -20;

        } else {

            birdRotation += 2.5;

            if (birdRotation > 85) {
                birdRotation = 85;
            }
        }

        updateWing();

        cloudOffset += 0.22;

        if (cloudOffset >= 800) {
            cloudOffset = 0;
        }

        hillOffset += 0.08;

        if (hillOffset >= 500) {
            hillOffset = 0;
        }

        groundOffset += pipeSpeed;

        if (groundOffset >= 34) {
            groundOffset = 0;
        }

        pipeTimer++;

        if (pipeTimer >= PIPE_INTERVAL) {

            pipeTimer = 0;

            createPipe();
        }

        for (PipePair pipe : pipes) {

            pipe.x -= pipeSpeed;

            if (
                    !pipe.passed
                            &&
                            pipe.x + PIPE_WIDTH
                                    < BIRD_X
            ) {

                pipe.passed = true;

                score++;

                SoundManager.playPoint();

                if (score > highScore) {

                    highScore = score;

                    newHighScore = true;

                    saveHighScore();
                }

                updateDifficulty();
            }

            if (collides(pipe)) {

                endGame();

                return;
            }
        }

        for (
                int i = pipes.size() - 1;
                i >= 0;
                i--
        ) {

            if (
                    pipes.get(i).x
                            + PIPE_WIDTH
                            < -20
            ) {

                pipes.remove(i);
            }
        }

        if (birdY < 0) {

            birdY = 0;

            velocityY = 0;
        }

        int groundY =
                HEIGHT - GROUND_HEIGHT;

        if (
                birdY + BIRD_HEIGHT
                        >= groundY
        ) {

            birdY =
                    groundY
                            - BIRD_HEIGHT;

            endGame();
        }
    }

    // =========================================================
    // IDLE
    // =========================================================

    private void updateIdle() {

        cloudOffset += 0.12;

        if (cloudOffset >= 800) {
            cloudOffset = 0;
        }

        updateWing();
    }

    private void updateWing() {

        wingTimer++;

        if (wingTimer >= 6) {

            wingTimer = 0;

            wingFrame++;

            if (wingFrame > 2) {
                wingFrame = 0;
            }
        }
    }

    // =========================================================
    // PIPE CREATION
    // =========================================================

    private void createPipe() {

        int minTop =
                70;

        int maxTop =
                HEIGHT
                        - GROUND_HEIGHT
                        - pipeGap
                        - 70;

        int topHeight =
                minTop
                        + random.nextInt(
                                maxTop
                                        - minTop
                                        + 1
                        );

        pipes.add(
                new PipePair(
                        WIDTH + 10,
                        topHeight
                )
        );
    }

    // =========================================================
    // COLLISION
    // =========================================================

    private boolean collides(
            PipePair pipe
    ) {

        int birdLeft =
                BIRD_X + 5;

        int birdRight =
                BIRD_X
                        + BIRD_WIDTH
                        - 5;

        int birdTop =
                (int) birdY + 5;

        int birdBottom =
                (int) birdY
                        + BIRD_HEIGHT
                        - 5;

        int pipeLeft =
                (int) pipe.x;

        int pipeRight =
                pipeLeft
                        + PIPE_WIDTH;

        boolean horizontal =
                birdRight > pipeLeft
                        &&
                        birdLeft < pipeRight;

        if (!horizontal) {
            return false;
        }

        int bottomY =
                pipe.topHeight
                        + pipeGap;

        return birdTop
                < pipe.topHeight
                ||
                birdBottom
                        > bottomY;
    }

    // =========================================================
    // DIFFICULTY
    // =========================================================

    private void updateDifficulty() {

        if (
                score > 0
                        &&
                        score % 5 == 0
        ) {

            pipeSpeed += 0.2;

            if (pipeSpeed > 5.0) {
                pipeSpeed = 5.0;
            }

            pipeGap -= 3;

            if (pipeGap < 135) {
                pipeGap = 135;
            }
        }
    }

    // =========================================================
    // START
    // =========================================================

    private void startGame() {

        pipes.clear();

        score = 0;

        birdY = 280;

        velocityY =
                FLAP_POWER;

        birdRotation = -20;

        pipeSpeed = 3.0;

        pipeGap = 175;

        pipeTimer = 30;

        started = true;

        gameOver = false;

        paused = false;

        newHighScore = false;

        wingFrame = 0;
        wingTimer = 0;

        SoundManager.playFlap();
    }

    // =========================================================
    // FLAP
    // =========================================================

    private void flap() {

        if (!started || gameOver) {

            startGame();

            return;
        }

        if (paused) {
            return;
        }

        velocityY =
                FLAP_POWER;

        birdRotation = -20;

        wingFrame = 0;

        SoundManager.playFlap();
    }

    // =========================================================
    // END
    // =========================================================

    private void endGame() {

        if (gameOver) {
            return;
        }

        gameOver = true;

        paused = false;

        SoundManager.playHit();

        if (score > highScore) {

            highScore = score;

            newHighScore = true;

            saveHighScore();
        }
    }

    // =========================================================
    // HIGH SCORE
    // =========================================================

    private void loadHighScore() {

        File file =
                new File(
                        HIGH_SCORE_FILE
                );

        if (!file.exists()) {

            highScore = 0;

            return;
        }

        try (
                BufferedReader reader =
                        new BufferedReader(
                                new FileReader(file)
                        )
        ) {

            String line =
                    reader.readLine();

            if (line != null) {

                highScore =
                        Integer.parseInt(
                                line.trim()
                        );
            }

        } catch (
                IOException |
                NumberFormatException e
        ) {

            highScore = 0;
        }
    }

    private void saveHighScore() {

        try (
                PrintWriter writer =
                        new PrintWriter(
                                new FileWriter(
                                        HIGH_SCORE_FILE
                                )
                        )
        ) {

            writer.println(
                    highScore
            );

        } catch (IOException e) {

            System.out.println(
                    "Could not save high score."
            );
        }
    }

    // =========================================================
    // LOOP
    // =========================================================

    @Override
    public void actionPerformed(
            ActionEvent e
    ) {

        updateGame();

        repaint();
    }

    // =========================================================
    // KEYBOARD
    // =========================================================

    @Override
    public void keyPressed(
            KeyEvent e
    ) {

        int key =
                e.getKeyCode();

        if (key == KeyEvent.VK_SPACE) {

            flap();

        } else if (
                key == KeyEvent.VK_P
                        &&
                        started
                        &&
                        !gameOver
        ) {

            paused = !paused;

        } else if (
                key == KeyEvent.VK_R
                        &&
                        gameOver
        ) {

            startGame();
        }
    }

    @Override
    public void keyReleased(
            KeyEvent e
    ) {
    }

    @Override
    public void keyTyped(
            KeyEvent e
    ) {
    }

    // =========================================================
    // MOUSE
    // =========================================================

    @Override
    public void mousePressed(
            MouseEvent e
    ) {

        requestFocusInWindow();

        flap();
    }

    @Override
    public void mouseClicked(
            MouseEvent e
    ) {
    }

    @Override
    public void mouseReleased(
            MouseEvent e
    ) {
    }

    @Override
    public void mouseEntered(
            MouseEvent e
    ) {
    }

    @Override
    public void mouseExited(
            MouseEvent e
    ) {
    }

    // =========================================================
    // PIPE
    // =========================================================

    private static class PipePair {

        double x;

        int topHeight;

        boolean passed;

        PipePair(
                double x,
                int topHeight
        ) {

            this.x = x;

            this.topHeight =
                    topHeight;

            this.passed = false;
        }
    }
}