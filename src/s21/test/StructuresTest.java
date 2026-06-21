package s21.test;

import java.util.NoSuchElementException;
import s21.structures.S21Queue;
import s21.structures.S21Stack;

/**
 * Tests for {@link S21Stack} and {@link S21Queue}: all public methods, including behavior
 * on empty structures.
 */
public final class StructuresTest {

  private StructuresTest() {}

  /** Runs all tests in this suite. */
  public static void run() {
    System.out.println("[StructuresTest]");
    testStack();
    testQueue();
  }

  private static void testStack() {
    S21Stack<Integer> stack = S21Stack.stack();

    TestUtils.check("stack: новый стек пуст", stack.isEmpty());
    TestUtils.checkEquals("stack: размер нового стека", 0, stack.size());

    TestUtils.checkThrows("stack: pop на пустом", NoSuchElementException.class, stack::pop);
    TestUtils.checkThrows("stack: top на пустом", NoSuchElementException.class, stack::top);

    // LIFO: push 1,2,3 — pop 3,2,1.
    stack.push(1);
    stack.push(2);
    stack.push(3);
    TestUtils.checkEquals("stack: размер после трёх push", 3, stack.size());
    TestUtils.checkEquals("stack: top не удаляет элемент", 3, stack.top());
    TestUtils.checkEquals("stack: размер после top", 3, stack.size());
    TestUtils.checkEquals("stack: pop #1", 3, stack.pop());
    TestUtils.checkEquals("stack: pop #2", 2, stack.pop());
    TestUtils.checkEquals("stack: pop #3", 1, stack.pop());
    TestUtils.check("stack: пуст после извлечения всех", stack.isEmpty());

    S21Stack<String> stringStack = new S21Stack<>();
    stringStack.push("a");
    stringStack.push("b");
    TestUtils.check("stack: работает со строками", stringStack.pop().equals("b"));
  }

  private static void testQueue() {
    S21Queue<Integer> queue = S21Queue.queue();

    TestUtils.check("queue: новая очередь пуста", queue.isEmpty());
    TestUtils.checkEquals("queue: размер новой очереди", 0, queue.size());

    TestUtils.checkThrows("queue: pop на пустой", NoSuchElementException.class, queue::pop);
    TestUtils.checkThrows("queue: front на пустой", NoSuchElementException.class, queue::front);
    TestUtils.checkThrows("queue: back на пустой", NoSuchElementException.class, queue::back);

    // FIFO: push 1,2,3 — pop 1,2,3.
    queue.push(1);
    queue.push(2);
    queue.push(3);
    TestUtils.checkEquals("queue: размер после трёх push", 3, queue.size());
    TestUtils.checkEquals("queue: front — первый добавленный", 1, queue.front());
    TestUtils.checkEquals("queue: back — последний добавленный", 3, queue.back());
    TestUtils.checkEquals("queue: pop #1", 1, queue.pop());
    TestUtils.checkEquals("queue: pop #2", 2, queue.pop());
    TestUtils.checkEquals("queue: pop #3", 3, queue.pop());
    TestUtils.check("queue: пуста после извлечения всех", queue.isEmpty());

    // Regression guard: after draining, the tail must reset so push works again.
    queue.push(42);
    TestUtils.checkEquals("queue: push после опустошения", 42, queue.front());
    TestUtils.checkEquals("queue: front == back при одном элементе", 42, queue.back());
  }
}
