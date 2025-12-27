package heroes.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) {
        // Объединяем обе армии в один список для удобства обработки ходов
        List<Unit> allUnits = new ArrayList<>();

        // Основной цикл симуляции:
        // продолжаем бой, пока в ОБЕИХ армиях есть живые юниты,
        // способные совершить ход
        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {

            // Формируем список всех живых юнитов перед началом раунда
            allUnits.clear();
            addAliveUnits(playerArmy, allUnits);
            addAliveUnits(computerArmy, allUnits);

            // Сортируем по убыванию базовой атаки:
            // самые сильные ходят первыми
            allUnits.sort(
                    Comparator.comparingInt(Unit::getBaseAttack).reversed()
            );

            // Каждый юнит ходит по очереди
            for (Unit attacker : new ArrayList<>(allUnits)) {

                // Юнит мог погибнуть до своего хода
                if (!attacker.isAlive()) {
                    continue;
                }

                // Если одна из армий полностью выбыла —
                // оставшиеся юниты другой армии "доигрывают" раунд,
                // но атака может вернуть null
                Unit target;
                try {
                    target = attacker.getProgram().attack();
                } catch (InterruptedException e) {
                    // По условиям симуляции — просто прерываем бой
                    Thread.currentThread().interrupt();
                    return;
                }

                // Логируем атаку
                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(attacker, target);
                }
                // Если цель была убита, она должна быть исключена
                // из очередей — это произойдёт автоматически,
                // т.к. isAlive станет false
            }

            // Раунд завершён → начинается следующий
            // Очерёдность будет пересчитана заново
        }
    }

    /*
      Проверяет, есть ли в армии хотя бы один живой юнит
     */
    private boolean hasAliveUnits(Army army) {
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                return true;
            }
        }
        return false;
    }

    /*
      Добавляет всех живых юнитов армии в общий список
     */
    private void addAliveUnits(Army army, List<Unit> target) {
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                target.add(unit);
            }
        }
    }



}