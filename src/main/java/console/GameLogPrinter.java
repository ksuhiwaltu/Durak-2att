package console;

import mechanics.GameEvent;
import mechanics.GameEventType;

import java.util.List;

/**
 * Выводит в консоль журнал событий игровой партии
 */
public class GameLogPrinter {

    /**
     * Выводит сообщения о произошедших игровых событиях
     *
     * @param events список игровых событий
     */
    public void printEvents(List<GameEvent> events) {

        if (events == null) {
            throw new IllegalArgumentException("Список событий не может быть null");
        }

        for (GameEvent event : events) {

            if (event.getType() == GameEventType.ATTACK) {
                System.out.println(event.getPlayer().getName() + " атакует");

            } else if (event.getType() == GameEventType.DEFEND) {
                System.out.println(event.getPlayer().getName() + " отбивается");

            } else if (event.getType() == GameEventType.THROW_CARD) {
                System.out.println(event.getPlayer().getName() + " подкидывает карту");

            } else if (event.getType() == GameEventType.TRANSFER) {
                System.out.println(event.getPlayer().getName() + " переводит ход");

            } else if (event.getType() == GameEventType.ROUND_TAKEN) {
                System.out.println(event.getPlayer().getName() + " забирает карты");

            } else if (event.getType() == GameEventType.ROUND_DISCARDED) {
                System.out.println(event.getPlayer().getName() + " отбился, карты отправлены в сброс");

            } else if (event.getType() == GameEventType.PLAYER_OUT) {
                System.out.println(event.getPlayer().getName() + " выбыл из игры");

            } else if (event.getType() == GameEventType.GAME_OVER) {

                if (event.getPlayer() == null) {
                    System.out.println("Игра окончена. Ничья!");

                } else {
                    System.out.println("Игра окончена. Проиграл: " + event.getPlayer().getName());
                }
            }
        }

    }
}
