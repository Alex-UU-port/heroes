package heroes.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_PER_TYPE = 11;

    private static final int ARMY_WIDTH = 3;
    private static final int FIELD_HEIGHT = 21;

    // Генератор случайных чисел
    private static final Random rnd = new Random();

    @Override
    public Army generate(List<Unit> availableUnits, int maxPoints) {

        Army computerArmy = new Army();
        computerArmy.setUnits(new ArrayList<>());
        computerArmy.setPoints(0);

        if (availableUnits == null || availableUnits.isEmpty() || maxPoints <= 0) {
            return computerArmy;
        }

        // 1. Подготовка шаблонов юнитов
        List<Unit> unitTemplates = new ArrayList<>();
        for (Unit unit : availableUnits) {
            if (unit != null && unit.getCost() > 0) {
                unitTemplates.add(unit);
            }
        }
        if (unitTemplates.isEmpty()) return computerArmy;

        // 2. Сортируем шаблоны по агрессивной эффективности
        unitTemplates.sort((a, b) -> efficiency(b, a));

        Map<String, Integer> unitsPerType = new HashMap<>();
        Set<Long> occupiedPositions = new HashSet<>();

        List<Unit> armyUnits = new ArrayList<>();
        int spentPoints = 0;

        // 3. Формирование армии
        boolean unitAdded;
        do {
            unitAdded = false;

            for (Unit template : unitTemplates) {
                String unitType = template.getUnitType();
                int currentCount = unitsPerType.getOrDefault(unitType, 0);

                if (currentCount >= MAX_PER_TYPE) continue;
                if (spentPoints + template.getCost() > maxPoints) continue;

                int nextIndex = currentCount + 1;
                String unitName = unitType + " " + nextIndex;

                int x, y;
                do {
                    x = rnd.nextInt(ARMY_WIDTH);
                    y = rnd.nextInt(FIELD_HEIGHT);
                } while (!occupiedPositions.add(pack(x, y)));

                Unit newUnit = createUnitFromTemplate(template, unitName, x, y);
                armyUnits.add(newUnit);

                unitsPerType.put(unitType, nextIndex);
                spentPoints += template.getCost();
                unitAdded = true;
                break; // всегда берём самый агрессивный доступный юнит
            }

        } while (unitAdded);

        computerArmy.setUnits(armyUnits);
        computerArmy.setPoints(spentPoints);
        return computerArmy;
    }

    /*
     Приоритет:
     1) эффективная атака / стоимость
     2) здоровье / стоимость (в меньшей степени)
     3) меньшая стоимость
     */

    private static int efficiency(Unit a, Unit b) {

        // 1. Атака с учётом максимального бонуса
        double aAttackEff = effectiveAttack(a) / a.getCost();
        double bAttackEff = effectiveAttack(b) / b.getCost();

        int byAttack = Double.compare(aAttackEff, bAttackEff);
        if (byAttack != 0) {
            return byAttack; // больше → лучше
        }

        // 2. Живучесть вторична
        double aHpEff = (double) a.getHealth() / a.getCost();
        double bHpEff = (double) b.getHealth() / b.getCost();

        int byHp = Double.compare(aHpEff, bHpEff);
        if (byHp != 0) {
            return byHp;
        }

        // 3. ДЕШЕВЛЕ == ЛУЧШЕ
        return Integer.compare(a.getCost(), b.getCost());
    }

    /*
     Рассчитывает эффективную атаку юнита с учётом бонусов.
     */

    private static double effectiveAttack(Unit unit) {
        double bonus = maxAttackBonus(unit);
        return unit.getBaseAttack() * (1.0 + bonus);
    }


    /*
      Создаёт новый экземпляр юнита на основе шаблона.
      Класс Unit не модифицируется.
     */
    private static Unit createUnitFromTemplate(Unit template, String name, int x, int y) {

        Unit unit = new Unit(
                name,
                template.getUnitType(),
                template.getHealth(),
                template.getBaseAttack(),
                template.getCost(),
                template.getAttackType(),
                template.getAttackBonuses() == null ? new HashMap<>() : new HashMap<>(template.getAttackBonuses()),
                template.getDefenceBonuses() == null ? new HashMap<>() : new HashMap<>(template.getDefenceBonuses()),
                x,
                y
        );

        unit.setProgram(template.getProgram());
        return unit;
    }

    private static double maxAttackBonus(Unit unit) {
        if (unit.getAttackBonuses() == null || unit.getAttackBonuses().isEmpty()) {
            return 0.0;
        }

        double max = 0.0;
        for (double bonus : unit.getAttackBonuses().values()) {
            if (bonus > max) {
                max = bonus;
            }
        }
        return max;
    }

    /*
      Упаковывает координаты в одно число для хранения в Set.
     */
    private static long pack(int x, int y) {
        return (((long) x) << 32) ^ (y & 0xffffffffL);
    }

}