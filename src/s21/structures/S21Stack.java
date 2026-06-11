package s21.structures;

import java.util.NoSuchElementException;

/**
 * Singly-linked-list stack (LIFO). Both {@code push} and {@code pop} operate on the head,
 * giving O(1) time with no array resizing/copying.
 *
 * @param <T> element type
 */
public class S21Stack<T> implements StackInterface<T> {

  private static class Node<T> {
    private final T value;
    private final Node<T> next;

    private Node(T value, Node<T> next) {
      this.value = value;
      this.next = next;
    }
  }

  /** Top of the stack; {@code null} when empty. */
  private Node<T> head;

  /** Tracked separately so {@code size()} is O(1). */
  private int size;

  /** Creates an empty stack. */
  public S21Stack() {
    this.head = null;
    this.size = 0;
  }

  /**
   * Static factory equivalent to the constructor; mirrors the {@code stack()} operation
   * required by the assignment spec.
   *
   * @param <T> element type
   * @return a new empty stack
   */
  public static <T> S21Stack<T> stack() {
    return new S21Stack<>();
  }

  @Override
  public void push(T value) {
    head = new Node<>(value, head);
    size++;
  }

  @Override
  public T pop() {
    T value = top(); // top() handles the empty-stack check.
    head = head.next;
    size--;
    return value;
  }

  @Override
  public T top() {
    if (isEmpty()) {
      throw new NoSuchElementException("Стек пуст: нечего возвращать");
    }
    return head.value;
  }

  @Override
  public boolean isEmpty() {
    return size == 0;
  }

  @Override
  public int size() {
    return size;
  }
}
