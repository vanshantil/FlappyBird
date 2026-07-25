import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

public class SoundManager {

    private static final String SOUND_FOLDER =
            "/assets/sounds/";

    public static void playFlap() {

        playSound(
                "flap.wav"
        );
    }

    public static void playPoint() {

        playSound(
                "point.wav"
        );
    }

    public static void playHit() {

        playSound(
                "hit.wav"
        );
    }

    private static void playSound(
            String fileName
    ) {

        Thread soundThread =
                new Thread(() -> {

                    String path =
                            SOUND_FOLDER
                                    + fileName;

                    try {

                        InputStream rawStream =
                                SoundManager.class
                                        .getResourceAsStream(
                                                path
                                        );

                        if (rawStream == null) {

                            System.out.println(
                                    "Sound not found: "
                                            + path
                            );

                            return;
                        }

                        BufferedInputStream
                                bufferedStream =
                                new BufferedInputStream(
                                        rawStream
                                );

                        AudioInputStream
                                audioStream =
                                AudioSystem
                                        .getAudioInputStream(
                                                bufferedStream
                                        );

                        Clip clip =
                                AudioSystem.getClip();

                        clip.open(
                                audioStream
                        );

                        clip.addLineListener(
                                event -> {

                                    if (
                                            event.getType()
                                                    ==
                                                    LineEvent
                                                            .Type
                                                            .STOP
                                    ) {

                                        clip.close();

                                        try {

                                            audioStream.close();

                                            bufferedStream.close();

                                            rawStream.close();

                                        } catch (
                                                IOException ignored
                                        ) {
                                        }
                                    }
                                }
                        );

                        clip.start();

                    } catch (
                            UnsupportedAudioFileException |
                            IOException |
                            LineUnavailableException e
                    ) {

                        System.out.println(
                                "Could not play sound: "
                                        + path
                        );
                    }
                });

        soundThread.setDaemon(true);

        soundThread.start();
    }
}