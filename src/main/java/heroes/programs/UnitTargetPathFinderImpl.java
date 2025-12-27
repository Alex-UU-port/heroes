package heroes.programs;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(
            Unit attackUnit,
            Unit targetUnit,
            List<Unit> existingUnitList
    ) {
        List<Edge> emptyResult = new ArrayList<>();

        if (attackUnit == null || targetUnit == null) {
            return emptyResult;
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        // Клетки, занятые юнитами (препятствия)
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (!unit.isAlive()) continue;

            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();

            // стартовую и целевую клетку не блокируем
            if ((x == startX && y == startY) ||
                    (x == targetX && y == targetY)) {
                continue;
            }

            blocked[x][y] = true;
        }

        // A* структуры
        int[][] gScore = new int[WIDTH][HEIGHT];
        for (int[] row : gScore) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }

        Edge[][] parent = new Edge[WIDTH][HEIGHT];
        boolean[][] visited = new boolean[WIDTH][HEIGHT];

        PriorityQueue<Node> openSet = new PriorityQueue<>(
                Comparator.comparingInt(n -> n.f)
        );

        gScore[startX][startY] = 0;
        openSet.add(new Node(
                startX,
                startY,
                heuristic(startX, startY, targetX, targetY)
        ));

        // 8 направлений (диагонали разрешены)
        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            int cx = current.x;
            int cy = current.y;

            if (visited[cx][cy]) continue;
            visited[cx][cy] = true;

            // Достигли цели
            if (cx == targetX && cy == targetY) {
                return reconstructPath(parent, startX, startY, targetX, targetY);
            }

            for (int i = 0; i < 8; i++) {
                int nx = cx + dx[i];
                int ny = cy + dy[i];

                if (!isInside(nx, ny)) continue;
                if (blocked[nx][ny]) continue;
                if (visited[nx][ny]) continue;

                int tentativeG = gScore[cx][cy] + 1;
                if (tentativeG < gScore[nx][ny]) {
                    gScore[nx][ny] = tentativeG;
                    parent[nx][ny] = new Edge(cx, cy);

                    int f = tentativeG + heuristic(nx, ny, targetX, targetY);
                    openSet.add(new Node(nx, ny, f));
                }
            }
        }

        // Путь не найден
        return emptyResult;
    }

    private int heuristic(int x, int y, int tx, int ty) {
        return Math.max(Math.abs(x - tx), Math.abs(y - ty));
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private List<Edge> reconstructPath(
            Edge[][] parent,
            int startX,
            int startY,
            int targetX,
            int targetY
    ) {
        LinkedList<Edge> path = new LinkedList<>();

        int cx = targetX;
        int cy = targetY;
        path.addFirst(new Edge(cx, cy));

        while (!(cx == startX && cy == startY)) {
            Edge prev = parent[cx][cy];
            if (prev == null) {
                return new ArrayList<>();
            }

            cx = prev.getX();
            cy = prev.getY();
            path.addFirst(new Edge(cx, cy));
        }

        return path;
    }

    private static class Node {
        int x;
        int y;
        int f;

        Node(int x, int y, int f) {
            this.x = x;
            this.y = y;
            this.f = f;
        }
    }


}
