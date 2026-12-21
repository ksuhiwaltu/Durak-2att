package storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.GameState;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Обеспечивает сохранение и загрузку состояния игры в формате JSON
 */
public class GameStateStorage {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Сохраняет текущее состояние игры в файл
     *
     * @param state текущее состояние игры
     * @param path путь к файлу
     * @throws IOException при ошибке записи файла
     */
    public void save(GameState state, Path path) throws IOException {
        GameSnapshot snapshot = GameSnapshot.fromState(state);

        objectMapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), snapshot);
    }

    /**
     * Восстанавливает состояние игры из файла
     *
     * @param path путь к файлу
     * @return восстановленное состояние игры
     * @throws IOException при ошибке чтения файла
     */
    public GameState load(Path path) throws IOException {
        GameSnapshot snapshot = objectMapper.readValue(path.toFile(), GameSnapshot.class);

        return snapshot.toState();
    }

    /**
     * Сохраняет журнал партии в JSON-файл
     *
     * @param journal журнал партии
     * @param path путь к файлу
     * @throws IOException при ошибке записи файла
     */
    public void saveJournal(GameJournal journal, Path path) throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(path.toFile(), journal);
    }

    /**
     * Загружает журнал партии из JSON-файла
     *
     * @param path путь к файлу
     * @return восстановленный журнал партии
     * @throws IOException при ошибке чтения файла
     */
    public GameJournal loadJournal(Path path) throws IOException {
        return objectMapper.readValue(path.toFile(), GameJournal.class);
    }
}
