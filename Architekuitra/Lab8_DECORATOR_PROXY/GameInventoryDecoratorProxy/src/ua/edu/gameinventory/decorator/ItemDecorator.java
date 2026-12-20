package ua.edu.gameinventory.decorator;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;

/** Є базовою обгорткою для динамічного розширення предметів. */
public abstract class ItemDecorator extends Item {
    /** Предмет, поведінка якого розширюється. */
    protected final Item wrappedItem;

    /**
     * @param wrappedItem предмет для розширення
     */
    protected ItemDecorator(Item wrappedItem) {
        super(
                wrappedItem.getName(),
                wrappedItem.getWeight(),
                wrappedItem.getDescription()
        );
        this.wrappedItem = wrappedItem;
    }

    /**
     * @param character персонаж
     * @return результат використання базового предмета
     */
    @Override
    public boolean use(GameCharacter character) {
        return wrappedItem.use(character);
    }
}
