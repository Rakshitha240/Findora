package com.findora.datastructure;

import com.findora.domain.model.Category;
import com.findora.exception.EmptyStructureException;

import java.util.List;
import java.util.Objects;

/**
 * Offline verification harness for Phase 2.
 *
 * <p>This uses plain Java so it can run with {@code javac} while Maven is not
 * installed. JUnit 5 tests with the same cases will replace it in Phase 2
 * once Maven is available.</p>
 */
public final class DataStructureTestRunner {

    private static int passed;
    private static int failed;

    private DataStructureTestRunner() {
        throw new AssertionError("Test runner must not be instantiated");
    }

    public static void main(String[] args) {
        testStack();
        testQueue();
        testSinglyLinkedList();
        testCategoryTree();

        System.out.printf("%nResults: %d passed, %d failed.%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testStack() {
        Stack<String> stack = new Stack<>();
        check(stack.isEmpty(), "new stack is empty");
        checkEquals(0, stack.size(), "new stack size");
        checkThrows(EmptyStructureException.class, stack::pop, "pop on empty stack");
        checkThrows(EmptyStructureException.class, stack::peek, "peek on empty stack");

        stack.push("A");
        stack.push("B");
        stack.push("C");
        checkEquals(3, stack.size(), "size after three pushes");
        checkEquals("C", stack.peek(), "peek returns top element");
        checkEquals("C", stack.pop(), "first pop is LIFO");
        checkEquals("B", stack.pop(), "second pop is LIFO");
        checkEquals("A", stack.pop(), "third pop is LIFO");
        check(stack.isEmpty(), "stack is empty after all pops");
        checkThrows(EmptyStructureException.class, stack::pop, "pop after stack is drained");

        stack.push("X");
        checkEquals("X", stack.pop(), "stack can be reused after draining");
        checkThrows(NullPointerException.class, () -> stack.push(null), "null push is rejected");
    }

    private static void testQueue() {
        Queue<String> queue = new Queue<>();
        check(queue.isEmpty(), "new queue is empty");
        checkThrows(EmptyStructureException.class, queue::dequeue, "dequeue on empty queue");
        checkThrows(EmptyStructureException.class, queue::peek, "peek on empty queue");

        queue.enqueue("A");
        queue.enqueue("B");
        queue.enqueue("C");
        checkEquals(3, queue.size(), "size after three enqueues");
        checkEquals("A", queue.peek(), "peek returns front element");
        check(queue.contains("B"), "contains finds waiting element");
        check(!queue.contains("Z"), "contains rejects missing element");
        checkEquals("A", queue.dequeue(), "first dequeue is FIFO");
        checkEquals("B", queue.dequeue(), "second dequeue is FIFO");
        checkEquals("C", queue.dequeue(), "third dequeue is FIFO");
        check(queue.isEmpty(), "queue is empty after all dequeues");

        queue.enqueue("D");
        checkEquals("D", queue.peek(), "tail is reset after queue is drained");
        checkEquals("D", queue.dequeue(), "queue can be reused after draining");
        checkThrows(NullPointerException.class, () -> queue.enqueue(null), "null enqueue is rejected");
    }

    private static void testSinglyLinkedList() {
        SinglyLinkedList<Integer> list = new SinglyLinkedList<>();
        check(list.isEmpty(), "new list is empty");
        checkThrows(IndexOutOfBoundsException.class, () -> list.get(0), "get on empty list");

        list.add(1);
        list.add(2);
        list.add(3);
        list.add(4);
        checkEquals(4, list.size(), "size after four additions");
        checkEquals(1, list.get(0), "get first element");
        checkEquals(4, list.get(3), "get last element");
        checkThrows(IndexOutOfBoundsException.class, () -> list.get(-1), "negative index rejected");
        checkThrows(IndexOutOfBoundsException.class, () -> list.get(4), "out of range index rejected");
        check(list.contains(3), "contains finds existing element");

        checkEquals(3, list.find(value -> value > 2), "find returns first match");
        checkEquals("[2, 4]", list.filter(value -> value % 2 == 0).toString(), "filter keeps matching values");

        check(list.remove(3), "remove existing value");
        check(!list.remove(99), "remove missing value returns false");
        check(list.remove(value -> value % 2 == 0), "remove by predicate");
        checkEquals("[1, 4]", list.toString(), "list state after removals");

        int sum = 0;
        for (Integer value : list) {
            sum += value;
        }
        checkEquals(5, sum, "iterator traverses all elements");

        int[] visitCount = {0};
        list.forEach(value -> visitCount[0]++);
        checkEquals(2, visitCount[0], "forEach visits every remaining element");
        checkEquals(2, list.toArray().length, "toArray length");
        checkEquals(2, list.toList().size(), "toList size");

        list.addFirst(0);
        checkEquals(0, list.get(0), "addFirst inserts at head");
        list.clear();
        check(list.isEmpty(), "clear empties the list");
        checkThrows(NullPointerException.class, () -> list.add(null), "null add is rejected");
    }

    private static void testCategoryTree() {
        List<Category> categories = List.of(
                new Category(0, "All Items", null),
                new Category(1, "Electronics", 0),
                new Category(2, "Mobile", 1),
                new Category(3, "Laptop", 1),
                new Category(4, "Accessories", 0),
                new Category(5, "Wallet", 4),
                new Category(6, "Stationery", 0),
                new Category(7, "Books", 6)
        );

        CategoryTree tree = CategoryTree.fromCategories(categories);
        checkEquals(8, tree.size(), "tree node count");
        checkEquals("Mobile", tree.findById(2).getValue().getName(), "findById");
        checkEquals(5, tree.findByName("wallet").getValue().getId(), "findByName ignores case");

        List<Integer> electronicsIds = tree.descendantIdsOf(1);
        check(electronicsIds.containsAll(List.of(1, 2, 3)), "descendants include self and children");
        check(!electronicsIds.contains(5), "descendants exclude unrelated branch");
        checkEquals(List.of(0, 1, 3), tree.pathTo(3), "path to Laptop");
        check(tree.pathTo(99).isEmpty(), "path to missing id is empty");
        check(tree.toString().contains("Electronics") && tree.toString().contains("Mobile"),
                "toString renders the hierarchy");
        checkEquals(8, tree.toList().size(), "toList size");

        checkThrows(IllegalArgumentException.class,
                () -> tree.insert(tree.getRoot(), new Category(1, "Duplicate", 0)),
                "duplicate category id is rejected");

        TreeNode<String> rootNode = new TreeNode<>("root");
        TreeNode<String> childNode = new TreeNode<>("child");
        rootNode.addChild(childNode);
        checkThrows(IllegalArgumentException.class,
                () -> childNode.addChild(rootNode),
                "cycle is rejected by TreeNode");

        checkThrows(IllegalArgumentException.class,
                () -> CategoryTree.fromCategories(List.of(
                        new Category(0, "All Items", null),
                        new Category(9, "Orphan", 99))),
                "orphan category is rejected");
    }

    private static void check(boolean condition, String message) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL: " + message);
        }
    }

    private static void checkEquals(Object expected, Object actual, String message) {
        check(Objects.equals(expected, actual),
                message + " [expected=" + expected + ", actual=" + actual + "]");
    }

    private static void checkThrows(Class<? extends Throwable> expectedType,
                                    Runnable action, String message) {
        try {
            action.run();
            failed++;
            System.out.println("FAIL: " + message + " [no exception thrown]");
        } catch (Throwable thrown) {
            if (expectedType.isInstance(thrown)) {
                passed++;
            } else {
                failed++;
                System.out.println("FAIL: " + message + " [got " + thrown.getClass().getSimpleName() + "]");
            }
        }
    }
}
