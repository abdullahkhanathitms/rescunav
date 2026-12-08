package rescuenav;

/**
 * Custom Dynamic Array Stack (LIFO) implemented manually without built-in
 * Java stack or deque classes.
 *
 * Time Complexities (per proposal):
 * - push(cell): O(1) amortized
 * - pop():      O(1)
 * - peek():     O(1)
 * - isEmpty():  O(1)
 * - size():     O(1)
 * - resize():   O(n)
 * - display():  O(n)
 */
public class ArrayStack {
    private static final int INITIAL_CAPACITY = 10;

    private Cell[] elements;
    private int size;
    private int resizeCount;

    public ArrayStack() {
        this.elements = new Cell[INITIAL_CAPACITY];
        this.size = 0;
        this.resizeCount = 0;
    }

    /**
     * Adds a newly visited cell on top of the stack.
     * Doubles the underlying array capacity via resize() if full.
     */
    public void push(Cell cell) {
        if (cell == null) {
            return;
        }
        if (size == elements.length) {
            resize();
        }
        elements[size] = cell;
        size++;
    }

    /**
     * Removes and returns the top cell when backtracking from a dead end.
     * Safely reports if the stack is empty instead of crashing.
     */
    public Cell pop() {
        if (isEmpty()) {
            System.out.println("Stack is empty. Cannot pop.");
            return null;
        }
        size--;
        Cell topCell = elements[size];
        elements[size] = null; // Avoid loitering reference
        return topCell;
    }

    /**
     * Reads the current cell at the top of the stack without removing it.
     * Returns null safely if the stack is empty.
     */
    public Cell peek() {
        if (isEmpty()) {
            return null;
        }
        return elements[size - 1];
    }

    /**
     * Checks whether the stack has no cells.
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the number of cells currently in the stack.
     */
    public int size() {
        return size;
    }

    /**
     * Doubles the capacity of the backing array and copies existing cells.
     * Runs in O(n) time where n is the current stack size.
     */
    public void resize() {
        int newCapacity = elements.length * 2;
        Cell[] newArray = new Cell[newCapacity];
        for (int i = 0; i < size; i++) {
            newArray[i] = elements[i];
        }
        elements = newArray;
        resizeCount++;
    }

    /**
     * Traverses the stack from top to bottom in O(n) time to produce a
     * readable summary of the stack contents.
     */
    public String display() {
        if (isEmpty()) {
            return "Stack is empty []";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("TOP -> ");
        for (int i = size - 1; i >= 0; i--) {
            sb.append(elements[i].toString());
            if (i > 0) {
                sb.append(" -> ");
            }
        }
        sb.append(" <- BOTTOM");
        return sb.toString();
    }

    /**
     * Extracts the route from Start (bottom) to current/Goal (top) in O(n) time
     * so the GUI can highlight the final route.
     */
    public Cell[] getRouteCells() {
        Cell[] route = new Cell[size];
        for (int i = 0; i < size; i++) {
            route[i] = elements[i];
        }
        return route;
    }

    public int getCapacity() {
        return elements.length;
    }

    public int getResizeCount() {
        return resizeCount;
    }

    public Cell getElementAt(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        return elements[index];
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }
}
