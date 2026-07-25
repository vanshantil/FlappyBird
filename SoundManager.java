import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class SoundManager {

    private static final String SOUND_FOLDER = "/assets/sounds/";

    private static Clip flapClip;
    private static Clip pointClip;
    private static Clip hitClip;

    // Load sounds once when SoundManager is first used
    static {
        System.out.println("Loading game sounds...");

        flapClip = loadSound("flap.wav");
        pointClip = loadSound("point.wav");
        hitClip = loadSound("hit.wav");

        System.out.println("Sound loading completed.");
    }

    private SoundManager() {
        // Prevent creation of SoundManager objects
    }

    private static Clip loadSound(String fileName) {

        String path = SOUND_FOLDER + fileName;

        try {
            InputStream inputStream =
                    SoundManager.class.getResourceAsStream(path);

            if (inputStream == null) {
                System.err.println(
                        "Sound resource not found: " + path
                );

                return null;
            }

            try (
                    BufferedInputStream bufferedInputStream =
                            new BufferedInputStream(inputStream);

                    AudioInputStream originalStream =
                            AudioSystem.getAudioInputStream(
                                    bufferedInputStream
                            )
            ) {

                AudioFormat originalFormat =
                        originalStream.getFormat();

                System.out.println(
                        "Loading " + fileName +
                        " | " + originalFormat
                );

                /*
                 * Convert the sound to standard PCM_SIGNED.
                 *
                 * This makes playback more reliable across
                 * different Java/macOS audio implementations.
                 */
                AudioFormat targetFormat =
                        new AudioFormat(
                                AudioFormat.Encoding.PCM_SIGNED,
                                originalFormat.getSampleRate(),
                                16,
                                originalFormat.getChannels(),
                                originalFormat.getChannels() * 2,
                                originalFormat.getSampleRate(),
                                false
                        );

                AudioInputStream playableStream;

                if (AudioSystem.isConversionSupported(
                        targetFormat,
                        originalFormat
                )) {

                    playableStream =
                            AudioSystem.getAudioInputStream(
                                    targetFormat,
                                    originalStream
                            );

                } else {

                    // File is already playable
                    playableStream = originalStream;
                }

                Clip clip = AudioSystem.getClip();

                clip.open(playableStream);

                /*
                 * Only close the converted stream if it is
                 * different from originalStream.
                 */
                if (playableStream != originalStream) {
                    playableStream.close();
                }

                System.out.println(
                        "Loaded sound successfully: " + path
                );

                return clip;
            }

        } catch (Exception e) {

            System.err.println(
                    "Failed to load sound: " + path
            );

            System.err.println(
                    "Reason: "
                    + e.getClass().getSimpleName()
                    + " - "
                    + e.getMessage()
            );

            return null;
        }
    }

    private static void playClip(Clip clip) {

        if (clip == null) {
            return;
        }

        try {

            /*
             * If the sound is currently playing,
             * stop it before restarting.
             */
            if (clip.isRunning()) {
                clip.stop();
            }

            /*
             * Rewind to beginning.
             */
            clip.setFramePosition(0);

            /*
             * Start playback.
             */
            clip.start();

        } catch (Exception e) {

            System.err.println(
                    "Sound playback error: "
                    + e.getMessage()
            );
        }
    }

    public static void playFlap() {
        playClip(flapClip);
    }

    public static void playPoint() {
        playClip(pointClip);
    }

    public static void playHit() {
        playClip(hitClip);
    }

    public static void stopAll() {

        stopClip(flapClip);
        stopClip(pointClip);
        stopClip(hitClip);
    }

    private static void stopClip(Clip clip) {

        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public static void close() {

        closeClip(flapClip);
        closeClip(pointClip);
        closeClip(hitClip);
    }

    private static void closeClip(Clip clip) {

        if (clip != null) {

            if (clip.isRunning()) {
                clip.stop();
            }

            clip.close();
        }
    }
}