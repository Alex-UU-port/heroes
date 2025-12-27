package heroes.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitableUnits = new ArrayList<>();

        // Проходим по каждому из трёх рядов
        for (List<Unit> row : unitsByRow) {

            // Для быстрого поиска: y → unit
            Map<Integer, Unit> unitsByY = new HashMap<>();

            for (Unit unit : row) {
                if (unit.isAlive()) {
                    unitsByY.put(unit.getyCoordinate(), unit);
                }
            }

            // Проверяем каждый юнит в ряду
            for (Unit unit : row) {
                if (!unit.isAlive()) {
                    continue;
                }

                int y = unit.getyCoordinate();

                // Если цель — левая армия (компьютер),
                // то юнит не должен быть закрыт СЛЕВА (y - 1)
                if (isLeftArmyTarget) {
                    if (!unitsByY.containsKey(y - 1)) {
                        suitableUnits.add(unit);
                    }
                }
                // Иначе цель — правая армия (игрок),
                // юнит не должен быть закрыт СПРАВА (y + 1)
                else {
                    if (!unitsByY.containsKey(y + 1)) {
                        suitableUnits.add(unit);
                    }
                }
            }
        }

        return suitableUnits;
    }
}
