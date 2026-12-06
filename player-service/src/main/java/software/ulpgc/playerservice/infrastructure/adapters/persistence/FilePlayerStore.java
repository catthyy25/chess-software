package software.ulpgc.playerservice.infrastructure.adapters.persistence;

import software.ulpgc.playerservice.architecture.ports.PlayerStore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class FilePlayerStore implements PlayerStore {
    private final File root;

    public FilePlayerStore(File root) {
        this.root = root;
    }


    @Override
    public String load(String id) {
        try {
            byte[] data = Files.readAllBytes(toFile(id).toPath());
            return new String(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(String id, String player) {
        try {
            File file = toFile(id);
            Files.createDirectories(file.getParentFile().toPath());
            Files.write(file.toPath(), player.getBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean exists(String id) {
        return id.length() >= 9 && toFile(id).exists();
    }

    private File toFile(String id) {
        File current = this.root;
        for (int i = 0; i < 9; i += 3)
            current = new File(current, id.substring(0, i + 3));
        return new File(current, id + ".json");
    }
}

